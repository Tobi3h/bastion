package bastion.modele.partie;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Action;
import bastion.modele.action.ContexteAction;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.Engin;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.AttaqueBloquee;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.BouclierExpire;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.DiffuseurEvenements;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.MunitionsEpuisees;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.evenement.TourCommence;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Le moteur de la partie, il fait jouer les combattants l'un après l'autre, tour par tour.
 *
 * <p>Un <b>tour</b> se termine quand chaque combattant en jeu a joué une fois. Au début de
 * chaque tour, les bombes avancent leur compte à rebours, puis la {@link StrategieOrdre}
 * décide de l'ordre de passage.
 *
 * <p>Un combattant dont l'énergie tombe à 0 ou moins est <b>éliminé</b> : il ne joue plus et
 * n'occupe plus sa case. La partie se termine quand il reste au plus un combattant (il gagne),
 * ou à la fin du dernier tour autorisé : le plus d'énergie gagne, une égalité donne un match nul.
 *
 * <p>Chaque changement est annoncé aux écouteurs (pattern Observer) : début de partie, nouveau
 * tour, combattant qui reçoit la main, action impossible, élimination, fin de partie. Les actions
 * annoncent elles-mêmes leur effet (par exemple {@link CombattantAPasse}).
 */
public final class Partie implements ContexteAction {

    private final Grille grille;
    private final List<Combattant> combattants;
    private final ConfigurationJeu configuration;
    private final StrategieOrdre strategieOrdre;
    private final int nombreToursMax;
    private final List<Engin> engins = new ArrayList<>();
    private final DiffuseurEvenements diffuseur = new DiffuseurEvenements();
    private final Set<Integer> eliminationsAnnoncees = new HashSet<>();

    private boolean demarree;
    private int numeroTour;
    private List<EtatCombattant> ordreDuTour = List.of();
    private int indexCourant;
    private boolean terminee;
    private EtatCombattant vainqueur;

    /**
     * Prépare une partie avec la configuration par défaut.
     *
     * @param grille         le terrain, déjà rempli
     * @param combattants    les combattants, déjà placés (au moins 2, identifiants tous différents)
     * @param strategieOrdre la règle d'ordre de passage
     * @param nombreToursMax nombre de tours au bout duquel la partie s'arrête (au moins 1)
     */
    public Partie(Grille grille, List<? extends Combattant> combattants, StrategieOrdre strategieOrdre,
                  int nombreToursMax) {
        this(grille, combattants, strategieOrdre, nombreToursMax, ConfigurationJeu.creerParDefaut());
    }

    /**
     * Prépare une partie. Elle ne commence qu'à l'appel de {@link #demarrer()}.
     *
     * @param grille         le terrain, déjà rempli
     * @param combattants    les combattants, déjà placés (au moins 2, identifiants tous différents)
     * @param strategieOrdre la règle d'ordre de passage
     * @param nombreToursMax nombre de tours au bout duquel la partie s'arrête (au moins 1)
     * @param configuration  les paramètres du jeu (portée et dégâts des tirs, engins, etc.)
     */
    public Partie(Grille grille, List<? extends Combattant> combattants, StrategieOrdre strategieOrdre,
                  int nombreToursMax, ConfigurationJeu configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.grille = Objects.requireNonNull(grille, "grille");
        this.strategieOrdre = Objects.requireNonNull(strategieOrdre, "strategieOrdre");
        if (nombreToursMax < 1) {
            throw new IllegalArgumentException("il faut au moins 1 tour : " + nombreToursMax);
        }
        this.nombreToursMax = nombreToursMax;
        if (combattants.size() < 2) {
            throw new IllegalArgumentException("il faut au moins 2 combattants");
        }
        Set<Integer> identifiants = new HashSet<>();
        for (EtatCombattant c : combattants) {
            if (!identifiants.add(c.identifiant())) {
                throw new IllegalArgumentException("identifiant en double : " + c.identifiant());
            }
            if (grille.estMur(c.position())) {
                throw new IllegalArgumentException("combattant sur un mur ou hors grille : " + c.nom());
            }
        }
        this.combattants = List.copyOf(combattants);
    }

    // ===================================================================== déroulement

    /**
     * Démarre la partie : début du tour 1, le premier combattant de l'ordre a la main.
     */
    public void demarrer() {
        if (demarree) {
            throw new IllegalStateException("la partie est déjà démarrée");
        }
        demarree = true;
        notifier(new PartieCommencee());
        annoncerEliminations();
        if (!verifierDernierSurvivant()) {
            debuterTour();
            annoncerJoueurCourant();
        }
    }

    /**
     * Fait jouer une action au combattant courant, puis donne la main au suivant.
     *
     * <p>Une action interdite n'est pas exécutée, mais le combattant perd quand même son tour.
     * Après chaque action, la partie vérifie s'il ne reste qu'un survivant.
     *
     * @param action le coup choisi par le combattant courant
     * @return vrai si l'action a été exécutée, faux si elle était interdite
     */
    public boolean jouer(Action action) {
        Objects.requireNonNull(action, "action");
        if (!demarree) {
            throw new IllegalStateException("la partie n'est pas démarrée");
        }
        if (terminee) {
            throw new IllegalStateException("la partie est terminée");
        }
        EtatCombattant acteur = combattantCourant()
                .orElseThrow(() -> new IllegalStateException("aucun combattant ne peut jouer"));

        boolean permise = action.estPermise(this, acteur);
        if (permise) {
            int[] avant = {acteur.tirs(), acteur.mines(), acteur.bombes()};
            action.executer(this, acteur);
            annoncerArmesVides(acteur, avant);
        } else {
            notifier(new ActionImpossible(acteur, action.raisonRefus(this, acteur)));
        }
        annoncerEliminations();
        if (!verifierDernierSurvivant()) {
            joueurSuivant();
            annoncerJoueurCourant();
        }
        return permise;
    }

    /**
     * Début d'un tour : les bombes décomptent et explosent éventuellement, puis on fixe l'ordre
     * de passage parmi les combattants encore en jeu.
     */
    private void debuterTour() {
        numeroTour++;
        decompterBombes();
        annoncerEliminations();
        if (verifierDernierSurvivant()) {
            return;
        }
        ordreDuTour = strategieOrdre.ordonner(enJeu());
        indexCourant = 0;
        expirerBouclierCourant();
        notifier(new TourCommence(numeroTour));
    }

    private void joueurSuivant() {
        indexCourant++;
        // On saute ceux qui ont été éliminés depuis le début du tour
        while (indexCourant < ordreDuTour.size() && !estEnJeu(ordreDuTour.get(indexCourant))) {
            indexCourant++;
        }
        if (indexCourant < ordreDuTour.size()) {
            expirerBouclierCourant();
            return;
        }
        if (numeroTour >= nombreToursMax || plusPersonneNePeutAttaquer()) {
            terminerAuxPoints();
        } else {
            debuterTour();
        }
    }

    private void expirerBouclierCourant() {
        combattantCourant().ifPresent(acteur -> {
            try {
                Combattant modifiable = modifiable(acteur);
                if (modifiable.aBouclier()) {
                    modifiable.desactiverBouclier();
                    notifier(new BouclierExpire(modifiable));
                }
            } catch (IllegalStateException | IllegalArgumentException ignored) {
                // combattant en lecture seule : aucun bouclier à retirer
            }
        });
    }

    /**
     * Un combattant est en jeu s'il est vivant et qu'il lui reste de l'énergie.
     * L'énergie à 0 ou moins suffit à l'éliminer, même avant que son état soit mis à jour.
     */
    private boolean estEnJeu(EtatCombattant c) {
        return c.estVivant() && c.energie() > 0;
    }

    private List<EtatCombattant> enJeu() {
        List<EtatCombattant> enJeu = new ArrayList<>();
        for (EtatCombattant c : combattants) {
            if (estEnJeu(c)) {
                enJeu.add(c);
            }
        }
        return enJeu;
    }

    // ===================================================================== fin de partie

    /**
     * Termine la partie s'il reste au plus un combattant en jeu.
     *
     * @return vrai si la partie vient de se terminer
     */
    private boolean verifierDernierSurvivant() {
        List<EtatCombattant> restants = enJeu();
        if (restants.size() > 1) {
            return false;
        }
        // Un seul survivant : il gagne. Aucun (tous éliminés en même temps) : pas de vainqueur.
        terminer(restants.isEmpty() ? null : restants.get(0));
        return true;
    }

    /**
     * Partie bloquée : plus aucune munition et plus aucune bombe en attente. Les mines restantes ne
     * menacent que ceux qui marchent dessus ; personne ne pouvant plus attaquer, attendre la limite
     * de tours ne changerait rien.
     */
    private boolean plusPersonneNePeutAttaquer() {
        for (Engin engin : engins) {
            if (engin.estBombe()) {
                return false;
            }
        }
        for (EtatCombattant c : enJeu()) {
            if (c.tirs() > 0 || c.mines() > 0 || c.bombes() > 0) {
                return false;
            }
        }
        return true;
    }

    /** Limite de tours atteinte : le combattant qui a le plus d'énergie gagne, sauf égalité. */
    private void terminerAuxPoints() {
        EtatCombattant meilleur = null;
        boolean egalite = false;
        for (EtatCombattant c : enJeu()) {
            if (meilleur == null || c.energie() > meilleur.energie()) {
                meilleur = c;
                egalite = false;
            } else if (c.energie() == meilleur.energie()) {
                egalite = true;
            }
        }
        terminer(egalite ? null : meilleur);
    }

    private void terminer(EtatCombattant gagnant) {
        terminee = true;
        vainqueur = gagnant;
        notifier(new PartieTerminee(gagnant, numeroTour));
    }

    // ===================================================================== événements

    private void notifier(Evenement evenement) {
        diffuseur.notifier(evenement);
    }

    /** Annonce le combattant qui a la main, sauf si la partie vient de se terminer. */
    private void annoncerJoueurCourant() {
        combattantCourant().ifPresent(c -> notifier(new TourDuCombattant(c, numeroTour)));
    }

    /** Annonce, une seule fois chacun, les combattants sortis du jeu depuis la dernière annonce. */
    private void annoncerEliminations() {
        for (EtatCombattant c : combattants) {
            if (!estEnJeu(c) && eliminationsAnnoncees.add(c.identifiant())) {
                notifier(new CombattantElimine(c));
            }
        }
    }

    // ===================================================================== lecture (Plateau)

    @Override
    public int nombreLignes() {
        return grille.nombreLignes();
    }

    @Override
    public int nombreColonnes() {
        return grille.nombreColonnes();
    }

    @Override
    public boolean estMur(Position position) {
        return grille.estMur(position);
    }

    @Override
    public boolean aPastille(Position position) {
        return grille.aPastille(position);
    }

    @Override
    public List<EtatCombattant> combattants() {
        return List.copyOf(combattants);
    }

    @Override
    public Optional<EtatCombattant> combattantEn(Position position) {
        for (EtatCombattant c : combattants) {
            if (estEnJeu(c) && c.position().equals(position)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<EtatEngin> engins() {
        return List.copyOf(engins);
    }

    @Override
    public int numeroTour() {
        return numeroTour;
    }

    @Override
    public Optional<EtatCombattant> combattantCourant() {
        if (!demarree || terminee || indexCourant >= ordreDuTour.size()) {
            return Optional.empty();
        }
        return Optional.of(ordreDuTour.get(indexCourant));
    }

    @Override
    public List<EtatCombattant> ordreDuTour() {
        return List.copyOf(ordreDuTour);
    }

    @Override
    public boolean estTerminee() {
        return terminee;
    }

    @Override
    public Optional<EtatCombattant> vainqueur() {
        return Optional.ofNullable(vainqueur);
    }

    @Override
    public void ajouterEcouteur(EcouteurPartie ecouteur) {
        diffuseur.ajouter(ecouteur);
    }

    @Override
    public void retirerEcouteur(EcouteurPartie ecouteur) {
        diffuseur.retirer(ecouteur);
    }

    // ===================================================================== opérations (ContexteAction)

    /**
     * Renvoie la configuration de la partie.
     *
     * @return configuration du jeu
     */
    public ConfigurationJeu configuration() {
        return configuration;
    }

    @Override
    public void passer(EtatCombattant acteur) {
        // Attendre ne change rien et ne coûte aucune énergie
        notifier(new CombattantAPasse(acteur));
    }

    @Override
    public void deplacer(EtatCombattant acteur, Direction direction) {
        Objects.requireNonNull(acteur, "acteur");
        Objects.requireNonNull(direction, "direction");

        Position depart = acteur.position();
        Position cible = depart.avancer(direction);

        if (grille.estMur(cible) || combattantEn(cible).isPresent()) {
            throw new IllegalArgumentException("déplacement impossible vers la case " + cible);
        }

        Combattant combattant = modifiable(acteur);
        combattant.retirerEnergie(configuration.getCoutDeplacement());
        combattant.deplacerVers(cible);

        notifier(new CombattantDeplace(combattant, depart, cible));

        if (grille.aPastille(cible)) {
            int soin = grille.ramasserPastille(cible);
            combattant.soignerEnergie(soin);
            notifier(new PastilleRamassee(combattant, cible, soin));
        }
        declencherEnginSous(combattant);          // une mine ou une bombe sous ses pieds explose
    }

    @Override
    public void tirer(EtatCombattant acteur, boolean horizontal) {
        Combattant tireur = modifiable(acteur);
        tireur.consommerTir();
        tireur.retirerEnergie(configuration.getCoutTir());
        int portee = porteeDe(tireur);
        List<Combattant> touches = LigneDeTir.cibles(grille, combattants, tireur.position(), horizontal, portee);
        notifier(new TirEffectue(tireur, horizontal,
                LigneDeTir.trajectoire(grille, tireur.position(), horizontal, portee),
                List.copyOf(touches)));
        for (Combattant cible : touches) {
            // Le bouclier protège des tirs
            if (cible.aBouclier()) {
                notifier(new AttaqueBloquee(cible));
            } else {
                toucher(cible, configuration.getDegatsTir());
            }
        }
    }

    /**
     * La portée du tir d'un combattant : celle de son type, ou à défaut celle de la configuration.
     *
     * @param combattant le tireur
     * @return la portée d
     */
    public int porteeDe(EtatCombattant combattant) {
        return combattant.portee() > 0 ? combattant.portee() : configuration.getPorteeTir();
    }

    /**
     * Les dégâts réellement subis, une fois l'armure déduite. Une attaque qui porte retire toujours
     * au moins 1 point.
     *
     * @param degatsBruts les dégâts de l'arme
     * @param armure      l'armure de la victime, en pourcentage
     * @return les dégâts subis
     */
    public static int degatsApresArmure(int degatsBruts, int armure) {
        if (degatsBruts <= 0) {
            return 0;
        }
        return Math.max(1, Math.round(degatsBruts * (100 - armure) / 100f));
    }

    /** Retire des dégâts à un combattant, réduits par son armure, et l'annonce. */
    private void toucher(Combattant cible, int degatsBruts) {
        int degats = degatsApresArmure(degatsBruts, cible.armure());
        cible.retirerEnergie(degats);
        notifier(new CombattantTouche(cible, degats));
    }

    @Override
    public void poserEngin(EtatCombattant acteur, Position cible, boolean estBombe, boolean visiblePourTous) {
        Combattant poseur = modifiable(acteur);
        if (estBombe) {
            poseur.consommerBombe();
        } else {
            poseur.consommerMine();
        }
        poseur.retirerEnergie(configuration.getCoutPose());
        Engin engin = new Engin(cible, poseur.identifiant(), estBombe, visiblePourTous, configuration.getDelaiBombe());
        engins.add(engin);
        notifier(new EnginPose(poseur, engin));
    }

    @Override
    public void activerBouclier(EtatCombattant acteur) {
        Objects.requireNonNull(acteur, "acteur");
        Combattant combattant = modifiable(acteur);
        combattant.retirerEnergie(configuration.getCoutBouclier());
        combattant.activerBouclier();
        notifier(new BouclierActive(combattant));
    }

    /**
     * Fait exploser l'engin qui se trouve sous un combattant, s'il y en a un.
     *
     * <p>À appeler par le déplacement chaque fois qu'un combattant arrive sur une case.
     *
     * @param victime le combattant qui vient d'arriver sur sa case
     */
    void declencherEnginSous(Combattant victime) {
        for (Engin engin : List.copyOf(engins)) {
            if (engin.position().equals(victime.position())) {
                exploser(engin);
            }
        }
    }

    // ===================================================================== engins

    /** Avance le compte à rebours de chaque bombe, et fait exploser celles qui arrivent à 0. */
    /** Annonce chaque arme dont l'action vient d'utiliser la dernière munition. */
    private void annoncerArmesVides(EtatCombattant acteur, int[] avant) {
        int[] apres = {acteur.tirs(), acteur.mines(), acteur.bombes()};
        String[] armes = {"tirs", "mines", "bombes"};
        for (int i = 0; i < armes.length; i++) {
            if (avant[i] > 0 && apres[i] == 0) {
                notifier(new MunitionsEpuisees(acteur, armes[i]));
            }
        }
    }

    private void decompterBombes() {
        for (Engin engin : List.copyOf(engins)) {
            if (engin.estBombe() && engin.decompter()) {
                exploser(engin);
            }
        }
    }

    /**
     * Fait exploser un engin et le retire de la grille. Si les réactions en chaîne sont activées,
     * les engins pris dans le souffle explosent à leur tour (parcours en largeur : chaque engin
     * n'explose qu'une fois).
     */
    private void exploser(Engin premier) {
        Deque<Engin> file = new ArrayDeque<>();
        file.add(premier);
        engins.remove(premier);
        while (!file.isEmpty()) {
            Set<Position> zone = exploserSeul(file.poll());
            if (configuration.isReactionEnChaine()) {
                for (Engin autre : List.copyOf(engins)) {
                    if (zone.contains(autre.position())) {
                        engins.remove(autre);
                        file.add(autre);
                    }
                }
            }
        }
    }

    /**
     * Une seule explosion. Une mine touche sa case ; une bombe touche sa case et les 8 voisines.
     * Le bouclier protège des bombes ; des mines seulement si la configuration le prévoit.
     *
     * @return la zone soufflée
     */
    private Set<Position> exploserSeul(Engin engin) {
        Set<Position> zone = new HashSet<>();
        zone.add(engin.position());
        int degats = configuration.getDegatsMine();
        if (engin.estBombe()) {
            zone.addAll(engin.position().voisines8());
            degats = configuration.getDegatsBombe();
        }
        zone.removeIf(grille::estMur);
        List<EtatCombattant> dansLaZone = new ArrayList<>();
        for (Combattant c : combattants) {
            if (estEnJeu(c) && zone.contains(c.position())) {
                dansLaZone.add(c);
            }
        }
        notifier(new Explosion(engin, Set.copyOf(zone), dansLaZone));
        boolean bouclierEfficace = engin.estBombe() || configuration.isBouclierContreMines();
        for (Combattant c : combattants) {
            boolean protege = bouclierEfficace && c.aBouclier();
            if (dansLaZone.contains(c)) {
                if (protege) {
                    notifier(new AttaqueBloquee(c));
                } else {
                    toucher(c, degats);
                }
            }
        }
        return zone;
    }

    /** Retrouve, parmi les combattants de la partie, la version modifiable d'un combattant. */
    private Combattant modifiable(EtatCombattant etat) {
        for (Combattant c : combattants) {
            if (c.identifiant() == etat.identifiant()) {
                return c;
            }
        }
        throw new IllegalArgumentException("combattant inconnu : " + etat.nom());
    }
}