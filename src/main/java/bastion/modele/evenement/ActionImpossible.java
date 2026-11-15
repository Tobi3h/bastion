package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * L'action demandée était impossible (elle compte alors comme une inaction).
 *
 * @param combattant combattant
 * @param raison     explication
 */
public record ActionImpossible(EtatCombattant combattant, String raison) implements Evenement {
}
