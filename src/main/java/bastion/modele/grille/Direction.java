package bastion.modele.grille;

/**
 * Les 4 directions de déplacement autorisées par le sujet.
 *
 * <p>Chaque direction est un petit vecteur (décalage en ligne, décalage en colonne).
 */
public enum Direction {
    /** Vers le haut : une ligne de moins. */
    HAUT(-1, 0),
    /** Vers le bas : une ligne de plus. */
    BAS(1, 0),
    /** Vers la gauche : une colonne de moins. */
    GAUCHE(0, -1),
    /** Vers la droite : une colonne de plus. */
    DROITE(0, 1);

    private final int decalageLigne;
    private final int decalageColonne;

    Direction(int decalageLigne, int decalageColonne) {
        this.decalageLigne = decalageLigne;
        this.decalageColonne = decalageColonne;
    }

    /**
     * Décalage en ligne.
     *
     * @return -1, 0 ou 1
     */
    public int decalageLigne() {
        return decalageLigne;
    }

    /**
     * Décalage en colonne.
     *
     * @return -1, 0 ou 1
     */
    public int decalageColonne() {
        return decalageColonne;
    }
}
