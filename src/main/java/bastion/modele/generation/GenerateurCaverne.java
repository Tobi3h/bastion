package bastion.modele.generation;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Random;

/**
 * Caverne aux galeries naturelles, obtenue par automate cellulaire : on part d'un bruit aléatoire,
 * puis chaque case devient un mur si assez de ses 8 voisines en sont, ce qui lisse le bruit en
 * galeries. Les cases isolées sont ensuite murées pour que toute la caverne communique.
 */
public final class GenerateurCaverne implements GridGenerator {

    private static final int ETAPES_LISSAGE = 3;
    private static final int ESSAIS = 20;
    /** Un mur reste un mur avec au moins 4 voisins murés ; une case libre le devient avec au moins 5. */
    private static final int VOISINS_GARDER = 4;
    private static final int VOISINS_CREER = 5;

    private final double densiteMurs;
    private final int nbPastilles;
    private final int energiePastille;

    /**
     * Crée le générateur.
     *
     * @param densiteMurs     proportion de murs visée, entre 0 et 0,5
     * @param nbPastilles     nombre de pastilles à poser (au plus)
     * @param energiePastille énergie rendue par chaque pastille
     */
    public GenerateurCaverne(double densiteMurs, int nbPastilles, int energiePastille) {
        if (densiteMurs < 0 || nbPastilles < 0 || energiePastille <= 0) {
            throw new IllegalArgumentException("paramètres de génération invalides");
        }
        this.densiteMurs = Math.min(densiteMurs, 0.5);
        this.nbPastilles = nbPastilles;
        this.energiePastille = energiePastille;
    }

    @Override
    public List<Position> generer(Grille grille, int nbJoueurs, Random hasard) {
        int essais = 0;
        int casesMin = Math.max(nbJoueurs * 4, grille.nombreLignes() * grille.nombreColonnes() / 2);
        do {
            OutilsGeneration.vider(grille);
            creuser(grille, hasard);
        } while (OutilsGeneration.garderLaPlusGrandeZone(grille) < casesMin && ++essais < ESSAIS);
        if (grille.nombreCasesLibres() < nbJoueurs * 4) {
            OutilsGeneration.vider(grille);         // caverne trop fermée : arène dégagée
        }
        List<Position> departs = OutilsGeneration.departsEloignes(grille, nbJoueurs, hasard);
        OutilsGeneration.semerPastilles(grille, nbPastilles, energiePastille, departs, hasard);
        return List.copyOf(departs);
    }

    private void creuser(Grille grille, Random hasard) {
        int lignes = grille.nombreLignes();
        int colonnes = grille.nombreColonnes();
        double remplissage = 0.25 + densiteMurs * 0.6;
        boolean[][] mur = new boolean[lignes][colonnes];
        for (int l = 0; l < lignes; l++) {
            for (int c = 0; c < colonnes; c++) {
                mur[l][c] = hasard.nextDouble() < remplissage;
            }
        }
        for (int etape = 0; etape < ETAPES_LISSAGE; etape++) {
            boolean[][] suivant = new boolean[lignes][colonnes];
            for (int l = 0; l < lignes; l++) {
                for (int c = 0; c < colonnes; c++) {
                    int n = voisinsMures(mur, l, c);
                    suivant[l][c] = mur[l][c] ? n >= VOISINS_GARDER : n >= VOISINS_CREER;
                }
            }
            mur = suivant;
        }
        for (int l = 0; l < lignes; l++) {
            for (int c = 0; c < colonnes; c++) {
                if (mur[l][c]) {
                    grille.placerMur(new Position(l, c));
                }
            }
        }
    }

    /** Les cases hors de la grille ne comptent pas comme des murs : les bords restent ouverts. */
    private static int voisinsMures(boolean[][] mur, int ligne, int colonne) {
        int n = 0;
        for (int dl = -1; dl <= 1; dl++) {
            for (int dc = -1; dc <= 1; dc++) {
                int l = ligne + dl;
                int c = colonne + dc;
                boolean dedans = l >= 0 && l < mur.length && c >= 0 && c < mur[0].length;
                if ((dl != 0 || dc != 0) && dedans && mur[l][c]) {
                    n++;
                }
            }
        }
        return n;
    }
}
