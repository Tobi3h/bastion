package bastion.ia;

import bastion.modele.action.Action;
import bastion.modele.action.CatalogueActions;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.Random;

/**
 * Le robot le plus simple : il tire au hasard un coup parmi les coups permis.
 *
 * <p>Il fait vivre une partie sans joueur humain et, parce qu'il essaie un peu tous les coups,
 * il aide à trouver les bugs des règles.
 */
public final class StrategieAleatoire implements StrategieRobot {

    @Override
    public Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard) {
        List<Action> coups = CatalogueActions.actionsPermises(plateau, moi);
        return coups.get(hasard.nextInt(coups.size()));
    }
}
