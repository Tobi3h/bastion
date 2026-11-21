package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;

/**
 * Les opérations que les actions ont le droit de demander au moteur (le « récepteur » du pattern Command).
 *
 * <p>La partie l'implémente. Chaque opération applique la règle du sujet et retire
 * son coût en énergie. Cette interface évite que le package action dépende du moteur.
 */
public interface ContexteAction extends Plateau {

    /**
     * Déplace un combattant d'une case ; ramasse la pastille et déclenche la mine éventuelles.
     *
     * @param acteur    le combattant
     * @param direction la direction
     */
    void deplacer(EtatCombattant acteur, Direction direction);

    /**
     * Pose une mine ou une bombe sur l'une des 8 cases voisines.
     *
     * @param acteur          le combattant
     * @param cible           la case visée
     * @param estBombe        vrai pour une bombe, faux pour une mine
     * @param visiblePourTous vrai si tous les combattants la voient, faux si seul le poseur la voit
     */
    void poserEngin(EtatCombattant acteur, Position cible, boolean estBombe, boolean visiblePourTous);

    /**
     * Tire sur la ligne ou la colonne du combattant, des deux côtés, jusqu'à la portée.
     *
     * @param acteur     le combattant
     * @param horizontal vrai pour un tir sur la ligne, faux pour un tir sur la colonne
     */
    void tirer(EtatCombattant acteur, boolean horizontal);

    /**
     * Active le bouclier jusqu'au prochain tour du combattant.
     *
     * @param acteur le combattant
     */
    void activerBouclier(EtatCombattant acteur);

    /**
     * Ne rien faire ce tour-ci.
     *
     * @param acteur le combattant
     */
    void passer(EtatCombattant acteur);
}
