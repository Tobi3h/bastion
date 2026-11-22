package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la stratégie d'ordre aléatoire (US19, pattern Strategy).
 */
class OrdreAleatoireTest {

    private record CombattantTest(int identifiant, String nom) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public Position position() { return new Position(0, 0); }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 0; }
        @Override public int bombes() { return 0; }
        @Override public int tirs() { return 0; }
    }

    private final CombattantTest ada = new CombattantTest(1, "Ada");
    private final CombattantTest bob = new CombattantTest(2, "Bob");
    private final CombattantTest cyd = new CombattantTest(3, "Cyd");
    private final CombattantTest dan = new CombattantTest(4, "Dan");

    @Test
    void testConserveTousLesCombattantsSansPerteNiDoublon() {
        StrategieOrdre ordre = new OrdreAleatoire();
        List<CombattantTest> vivants = List.of(ada, bob, cyd, dan);

        List<CombattantTest> resultat = ordre.ordonner(vivants);

        assertEquals(4, resultat.size());
        assertEquals(Set.of(ada, bob, cyd, dan), new HashSet<>(resultat));
    }

    @Test
    void testReproductibiliteParGraine() {
        long graine = 12345L;
        StrategieOrdre ordreA = new OrdreAleatoire(graine);
        StrategieOrdre ordreB = new OrdreAleatoire(graine);
        List<CombattantTest> vivants = List.of(ada, bob, cyd, dan);

        List<CombattantTest> resultatA = ordreA.ordonner(vivants);
        List<CombattantTest> resultatB = ordreB.ordonner(vivants);

        assertEquals(resultatA, resultatB);
    }

    @Test
    void testVariabiliteDeLOrdreAuFilDesTours() {
        StrategieOrdre ordre = new OrdreAleatoire(new Random(999L));
        List<CombattantTest> vivants = List.of(ada, bob, cyd, dan);

        List<CombattantTest> tour1 = ordre.ordonner(vivants);
        List<CombattantTest> tour2 = ordre.ordonner(vivants);
        List<CombattantTest> tour3 = ordre.ordonner(vivants);

        // Sur 3 tours avec 4 combattants, l'ordre ne reste pas figé
        boolean ordreVarie = !tour1.equals(tour2) || !tour2.equals(tour3) || !tour1.equals(tour3);
        assertTrue(ordreVarie);
    }

    @Test
    void testListeRecueImmuableNestPasModifiee() {
        StrategieOrdre ordre = new OrdreAleatoire();
        List<CombattantTest> vivants = List.of(ada, bob, cyd);

        List<CombattantTest> resultat = ordre.ordonner(vivants);

        assertNotNull(resultat);
        assertEquals(List.of(ada, bob, cyd), vivants);
    }

    @Test
    void testCasLimitesVideEtUnique() {
        StrategieOrdre ordre = new OrdreAleatoire();

        assertTrue(ordre.ordonner(List.<CombattantTest>of()).isEmpty());

        List<CombattantTest> seul = List.of(ada);
        assertEquals(seul, ordre.ordonner(seul));
    }

    @Test
    void testValidationArguments() {
        assertThrows(NullPointerException.class, () -> new OrdreAleatoire((Random) null));

        StrategieOrdre ordre = new OrdreAleatoire();
        assertThrows(NullPointerException.class, () -> ordre.ordonner(null));
    }
}
