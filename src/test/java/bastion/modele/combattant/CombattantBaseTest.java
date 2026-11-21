package bastion.modele.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/** Tests du combattant de base : énergie, élimination, munitions, déplacement et bouclier. */
class CombattantBaseTest {

    private static CombattantBase combattant(int energie, int tirs) {
        return new CombattantBase(1, "test", new Position(0, 0), energie, 0, 0, tirs);
    }

    @Test
    void retirerEnergieDiminueLEnergie() {
        CombattantBase c = combattant(20, 0);
        c.retirerEnergie(3);
        assertEquals(17, c.energie());
        assertTrue(c.estVivant());
    }

    @Test
    void aZeroEnergieLeCombattantEstElimine() {
        CombattantBase c = combattant(3, 0);
        c.retirerEnergie(3);
        assertFalse(c.estVivant());
    }

    @Test
    void consommerTirRetireUneMunition() {
        CombattantBase c = combattant(20, 2);
        c.consommerTir();
        assertEquals(1, c.tirs());
    }

    @Test
    void consommerTirSansMunitionEstInterdit() {
        assertThrows(IllegalStateException.class, () -> combattant(20, 0).consommerTir());
    }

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

    @Test
    void lEnergieInitialeNeChangePasQuandLeCombattantEstTouche() {
        CombattantBase soldat = new CombattantBase(1, "Soldat", new Position(0, 0), 22, 1, 1, 1);

        soldat.retirerEnergie(10);

        assertEquals(22, soldat.energieInitiale());
        assertEquals(12, soldat.energie());
    }
}
