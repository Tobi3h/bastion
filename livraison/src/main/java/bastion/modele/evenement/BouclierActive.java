package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Un combattant a activé son bouclier protecteur.
 *
 * @param combattant combattant protégé
 */
public record BouclierActive(EtatCombattant combattant) implements Evenement {
}
