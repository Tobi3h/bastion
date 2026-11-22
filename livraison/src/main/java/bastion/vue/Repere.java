package bastion.vue;

import bastion.modele.grille.Position;

/**
 * Passage entre cases de la grille et pixels : origine du dessin et côté d'une case.
 *
 * @param x0   abscisse du coin haut-gauche de la grille
 * @param y0   ordonnée du coin haut-gauche de la grille
 * @param cote côté d'une case en pixels
 */
record Repere(int x0, int y0, int cote) {

    /** Abscisse du bord gauche d'une colonne. */
    int x(int colonne) {
        return x0 + colonne * cote;
    }

    /** Ordonnée du bord haut d'une ligne. */
    int y(int ligne) {
        return y0 + ligne * cote;
    }

    /** Abscisse du centre d'une case. */
    double centreX(Position p) {
        return x0 + (p.colonne() + 0.5) * cote;
    }

    /** Ordonnée du centre d'une case. */
    double centreY(Position p) {
        return y0 + (p.ligne() + 0.5) * cote;
    }
}
