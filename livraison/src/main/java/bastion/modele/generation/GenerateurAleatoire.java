package bastion.modele.generation;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Stratégie de génération aléatoire : murs, départs et pastilles placés au hasard.
 *
 * <p>Garanties : les cases libres restent toutes reliées (un mur qui isolerait une zone
 * est aussitôt retiré), et les départs sont libres, distincts et éloignés d'au moins
 * {@code distanceMin} cases. Avec la même graine de hasard, on obtient la même grille.
 */
public final class GenerateurAleatoire implements GridGenerator {

    /** Nombre d'essais autorisés par élément à placer, pour éviter une boucle infinie. */
    private static final int ESSAIS_PAR_ELEMENT = 10;

    /** Nombre d'essais maximum pour trouver tous les départs. */
    private static final int ESSAIS_DEPARTS = 1000;

    private final int nbMurs;
    private final int nbPastilles;
    private final int energiePastille;
    private final int distanceMin;

    /**
     * Crée un générateur aléatoire.
     *
     * @param nbMurs          nombre de murs à poser (au plus)
     * @param nbPastilles     nombre de pastilles à poser (au plus)
     * @param energiePastille énergie rendue par chaque pastille
     * @param distanceMin     distance minimale entre deux départs, en nombre de cases
     */
    public GenerateurAleatoire(int nbMurs, int nbPastilles, int energiePastille, int distanceMin) {
        if (nbMurs < 0 || nbPastilles < 0 || energiePastille <= 0 || distanceMin < 1) {
            throw new IllegalArgumentException("paramètres de génération invalides");
        }
        this.nbMurs = nbMurs;
        this.nbPastilles = nbPastilles;
        this.energiePastille = energiePastille;
        this.distanceMin = distanceMin;
    }

    @Override
    public List<Position> generer(Grille grille, int nbJoueurs, Random hasard) {
        if (nbJoueurs < 1) {
            throw new IllegalArgumentException("nombre de joueurs invalide : " + nbJoueurs);
        }
        placerMurs(grille, hasard);
        List<Position> departs = choisirDeparts(grille, nbJoueurs, hasard);
        placerPastilles(grille, departs, hasard);
        return List.copyOf(departs);
    }

    /**
     * Pose les murs un par un, en retirant tout mur qui isolerait une zone de la grille.
     *
     * @param grille la grille à remplir
     * @param hasard la source de hasard
     */
    private void placerMurs(Grille grille, Random hasard) {
        int poses = 0;
        int essais = 0;
        while (poses < nbMurs && essais < nbMurs * ESSAIS_PAR_ELEMENT) {
            essais++;
            Position p = positionAuHasard(grille, hasard);
            if (!grille.estMur(p)) {
                grille.placerMur(p);
                if (Connexite.casesLibresReliees(grille)) {
                    poses++;
                } else {
                    grille.retirerMur(p);
                }
            }
        }
    }

    /**
     * Choisit les positions de départ : des cases libres, assez éloignées les unes des autres.
     *
     * @param grille    la grille déjà murée
     * @param nbJoueurs le nombre de départs à trouver
     * @param hasard    la source de hasard
     * @return les positions de départ
     */
    private List<Position> choisirDeparts(Grille grille, int nbJoueurs, Random hasard) {
        List<Position> departs = new ArrayList<>();
        int essais = 0;
        while (departs.size() < nbJoueurs && essais < ESSAIS_DEPARTS) {
            essais++;
            Position p = positionAuHasard(grille, hasard);
            if (!grille.estMur(p) && assezLoin(p, departs)) {
                departs.add(p);
            }
        }
        if (departs.size() < nbJoueurs) {
            throw new IllegalStateException("impossible de placer " + nbJoueurs
                    + " départs éloignés d'au moins " + distanceMin + " cases");
        }
        return departs;
    }

    /**
     * Pose les pastilles sur des cases libres, qui ne sont ni un départ ni déjà une pastille.
     *
     * @param grille  la grille à remplir
     * @param departs les positions de départ, à laisser vides
     * @param hasard  la source de hasard
     */
    private void placerPastilles(Grille grille, List<Position> departs, Random hasard) {
        int posees = 0;
        int essais = 0;
        while (posees < nbPastilles && essais < nbPastilles * ESSAIS_PAR_ELEMENT) {
            essais++;
            Position p = positionAuHasard(grille, hasard);
            if (!grille.estMur(p) && !grille.aPastille(p) && !departs.contains(p)) {
                grille.ajouterPastille(p, energiePastille);
                posees++;
            }
        }
    }

    /**
     * Indique si une case est assez loin de tous les départs déjà choisis.
     *
     * @param p       la case candidate
     * @param departs les départs déjà choisis
     * @return vrai si la case est à au moins {@code distanceMin} de chacun
     */
    private boolean assezLoin(Position p, List<Position> departs) {
        for (Position autre : departs) {
            if (distance(p, autre) < distanceMin) {
                return false;
            }
        }
        return true;
    }

    /**
     * Une case tirée au hasard dans la grille.
     *
     * @param grille la grille
     * @param hasard la source de hasard
     * @return une position dans la grille
     */
    private static Position positionAuHasard(Grille grille, Random hasard) {
        return new Position(hasard.nextInt(grille.nombreLignes()),
                hasard.nextInt(grille.nombreColonnes()));
    }

    /**
     * Distance entre deux cases en nombre de pas dans les 4 directions (distance de Manhattan).
     *
     * @param a première case
     * @param b deuxième case
     * @return le nombre de pas
     */
    static int distance(Position a, Position b) {
        return Math.abs(a.ligne() - b.ligne()) + Math.abs(a.colonne() - b.colonne());
    }
}