package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;

/**
 * Un combattant s'est déplacé d'une case sur le plateau.
 *
 * @param combattant combattant qui a bougé
 * @param depart     case d'origine
 * @param arrivee    case de destination
 */
public record CombattantDeplace(EtatCombattant combattant, Position depart, Position arrivee)
        implements Evenement {
}
