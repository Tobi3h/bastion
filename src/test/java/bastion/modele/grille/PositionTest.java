package bastion.modele.grille;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests de {@link Position} : déplacement d'une case, voisines et notation « C7 ».
 */
class PositionTest {

    // ----- avancer -----

    @Test
    void avancerDansChaqueDirection() {
        Position depart = new Position(3, 5);

        assertEquals(new Position(2, 5), depart.avancer(Direction.HAUT));
        assertEquals(new Position(4, 5), depart.avancer(Direction.BAS));
        assertEquals(new Position(3, 4), depart.avancer(Direction.GAUCHE));
        assertEquals(new Position(3, 6), depart.avancer(Direction.DROITE));
    }

    @Test
    void avancerNeModifiePasLaPositionDeDepart() {
        Position depart = new Position(3, 5);

        depart.avancer(Direction.HAUT);

        // Position est un record immuable : elle n'a pas bougé
        assertEquals(new Position(3, 5), depart);
    }

    // ----- voisines4 -----

    @Test
    void voisines4DonneLesQuatreCasesOrthogonales() {
        Position centre = new Position(3, 5);

        List<Position> voisines = centre.voisines4();

        assertEquals(4, voisines.size());
        assertTrue(voisines.contains(new Position(2, 5)), "haut");
        assertTrue(voisines.contains(new Position(4, 5)), "bas");
        assertTrue(voisines.contains(new Position(3, 4)), "gauche");
        assertTrue(voisines.contains(new Position(3, 6)), "droite");
    }

    @Test
    void voisines4NeContientPasLesDiagonales() {
        List<Position> voisines = new Position(3, 5).voisines4();

        assertFalse(voisines.contains(new Position(2, 4)));
    }

    // ----- voisines8 -----

    @Test
    void voisines8DonneLesHuitCasesAutour() {
        Position centre = new Position(3, 5);

        List<Position> voisines = centre.voisines8();

        // 3 × 3 = 9 cases, moins la case du centre
        assertEquals(8, voisines.size());
        assertTrue(voisines.contains(new Position(2, 4)), "diagonale haut-gauche");
        assertTrue(voisines.contains(new Position(2, 6)), "diagonale haut-droite");
        assertTrue(voisines.contains(new Position(4, 4)), "diagonale bas-gauche");
        assertTrue(voisines.contains(new Position(4, 6)), "diagonale bas-droite");
    }

    @Test
    void voisines8NeContientPasLaCaseElleMeme() {
        Position centre = new Position(3, 5);

        assertFalse(centre.voisines8().contains(centre));
    }

    @Test
    void voisines8ContientToutesLesVoisines4() {
        Position centre = new Position(3, 5);

        assertTrue(centre.voisines8().containsAll(centre.voisines4()));
    }

    // ----- libellés -----

    @Test
    void libelleDeLaPremiereCaseEstA1() {
        // ligne 0 → « 1 » pour un humain, colonne 0 → « A »
        assertEquals("A1", new Position(0, 0).libelle());
    }

    @Test
    void libelleCombineLettreDeColonneEtNumeroDeLigne() {
        assertEquals("C7", new Position(6, 2).libelle());
    }

    @ParameterizedTest(name = "colonne {0} → {1}")
    @CsvSource({
        "0, A",     // première lettre
        "25, Z",    // dernière lettre de l'alphabet
        "26, AA",   // on recommence avec deux lettres, comme Excel
        "27, AB",
        "51, AZ",   // fin du 2e tour
        "52, BA",   // début du 3e tour
        "65, BN",
    })
    void libelleColonneSuitLaNumerotationExcel(int colonne, String attendu) {
        assertEquals(attendu, Position.libelleColonne(colonne));
    }
}
