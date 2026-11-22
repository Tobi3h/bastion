package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * C'est au tour d'un combattant de jouer.
 *
 * @param combattant combattant actif
 * @param tour       tour en cours
 */
public record TourDuCombattant(EtatCombattant combattant, int tour) implements Evenement {
}
