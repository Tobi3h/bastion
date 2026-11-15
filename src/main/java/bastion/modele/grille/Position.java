package bastion.modele.grille;

import java.util.ArrayList;
import java.util.List;

/**
 * Une case de la grille, repérée par sa ligne et sa colonne.
 *
 * <p>Immuable : pour « bouger », on crée une nouvelle position.
 *
 * @param ligne   ligne, 0 en haut
 * @param colonne colonne, 0 à gauche
 */
public record Position(int ligne, int colonne) {

    /**
     * Case voisine dans une direction. Ne modifie pas cette position elle en renvoie une nouvelle.
     *
     * @param d direction
     * @return la case voisine dans cette direction (éventuellement hors grille)
     */
    public Position avancer(Direction d) {
        return new Position(ligne + d.decalageLigne(), colonne + d.decalageColonne());
    }

    /**
     * Les 4 voisines orthogonales (haut, bas, gauche, droite).
     *
     * @return les 4 voisines (éventuellement hors grille)
     */
    public List<Position> voisines4() {
        List<Position> voisines = new ArrayList<>(4);
        for (Direction d : Direction.values()) {
            voisines.add(avancer(d));
        }
        return voisines;
    }

    /**
     * Les 8 voisines, diagonales comprises (cases où l'on peut poser un engin).
     *
     * @return les 8 voisines (éventuellement hors grille)
     */
    public List<Position> voisines8() {
        List<Position> voisines = new ArrayList<>(8);
        for (int dl = -1; dl <= 1; dl++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dl != 0 || dc != 0) {
                    voisines.add(new Position(ligne + dl, colonne + dc));
                }
            }
        }
        return voisines;
    }

    /**
     * Notation lisible, comme aux échecs : colonne en lettre, ligne en chiffre.
     *
     * @return par exemple {@code C7}
     */
    public String libelle() {
        return libelleColonne(colonne) + (ligne + 1);
    }

    /**
     * Lettre d'une colonne : A à Z, puis AA, AB…
     *
     * @param colonne indice de colonne
     * @return la lettre (ou paire de lettres) correspondante
     */
    public static String libelleColonne(int colonne) {
        return colonne < 26 ? String.valueOf((char) ('A' + colonne))
                : libelleColonne(colonne / 26 - 1) + (char) ('A' + colonne % 26);
    }
}
