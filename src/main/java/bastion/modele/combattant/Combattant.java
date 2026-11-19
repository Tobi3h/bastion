package bastion.modele.combattant;

/**
 * Un combattant modifiable : ce que le moteur a le droit de changer pendant la partie.
 *
 * <p>Les vues et les robots n'en voient que la partie en lecture, {@link EtatCombattant}.
 * Seul le moteur manipule ce type.
 */
public interface Combattant extends EtatCombattant {

    /**
     * Retire de l'énergie (dégâts ou coût d'une action). À 0 ou moins, le combattant est éliminé.
     *
     * @param valeur l'énergie à retirer, positive ou nulle
     */
    void retirerEnergie(int valeur);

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
}