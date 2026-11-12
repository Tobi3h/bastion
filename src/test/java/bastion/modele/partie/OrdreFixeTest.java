package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link OrdreFixe}.
 */
class OrdreFixeTest {

    /** Faux combattant pour les tests */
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

    private final StrategieOrdre ordre = new OrdreFixe();

    @Test
    void lesCombattantsJouentParIdentifiantCroissant() {
        // Préparer : on les donne dans le désordre
        List<CombattantTest> vivants = List.of(cyd, ada, bob);

        // Agir
        List<CombattantTest> resultat = ordre.ordonner(vivants);

        // Vérifier
        assertEquals(List.of(ada, bob, cyd), resultat);
    }

    @Test
    void lOrdreEstLeMemeAChaqueTour() {
        List<CombattantTest> vivants = List.of(bob, cyd, ada);

        List<CombattantTest> tour1 = ordre.ordonner(vivants);
        List<CombattantTest> tour2 = ordre.ordonner(vivants);

        assertEquals(tour1, tour2);
    }

    @Test
    void unCombattantEliminePeutDisparaitreSansChangerLOrdreDesAutres() {
        // Bob a été éliminé : la partie ne donne plus que Ada et Cyd
        List<CombattantTest> resultat = ordre.ordonner(List.of(cyd, ada));

        assertEquals(List.of(ada, cyd), resultat);
    }

    @Test
    void laListeRecueNEstPasModifiee() {
        // List.of() est non modifiable : si ordonner essayait de la trier sur place, le test planterait
        List<CombattantTest> vivants = List.of(cyd, ada, bob);

        ordre.ordonner(vivants);

        assertEquals(List.of(cyd, ada, bob), vivants);
    }

    @Test
    void personneNeJoueSIlNeResteAucunCombattant() {
        assertTrue(ordre.ordonner(List.<CombattantTest>of()).isEmpty());
    }
}
