package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Le bouclier d'un combattant vient d'arrêter un tir ou une explosion : il ne perd rien.
 *
 * @param combattant le combattant protégé
 */
public record AttaqueBloquee(EtatCombattant combattant) implements Evenement {
}
