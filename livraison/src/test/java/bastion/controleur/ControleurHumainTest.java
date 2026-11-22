package bastion.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests du contrôleur humain (US24), sans attendre le minuteur des robots. */
class ControleurHumainTest {

    private Partie partie;
    private ControleurHumain humain;

    @BeforeEach
    void preparer() {
        partie = new Partie(new Grille(5, 5), List.of(
                new CombattantBase(1, "Alice", new Position(0, 0), 10, 1, 1, 0),
                new CombattantBase(2, "Bob", new Position(4, 4), 10, 1, 1, 1)), new OrdreFixe(), 10);
        HumanPilot pilote = new HumanPilot();
        Match match = new Match(partie, Map.of(1, pilote, 2, (vue, moi) -> Optional.of(new Passer())));
        partie.demarrer();
        humain = new ControleurHumain(partie, match.vueDe(1), ControleurPartie.pour(match), pilote, 1, 1000);
    }

    @Test
    void lHumainALaMainAuDebut() {
        assertTrue(humain.estMonTour());
    }

    @Test
    void unCoupInterditEstRefuse() {
        assertFalse(humain.peutJouer(new Tirer(true)), "plus de tirs");
        assertFalse(humain.peutJouer(new PoserEngin(new Position(3, 3), false, true)), "case trop loin");
        assertFalse(humain.jouer(new Tirer(true)));
        assertTrue(humain.estMonTour());
    }

    @Test
    void unCoupPermisPasseLaMainAuxRobotsPuisLaRend() {
        assertTrue(humain.peutJouer(new PoserEngin(new Position(1, 1), false, false)));
        assertTrue(humain.jouer(new PoserEngin(new Position(1, 1), false, false)));
        assertFalse(humain.estMonTour());
        assertEquals("Bob", partie.combattantCourant().orElseThrow().nom());
        assertFalse(humain.jouer(new Passer()), "ce n'est plus son tour");

        humain.pasDeRobot();

        assertTrue(humain.estMonTour());
        assertEquals(1, partie.engins().size());
        humain.arreter();
    }
}
