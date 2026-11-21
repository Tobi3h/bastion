package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Le bouclier d'un combattant a expiré au début de son nouveau tour de jeu.
 *
 * @param combattant combattant dont le bouclier expire
 */
public record BouclierExpire(EtatCombattant combattant) implements Evenement {
}
