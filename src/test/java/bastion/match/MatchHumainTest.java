package bastion.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.ia.StrategieAleatoire;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests des coups humains et du tour complet joués par le {@link Match}. */
class MatchHumainTest {

    private static Match match(Pilote premier, Pilote second) {
        Partie partie = new Partie(new Grille(6, 6), List.of(
                new CombattantBase(1, "Ada", new Position(0, 0), 50, 1, 1, 1),
                new CombattantBase(2, "Linus", new Position(5, 5), 50, 1, 1, 1)), new OrdreFixe(), 20);
        partie.demarrer();
        return new Match(partie, Map.of(1, premier, 2, second));
    }

    private static Pilote robot() {
        return new PiloteRobot((plateau, moi, hasard) -> new Passer(), new Random(1));
    }

    @Test
    void laPartieAttendLHumainQuiDoitJouer() {
        Match match = match(new HumanPilot(), robot());

        assertTrue(match.attendUnHumain());
        assertFalse(match.etape(), "sans décision, l'humain ne joue pas");
        assertTrue(match.jouerHumain(new Deplacer(Direction.BAS)));

        assertEquals(new Position(1, 0), match.plateau().combattants().get(0).position());
        assertFalse(match.attendUnHumain());
    }

    @Test
    void unCoupHumainEstRefuseQuandUnRobotALaMain() {
        Match match = match(robot(), new HumanPilot());

        assertFalse(match.attendUnHumain());
        assertFalse(match.jouerHumain(new Passer()));
    }

    @Test
    void leTourCompletSArreteAuTourSuivantOuChezUnHumain() {
        Match robots = match(robot(), new PiloteRobot(new StrategieAleatoire(), new Random(2)));
        assertEquals(2, robots.jouerLeTour());
        assertEquals(2, robots.plateau().numeroTour());

        Match avecHumain = match(robot(), new HumanPilot());
        assertEquals(1, avecHumain.jouerLeTour());
        assertTrue(avecHumain.attendUnHumain());
    }
}
