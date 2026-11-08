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
}
