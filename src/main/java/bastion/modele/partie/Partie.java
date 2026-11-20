package bastion.modele.partie;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Action;
import bastion.modele.action.ContexteAction;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.BouclierExpire;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.DiffuseurEvenements;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TourCommence;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Le moteur de la partie, il fait jouer les combattants l'un après l'autre, tour par tour.
 *
 * <p>Un <b>tour</b> se termine quand chaque combattant en jeu a joué une fois. Au début de
 * chaque tour, la {@link StrategieOrdre} décide de l'ordre de passage.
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
    private final List<EtatCombattant> combattants;
    private final ConfigurationJeu configuration;
    private final StrategieOrdre strategieOrdre;
    private final int nombreToursMax;
    private final DiffuseurEvenements diffuseur = new DiffuseurEvenements();
    private final Set<Integer> eliminationsAnnoncees = new HashSet<>();

    private boolean demarree;
    private int numeroTour;
    private List<EtatCombattant> ordreDuTour = List.of();
    private int indexCourant;
    private boolean terminee;
    private EtatCombattant vainqueur;

    /**
     * Prépare une partie avec la configuration par défaut. Elle ne commence qu'à l'appel de {@link #demarrer()}.
     *
     * @param grille         le terrain, déjà rempli
     * @param combattants    les combattants, déjà placés (au moins 2, identifiants tous différents)
     * @param strategieOrdre la règle d'ordre de passage
     * @param nombreToursMax nombre de tours au bout duquel la partie s'arrête (au moins 1)
     */
    public Partie(Grille grille, List<? extends EtatCombattant> combattants, StrategieOrdre strategieOrdre,
                  int nombreToursMax) {
        this(grille, combattants, strategieOrdre, nombreToursMax, ConfigurationJeu.creerParDefaut());
    }

    /**
     * Prépare une partie avec une configuration personnalisée.
     *
     * @param grille         le terrain, déjà rempli
     * @param combattants    les combattants, déjà placés (au moins 2, identifiants tous différents)
     * @param strategieOrdre la règle d'ordre de passage
     * @param nombreToursMax nombre de tours au bout duquel la partie s'arrête (au moins 1)
     * @param configuration  les réglages de la partie (coûts, portée, dégâts...)
     */
    public Partie(Grille grille, List<? extends EtatCombattant> combattants, StrategieOrdre strategieOrdre,
                  int nombreToursMax, ConfigurationJeu configuration) {
        this.grille = Objects.requireNonNull(grille, "grille");
        this.strategieOrdre = Objects.requireNonNull(strategieOrdre, "strategieOrdre");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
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
            action.executer(this, acteur);
        } else {
            notifier(new ActionImpossible(acteur, "action impossible : " + action.decrire()));
        }
        annoncerEliminations();
        if (!verifierDernierSurvivant()) {
            joueurSuivant();
            annoncerJoueurCourant();
        }
        return permise;
    }

    private void debuterTour() {
        numeroTour++;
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
        if (numeroTour >= nombreToursMax) {
            terminerAuxPoints();
        } else {
            debuterTour();
        }
    }

    private void expirerBouclierCourant() {
        combattantCourant().ifPresent(acteur -> {
            try {
                Combattant modifiable = trouverCombattantModifiable(acteur);
                if (modifiable.aBouclier()) {
                    modifiable.desactiverBouclier();
                    notifier(new BouclierExpire(modifiable));
                }
            } catch (IllegalStateException | IllegalArgumentException ignored) {
                // Combattant non modifiable (cas de tests unitaires avec mocks simples)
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
        return combattants;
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
        return List.of(); // US08 : mines et bombes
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

        Combattant combattant = trouverCombattantModifiable(acteur);
        combattant.retirerEnergie(configuration.getCoutDeplacement());
        combattant.deplacerVers(cible);

        notifier(new CombattantDeplace(combattant, depart, cible));

        if (grille.aPastille(cible)) {
            int soin = grille.ramasserPastille(cible);
            combattant.soignerEnergie(soin);
            notifier(new PastilleRamassee(combattant, cible, soin));
        }
    }

    private Combattant trouverCombattantModifiable(EtatCombattant acteur) {
        for (EtatCombattant c : combattants) {
            if (c.identifiant() == acteur.identifiant()) {
                if (c instanceof Combattant modifiable) {
                    return modifiable;
                }
                throw new IllegalStateException("le combattant " + c.nom() + " n'est pas modifiable");
            }
        }
        throw new IllegalArgumentException("combattant inconnu : " + acteur.nom());
    }

    @Override
    public void tirer(EtatCombattant acteur, boolean horizontal) {
        throw new UnsupportedOperationException("tir : US07");
    }

    @Override
    public void poserEngin(EtatCombattant acteur, Position cible, boolean estBombe, boolean visiblePourTous) {
        throw new UnsupportedOperationException("pose d'engin : US08");
    }

    @Override
    public void activerBouclier(EtatCombattant acteur) {
        Objects.requireNonNull(acteur, "acteur");
        Combattant combattant = trouverCombattantModifiable(acteur);
        combattant.retirerEnergie(configuration.getCoutBouclier());
        combattant.activerBouclier();
        notifier(new BouclierActive(combattant));
    }
}
