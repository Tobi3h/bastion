package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/** Tests de l'action Tirer : permise seulement avec des munitions, et vivant. */
class TirerTest {

    private record CombattantTest(int identifiant, String nom, int energie, Position position,
                                  boolean estVivant, boolean aBouclier, int mines, int bombes, int tirs)
            implements EtatCombattant {
    }

    private static CombattantTest avecTirs(int tirs, boolean vivant) {
        return new CombattantTest(1, "tireur", 20, new Position(0, 0), vivant, false, 0, 0, tirs);
    }

    @Test
    void permiseAvecAuMoinsUnTir() {
        assertTrue(new Tirer(true).estPermise(null, avecTirs(1, true)));
    }

    @Test
    void interditeSansMunition() {
        assertFalse(new Tirer(true).estPermise(null, avecTirs(0, true)));
        assertFalse(new Tirer(false).estPermise(null, avecTirs(0, true)));
    }

    @Test
    void interditePourUnCombattantElimine() {
        assertFalse(new Tirer(true).estPermise(null, avecTirs(3, false)));
    }

    @Test
    void decritLeSensDuTir() {
        assertEquals("tire horizontalement", new Tirer(true).decrire());
        assertEquals("tire verticalement", new Tirer(false).decrire());
    }
}