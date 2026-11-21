package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Un combattant vient de perdre de l'énergie à cause d'un tir ou d'une explosion (US11).
 *
 * @param combattant le combattant touché
 * @param degats     l'énergie perdue
 */
public record CombattantTouche(EtatCombattant combattant, int degats) implements Evenement {
}
