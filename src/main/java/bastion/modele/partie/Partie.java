package bastion.modele.partie;

import bastion.modele.action.Action;
import bastion.modele.action.ContexteAction;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.EcouteurPartie;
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
 * <p>Un <b>tour</b> se termine quand chaque combattant vivant a joué une fois. Au début de
 * chaque tour, la {@link StrategieOrdre} décide de l'ordre de passage.
 */
public final class Partie implements ContexteAction {

    private final Grille grille;
    private final List<EtatCombattant> combattants;
    private final StrategieOrdre strategieOrdre;
    // Provisoire : sera remplacé par le DiffuseurEvenements de US11 une fois fusionné
    private final List<EcouteurPartie> ecouteurs = new ArrayList<>();

    private boolean demarree;
    private int numeroTour;
    private List<EtatCombattant> ordreDuTour = List.of();
    private int indexCourant;

    /**
     * Prépare une partie. Elle ne commence qu'à l'appel de {@link #demarrer()}.
     *
     * @param grille         le terrain, déjà rempli
     * @param combattants    les combattants, déjà placés (au moins 2, identifiants tous différents)
     * @param strategieOrdre la règle d'ordre de passage
     */
    public Partie(Grille grille, List<? extends EtatCombattant> combattants, StrategieOrdre strategieOrdre) {
        this.grille = Objects.requireNonNull(grille, "grille");
        this.strategieOrdre = Objects.requireNonNull(strategieOrdre, "strategieOrdre");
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
        debuterTour();
    }

    /**
     * Fait jouer une action au combattant courant, puis donne la main au suivant.
     *
     * <p>Une action interdite n'est pas exécutée, mais le combattant perd quand même son tour.
     *
     * @param action le coup choisi par le combattant courant
     * @return vrai si l'action a été exécutée, faux si elle était interdite
     */
    public boolean jouer(Action action) {
        Objects.requireNonNull(action, "action");
        if (!demarree) {
            throw new IllegalStateException("la partie n'est pas démarrée");
        }
        EtatCombattant acteur = combattantCourant()
                .orElseThrow(() -> new IllegalStateException("aucun combattant ne peut jouer"));

        boolean permise = action.estPermise(this, acteur);
        if (permise) {
            action.executer(this, acteur);
        }
        joueurSuivant();
        return permise;
    }

    private void debuterTour() {
        numeroTour++;
        ordreDuTour = strategieOrdre.ordonner(vivants());
        indexCourant = 0;
    }

    private void joueurSuivant() {
        indexCourant++;
        // On saute ceux qui sont morts depuis le début du tour
        while (indexCourant < ordreDuTour.size() && !ordreDuTour.get(indexCourant).estVivant()) {
            indexCourant++;
        }
        if (indexCourant >= ordreDuTour.size()) {
            debuterTour();
        }
    }

    private List<EtatCombattant> vivants() {
        List<EtatCombattant> vivants = new ArrayList<>();
        for (EtatCombattant c : combattants) {
            if (c.estVivant()) {
                vivants.add(c);
            }
        }
        return vivants;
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
            if (c.estVivant() && c.position().equals(position)) {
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
        if (!demarree || indexCourant >= ordreDuTour.size()) {
            return Optional.empty();
        }
        return Optional.of(ordreDuTour.get(indexCourant));
    }

    @Override
    public boolean estTerminee() {
        return false; // US10 : élimination et victoire
    }

    @Override
    public Optional<EtatCombattant> vainqueur() {
        return Optional.empty(); // US10 : élimination et victoire
    }

    @Override
    public void ajouterEcouteur(EcouteurPartie ecouteur) {
        ecouteurs.add(Objects.requireNonNull(ecouteur, "ecouteur"));
    }

    @Override
    public void retirerEcouteur(EcouteurPartie ecouteur) {
        ecouteurs.remove(ecouteur);
    }

    // ===================================================================== opérations (ContexteAction)

    @Override
    public void passer(EtatCombattant acteur) {
        // Attendre ne change rien et ne coûte aucune énergie
    }

    @Override
    public void deplacer(EtatCombattant acteur, Direction direction) {
        throw new UnsupportedOperationException("déplacement : US06");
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
        throw new UnsupportedOperationException("bouclier : US09");
    }
}
