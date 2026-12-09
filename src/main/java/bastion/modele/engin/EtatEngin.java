package bastion.modele.engin;

import bastion.modele.grille.Position;

/**
 * Une mine ou une bombe posée sur la grille, en lecture seule.
 */
public interface EtatEngin {

    /**
     * Case occupée.
     *
     * @return la position
     */
    Position position();

    /**
     * Combattant qui a posé l'engin.
     *
     * @return l'identifiant du propriétaire
     */
    int identifiantProprietaire();

    /**
     * Distingue la bombe (explose après un délai) de la mine (explose quand on marche dessus).
     *
     * @return vrai pour une bombe, faux pour une mine
     */
    boolean estBombe();

    /**
     * Règle de visibilité : un engin public est vu par tous, un engin caché seulement par son propriétaire.
     *
     * @param identifiantCombattant combattant qui regarde
     * @return vrai si ce combattant voit l'engin
     */
    boolean estVisiblePar(int identifiantCombattant);

    /**
     * Nombre de tours avant l'explosion d'une bombe (sans objet pour une mine). Les robots s'en
     * servent pour juger le danger d'une bombe.
     *
     * @return les tours restants
     */
    default int toursRestants() {
        return 0;
    }

    /**
     * Indique si l'engin est caché : seul son poseur le voit.
     *
     * @return vrai pour un engin caché, faux pour un engin visible de tous
     */
    default boolean estCache() {
        return !estVisiblePar(Integer.MIN_VALUE);
    }
}
