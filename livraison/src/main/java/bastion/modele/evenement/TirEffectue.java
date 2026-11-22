package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import java.util.List;

/**
 * Un combattant vient de tirer (US11).
 *
 * @param tireur      le combattant qui a tiré
 * @param horizontal  vrai pour un tir sur la ligne, faux pour un tir sur la colonne
 * @param trajectoire les cases traversées par le tir, jusqu'au mur ou à la portée
 * @param touches     les combattants touchés
 */
public record TirEffectue(EtatCombattant tireur, boolean horizontal, List<Position> trajectoire,
                          List<EtatCombattant> touches) implements Evenement {
}
