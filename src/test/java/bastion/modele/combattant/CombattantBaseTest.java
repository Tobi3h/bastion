package bastion.modele.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/** Tests du combattant de base : énergie, élimination et munitions. */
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
}