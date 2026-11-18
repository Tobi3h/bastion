package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.controleur.ControleurAuto;
import org.junit.jupiter.api.Test;

/** Tests de la conversion vitesse → délai. */
class BarreAutomatiqueTest {

    @Test
    void laVitesseMaximaleDonneLeDelaiLePlusCourt() {
        assertEquals(ControleurAuto.DELAI_MIN_MS, BarreAutomatique.delaiPourVitesse(BarreAutomatique.VITESSE_MAX));
        assertEquals(ControleurAuto.DELAI_MAX_MS, BarreAutomatique.delaiPourVitesse(BarreAutomatique.VITESSE_MIN));
    }

    @Test
    void plusOnVaVitePlusLeDelaiEstCourt() {
        for (int v = 1; v < 10; v++) {
            assertTrue(BarreAutomatique.delaiPourVitesse(v) > BarreAutomatique.delaiPourVitesse(v + 1));
        }
    }

    @Test
    void lesVitessesHorsBornesSontRamenees() {
        assertEquals(BarreAutomatique.delaiPourVitesse(1), BarreAutomatique.delaiPourVitesse(-5));
        assertEquals(BarreAutomatique.delaiPourVitesse(10), BarreAutomatique.delaiPourVitesse(99));
    }
}
