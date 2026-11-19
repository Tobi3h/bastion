package bastion.match;

import bastion.ia.StrategieRobot;
import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;
import java.util.Optional;
import java.util.Random;

/**
 * Un pilote automatique : il demande son coup à sa stratégie.
 *
 * <p>La stratégie et le générateur aléatoire sont fixés à la création et ne changent plus
 * jusqu'à la fin de la partie.
 */
public final class PiloteRobot implements Pilote {

    private final StrategieRobot strategie;
    private final Random hasard;

    /**
     * Crée un pilote automatique.
     *
     * @param strategie la façon de jouer du robot
     * @param hasard    le générateur aléatoire donné à la stratégie (une graine fixe rend la
     *                  partie rejouable)
     */
    public PiloteRobot(StrategieRobot strategie, Random hasard) {
        this.strategie = strategie;
        this.hasard = hasard;
    }

    @Override
    public Optional<Action> decider(Plateau vue, EtatCombattant moi) {
        return Optional.of(strategie.choisirAction(vue, moi, hasard));
    }
}
