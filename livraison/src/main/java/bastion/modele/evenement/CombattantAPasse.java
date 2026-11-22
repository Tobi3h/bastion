package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Un combattant n'a rien fait.
 *
 * @param combattant combattant
 */
public record CombattantAPasse(EtatCombattant combattant) implements Evenement {
}
