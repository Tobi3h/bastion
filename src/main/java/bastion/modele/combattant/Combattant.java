package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Un combattant modifiable : opérations réservées au moteur de jeu.
 *
 * <p>Les vues et les robots n'en voient que la projection en lecture seule {@link EtatCombattant}.
 * Seul le moteur manipule ce type pour modifier l'état d'un combattant.
 */
public interface Combattant extends EtatCombattant {

    /**
     * Retire de l'énergie (dégâts d'une arme ou coût d'une action).
     *
     * @param valeur énergie à retirer, positive ou nulle
     */
    void retirerEnergie(int valeur);

    /**
     * Ajoute de l'énergie (par exemple lors du ramassage d'une pastille).
     *
     * @param valeur énergie à ajouter, positive ou nulle
     */
    void soignerEnergie(int valeur);

    /**
     * Modifie la position du combattant sur le plateau.
     *
     * @param nouvellePosition nouvelle position occupée
     */
    void deplacerVers(Position nouvellePosition);

    /**
     * Active le bouclier protecteur jusqu'au début de son prochain tour.
     */
    void activerBouclier();

    /**
     * Désactive le bouclier protecteur.
     */
    void desactiverBouclier();

    /**
     * Consomme une munition de tir.
     *
     * @throws IllegalStateException s'il ne reste aucun tir
     */
    void consommerTir();

    /**
     * Consomme une mine.
     *
     * @throws IllegalStateException s'il ne reste aucune mine
     */
    void consommerMine();

    /**
     * Consomme une bombe.
     *
     * @throws IllegalStateException s'il ne reste aucune bombe
     */
    void consommerBombe();

    /**
     * Renvoie le profil chiffré du type de ce combattant.
     *
     * @return profil du combattant
     */
    ProfilCombattant profil();
}
