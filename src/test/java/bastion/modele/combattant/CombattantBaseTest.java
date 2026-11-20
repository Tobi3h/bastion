package bastion.modele.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires validant le comportement et les mutations de CombattantBase.
 */
class CombattantBaseTest {

    private final Position positionInitiale = new Position(1, 1);

    @Test
    void testMutationsEnergie() {
        Combattant combattant = new CombattantBase(1, "Test", positionInitiale, 100, 2, 2, 5);

        assertTrue(combattant.estVivant());
        combattant.retirerEnergie(30);
        assertEquals(70, combattant.energie());
        assertTrue(combattant.estVivant());

        combattant.soignerEnergie(15);
        assertEquals(85, combattant.energie());

        combattant.retirerEnergie(85);
        assertEquals(0, combattant.energie());
        assertFalse(combattant.estVivant());

        combattant.retirerEnergie(10);
        assertEquals(-10, combattant.energie());
        assertFalse(combattant.estVivant());

        assertThrows(IllegalArgumentException.class, () -> combattant.retirerEnergie(-5));
        assertThrows(IllegalArgumentException.class, () -> combattant.soignerEnergie(-5));
    }

    @Test
    void testDeplacement() {
        Combattant combattant = new CombattantBase(1, "Test", positionInitiale, 100, 2, 2, 5);
        Position nouvellePosition = new Position(1, 2);

        combattant.deplacerVers(nouvellePosition);
        assertEquals(nouvellePosition, combattant.position());

        assertThrows(NullPointerException.class, () -> combattant.deplacerVers(null));
    }

    @Test
    void testBouclier() {
        Combattant combattant = new CombattantBase(1, "Test", positionInitiale, 100, 2, 2, 5);

        assertFalse(combattant.aBouclier());
        combattant.activerBouclier();
        assertTrue(combattant.aBouclier());
        combattant.desactiverBouclier();
        assertFalse(combattant.aBouclier());
    }

    @Test
    void testConsommationMunitions() {
        Combattant combattant = new CombattantBase(1, "Test", positionInitiale, 100, 1, 1, 1);

        combattant.consommerTir();
        assertEquals(0, combattant.tirs());
        assertThrows(IllegalStateException.class, combattant::consommerTir);

        combattant.consommerMine();
        assertEquals(0, combattant.mines());
        assertThrows(IllegalStateException.class, combattant::consommerMine);

        combattant.consommerBombe();
        assertEquals(0, combattant.bombes());
        assertThrows(IllegalStateException.class, combattant::consommerBombe);
    }
}
