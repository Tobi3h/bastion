package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Un combattant n'a plus d'énergie et quitte le jeu.
 *
 * @param combattant combattant éliminé
 */
public record CombattantElimine(EtatCombattant combattant) implements Evenement {
}
