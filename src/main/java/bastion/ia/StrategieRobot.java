package bastion.ia;

import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;
import java.util.Random;

/**
 * La façon de jouer d'un robot (pattern Strategy).
 *
 * <p>À chaque tour, le pilote du robot demande à sa stratégie quel coup jouer. Changer de
 * stratégie change le comportement du robot sans toucher au reste du jeu.
 *
 * <p>La stratégie ne reçoit que le plateau vu par son combattant (son proxy) : elle ne peut ni
 * voir les engins cachés des adversaires, ni modifier la partie.
 */
public interface StrategieRobot {

    /**
     * Choisit le coup à jouer.
     *
     * <p>Si la stratégie a besoin de hasard, elle utilise uniquement {@code hasard} : avec la
     * même graine, elle doit faire les mêmes choix, ce qui rend une partie rejouable.
     *
     * @param plateau le plateau vu par le combattant (son proxy)
     * @param moi     le combattant que la stratégie fait jouer
     * @param hasard  le générateur aléatoire fourni par le pilote
     * @return un coup permis sur ce plateau pour ce combattant
     */
    Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard);
}
