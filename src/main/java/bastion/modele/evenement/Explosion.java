package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Set;

/**
 * Une mine ou une bombe vient d'exploser (US11). Une explosion se voit de tous.
 *
 * @param engin   l'engin qui a explosé
 * @param zone    les cases soufflées (la case seule pour une mine, plus les 8 voisines pour une bombe)
 * @param touches les combattants présents dans la zone
 */
public record Explosion(EtatEngin engin, Set<Position> zone, List<EtatCombattant> touches) implements Evenement {
}
