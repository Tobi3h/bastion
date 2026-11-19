package bastion.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.ia.StrategieAleatoire;
import bastion.modele.action.Action;
import bastion.modele.action.Passer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link Match} : la boucle qui fait jouer chaque combattant par son pilote.
 */
class MatchTest {

    private static final int TOURS_MAX = 20;
    private static final int ENERGIE_DEPART = 10;

    /** Faux pilote qui répond ce qu'on lui dit et note ce qu'il a reçu. */
    private static final class PiloteEspion implements Pilote {
        private final Optional<Action> reponse;
        private int appels;
        private Plateau vueRecue;

        PiloteEspion(Optional<Action> reponse) {
            this.reponse = reponse;
        }

        @Override
        public Optional<Action> decider(Plateau vue, EtatCombattant moi) {
            appels++;
            vueRecue = vue;
            return reponse;
        }
    }

    private CombattantBase ada;
    private CombattantBase bob;
    private Partie partie;

    @BeforeEach
    void preparer() {
        ada = new CombattantBase(1, "Ada", new Position(0, 0), ENERGIE_DEPART, 2, 2, 5);
        bob = new CombattantBase(2, "Bob", new Position(4, 4), ENERGIE_DEPART, 2, 2, 5);
        partie = new Partie(new Grille(5, 5), List.of(ada, bob), new OrdreFixe(), TOURS_MAX);
        partie.demarrer();
    }

    // ----- un coup -----

    @Test
    void uneEtapeFaitJouerLeCombattantCourant() {
        Match match = new Match(partie, Map.of(1, new PiloteEspion(Optional.of(new Passer())),
                2, new PiloteEspion(Optional.of(new Passer()))));

        assertTrue(match.etape());

        assertEquals(Optional.of(bob), partie.combattantCourant());
    }

    @Test
    void seulLePiloteDuCombattantCourantEstInterroge() {
        PiloteEspion piloteAda = new PiloteEspion(Optional.of(new Passer()));
        PiloteEspion piloteBob = new PiloteEspion(Optional.of(new Passer()));
        Match match = new Match(partie, Map.of(1, piloteAda, 2, piloteBob));

        match.etape();

        assertEquals(1, piloteAda.appels);
        assertEquals(0, piloteBob.appels);
    }

    @Test
    void lePiloteNeVoitQueLePlateauDeSonCombattant() {
        PiloteEspion piloteAda = new PiloteEspion(Optional.of(new Passer()));
        Match match = new Match(partie, Map.of(1, piloteAda, 2, new PiloteEspion(Optional.of(new Passer()))));

        match.etape();

        ProxyPlateauJoueur vue = assertInstanceOf(ProxyPlateauJoueur.class, piloteAda.vueRecue);
        assertEquals(ada.identifiant(), vue.identifiantJoueur());
        assertSame(match.vueDe(ada.identifiant()), vue);
    }

    @Test
    void unPiloteQuiNAPasEncoreDecideBloqueLaPartie() {
        Match match = new Match(partie, Map.of(1, new PiloteEspion(Optional.empty()),
                2, new PiloteEspion(Optional.of(new Passer()))));

        assertFalse(match.etape());

        assertEquals(Optional.of(ada), partie.combattantCourant());
    }

    // ----- fin de partie -----

    @Test
    void plusRienNeSeJoueUneFoisLaPartieTerminee() {
        PiloteEspion piloteAda = new PiloteEspion(Optional.of(new Passer()));
        Match match = new Match(partie, Map.of(1, piloteAda, 2, new PiloteEspion(Optional.of(new Passer()))));
        match.jouerJusquALaFin();
        int appelsAvant = piloteAda.appels;

        assertFalse(match.etape());

        assertEquals(appelsAvant, piloteAda.appels);
    }

    @Test
    void unePartieEntreRobotsAleatoiresVaJusquALaFin() {
        CombattantBase cyd = new CombattantBase(3, "Cyd", new Position(0, 4), ENERGIE_DEPART, 2, 2, 5);
        CombattantBase dan = new CombattantBase(4, "Dan", new Position(4, 0), ENERGIE_DEPART, 2, 2, 5);
        Partie partieDeRobots = new Partie(new Grille(5, 5), List.of(ada, bob, cyd, dan), new OrdreFixe(),
                TOURS_MAX);
        partieDeRobots.demarrer();
        Map<Integer, Pilote> robots = new HashMap<>();
        for (EtatCombattant combattant : partieDeRobots.combattants()) {
            robots.put(combattant.identifiant(),
                    new PiloteRobot(new StrategieAleatoire(), new Random(combattant.identifiant())));
        }
        Match match = new Match(partieDeRobots, robots);

        match.jouerJusquALaFin();

        assertTrue(match.estTerminee());
        assertTrue(partieDeRobots.numeroTour() <= TOURS_MAX);
        // les robots ne se contentent pas de passer : quelqu'un a pris des dégâts
        assertTrue(partieDeRobots.combattants().stream().anyMatch(c -> c.energie() < ENERGIE_DEPART));
    }

    @Test
    void cinquantePartiesEntreRobotsAleatoiresVontJusquALaFinSansErreur() {
        for (int graine = 0; graine < 50; graine++) {
            List<CombattantBase> combattants = List.of(
                    new CombattantBase(1, "Ada", new Position(0, 0), ENERGIE_DEPART, 2, 2, 5),
                    new CombattantBase(2, "Bob", new Position(4, 4), ENERGIE_DEPART, 2, 2, 5),
                    new CombattantBase(3, "Cyd", new Position(0, 4), ENERGIE_DEPART, 2, 2, 5),
                    new CombattantBase(4, "Dan", new Position(4, 0), ENERGIE_DEPART, 2, 2, 5));
            Partie partieDeRobots = new Partie(new Grille(5, 5), combattants, new OrdreFixe(), TOURS_MAX);
            partieDeRobots.demarrer();
            Map<Integer, Pilote> robots = new HashMap<>();
            for (CombattantBase combattant : combattants) {
                robots.put(combattant.identifiant(),
                        new PiloteRobot(new StrategieAleatoire(), new Random(graine * 10L + combattant.identifiant())));
            }

            new Match(partieDeRobots, robots).jouerJusquALaFin();

            assertTrue(partieDeRobots.estTerminee(), "graine " + graine);
        }
    }

    @Test
    void jouerJusquALaFinDonneLeVainqueur() {
        Match match = new Match(partie, Map.of(1, new PiloteEspion(Optional.of(new Passer())),
                2, new PiloteEspion(Optional.of(new Passer()))));

        Optional<EtatCombattant> vainqueur = match.jouerJusquALaFin();

        assertEquals(partie.vainqueur(), vainqueur);
    }

    // ----- construction -----

    @Test
    void chaqueCombattantDoitAvoirUnPilote() {
        Map<Integer, Pilote> unSeulPilote = Map.of(1, new PiloteEspion(Optional.of(new Passer())));

        assertThrows(IllegalArgumentException.class, () -> new Match(partie, unSeulPilote));
    }

    @Test
    void lePlateauDuMatchEstLaPartieComplete() {
        Match match = new Match(partie, Map.of(1, new PiloteEspion(Optional.of(new Passer())),
                2, new PiloteEspion(Optional.of(new Passer()))));

        assertSame(partie, match.plateau());
        assertNull(match.vueDe(99));
    }
}
