package bastion.vue.plateau;

import bastion.modele.grille.Position;
import java.util.Optional;

/**
 * Correspondance entre les cases de la grille et les pixels : taille de case et origine du plateau
 * centré dans le composant.
 *
 * @param cote     taille d'une case en pixels
 * @param origineX abscisse du coin haut-gauche de la grille
 * @param origineY ordonnée du coin haut-gauche de la grille
 * @param lignes   nombre de lignes
 * @param colonnes nombre de colonnes
 */
public record GeometriePlateau(double cote, double origineX, double origineY, int lignes, int colonnes) {

    /** Taille minimale d'une case, pour que le plateau reste lisible dans une petite fenêtre. */
    private static final double COTE_MIN = 8;

    /**
     * La plus grande géométrie qui tient dans la zone donnée.
     *
     * @param largeur  largeur disponible
     * @param hauteur  hauteur disponible
     * @param lignes   nombre de lignes
     * @param colonnes nombre de colonnes
     * @param marge    marge autour de la grille (coordonnées, cadre)
     * @return la géométrie
     */
    public static GeometriePlateau ajuster(int largeur, int hauteur, int lignes, int colonnes, double marge) {
        double cote = Math.max(COTE_MIN, Math.floor(Math.min((largeur - 2 * marge) / colonnes,
                (hauteur - 2 * marge) / lignes)));
        double ox = Math.floor((largeur - cote * colonnes) / 2);
        double oy = Math.floor((hauteur - cote * lignes) / 2);
        return new GeometriePlateau(cote, ox, oy, lignes, colonnes);
    }

    /**
     * Le bord gauche d'une colonne.
     *
     * @param colonne la colonne
     * @return son abscisse
     */
    public double x(double colonne) {
        return origineX + colonne * cote;
    }

    /**
     * Le bord haut d'une ligne.
     *
     * @param ligne la ligne
     * @return son ordonnée
     */
    public double y(double ligne) {
        return origineY + ligne * cote;
    }

    /**
     * Le centre d'une colonne (éventuellement fractionnaire, pendant un déplacement animé).
     *
     * @param colonne la colonne
     * @return l'abscisse du centre
     */
    public double cx(double colonne) {
        return origineX + (colonne + 0.5) * cote;
    }

    /**
     * Le centre d'une ligne (éventuellement fractionnaire).
     *
     * @param ligne la ligne
     * @return l'ordonnée du centre
     */
    public double cy(double ligne) {
        return origineY + (ligne + 0.5) * cote;
    }

    /**
     * La largeur de la grille.
     *
     * @return la largeur en pixels
     */
    public double largeur() {
        return colonnes * cote;
    }

    /**
     * La hauteur de la grille.
     *
     * @return la hauteur en pixels
     */
    public double hauteur() {
        return lignes * cote;
    }

    /**
     * La case sous un point.
     *
     * @param px abscisse
     * @param py ordonnée
     * @return la case, ou vide si le point est hors de la grille
     */
    public Optional<Position> caseEn(double px, double py) {
        int c = (int) Math.floor((px - origineX) / cote);
        int l = (int) Math.floor((py - origineY) / cote);
        boolean dedans = l >= 0 && l < lignes && c >= 0 && c < colonnes;
        return dedans ? Optional.of(new Position(l, c)) : Optional.empty();
    }
}
