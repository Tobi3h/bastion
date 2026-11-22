package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;

/**
 * Une pastille d'énergie a été ramassée par un combattant.
 *
 * @param combattant combattant ayant collecté la pastille
 * @param position   case de la pastille
 * @param energie    valeur d'énergie récupérée
 */
public record PastilleRamassee(EtatCombattant combattant, Position position, int energie)
        implements Evenement {
}
