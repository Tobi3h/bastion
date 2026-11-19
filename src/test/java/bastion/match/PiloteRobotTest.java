package bastion.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import bastion.ia.StrategieRobot;
import bastion.modele.action.Action;
import bastion.modele.action.Passer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link PiloteRobot}.
 */
class PiloteRobotTest {

    /** Faux combattant : le vrai arrivera avec US04. */
    private record CombattantTest(int identifiant, String nom, Position position) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 0; }
        @Override public int bombes() { return 0; }
        @Override public int tirs() { return 0; }
    }

    /** Fausse stratégie qui joue toujours le même coup et note ce qu'on lui a donné. */
    private static final class StrategieEspion implements StrategieRobot {
        private final Action coup = new Passer();
        private Plateau plateauRecu;
        private EtatCombattant combattantRecu;
        private Random hasardRecu;

        @Override
        public Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard) {
            plateauRecu = plateau;
            combattantRecu = moi;
            hasardRecu = hasard;
            return coup;
        }
    }

    private Plateau vueDAda;
    private EtatCombattant ada;
    private StrategieEspion strategie;
    private Random hasard;
    private PiloteRobot pilote;

    @BeforeEach
    void preparer() {
        ada = new CombattantTest(1, "Ada", new Position(0, 0));
        EtatCombattant bob = new CombattantTest(2, "Bob", new Position(2, 2));
        Partie partie = new Partie(new Grille(3, 3), List.of(ada, bob), new OrdreFixe(), 10);
        vueDAda = new ProxyPlateauJoueur(partie, ada.identifiant());
        strategie = new StrategieEspion();
        hasard = new Random(7);
        pilote = new PiloteRobot(strategie, hasard);
    }

    @Test
    void leRobotJoueLeCoupChoisiParSaStrategie() {
        assertEquals(Optional.of(strategie.coup), pilote.decider(vueDAda, ada));
    }

    @Test
    void laStrategieRecoitLaVueEtLeCombattantDuRobot() {
        pilote.decider(vueDAda, ada);

        assertSame(vueDAda, strategie.plateauRecu);
        assertSame(ada, strategie.combattantRecu);
    }

    @Test
    void laStrategieUtiliseLeHasardDuPilote() {
        pilote.decider(vueDAda, ada);

        assertSame(hasard, strategie.hasardRecu);
    }
}
