package bastion.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Passer;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests du pilote humain (US24) : la partie attend son choix. */
class HumanPilotTest {

    private static Partie partie(int tirsAlice) {
        return new Partie(new Grille(5, 5), List.of(
                new CombattantBase(1, "Alice", new Position(0, 0), 10, 1, 1, tirsAlice),
                new CombattantBase(2, "Bob", new Position(4, 4), 10, 1, 1, 1)), new OrdreFixe(), 10);
    }

    @Test
    void laPartieAttendLeChoixDeLHumain() {
        Partie partie = partie(1);
        HumanPilot humain = new HumanPilot();
        Match match = new Match(partie, Map.of(1, humain, 2, (vue, moi) -> Optional.of(new Passer())));
        partie.demarrer();

        assertFalse(match.etape());
        assertEquals("Alice", partie.combattantCourant().orElseThrow().nom());

        humain.proposer(new Passer());
        assertTrue(match.etape());
        assertEquals("Bob", partie.combattantCourant().orElseThrow().nom());
    }

    @Test
    void unChoixNeSertQuUneFois() {
        HumanPilot humain = new HumanPilot();
        Partie partie = partie(1);
        humain.proposer(new Passer());
        assertTrue(humain.aUnChoixEnAttente());
        assertTrue(humain.decider(partie, partie.combattants().get(0)).isPresent());
        assertFalse(humain.aUnChoixEnAttente());
        assertTrue(humain.decider(partie, partie.combattants().get(0)).isEmpty());
    }

    @Test
    void unCoupInterditEstRefuse() {
        Partie partie = partie(0);
        HumanPilot humain = new HumanPilot();
        humain.proposer(new Tirer(true));
        assertTrue(humain.decider(partie, partie.combattants().get(0)).isEmpty());
    }

    @Test
    void uneActionNulleEstRefusee() {
        assertThrows(NullPointerException.class, () -> new HumanPilot().proposer(null));
    }
}
