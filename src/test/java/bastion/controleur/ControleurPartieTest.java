package bastion.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.partie.Partie;
import bastion.vue.PartieDeTest;
import org.junit.jupiter.api.Test;

/** Tests du contrôleur (US15). */
class ControleurPartieTest {

    @Test
    void suivantFaitJouerUnCoupEtPasseLaMain() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        ControleurPartie controleur = ControleurPartie.attendeSeulement(partie);

        assertEquals("Alice", partie.combattantCourant().orElseThrow().nom());
        assertTrue(controleur.suivant());
        assertEquals("Bob", partie.combattantCourant().orElseThrow().nom());
    }

    @Test
    void suivantNeFaitRienQuandLaPartieEstTerminee() {
        Partie partie = PartieDeTest.creer(1);
        partie.demarrer();
        ControleurPartie controleur = ControleurPartie.attendeSeulement(partie);
        while (controleur.suivant()) {
            // on joue jusqu'à la fin
        }
        assertTrue(controleur.estTerminee());
        assertFalse(controleur.suivant());
    }

    @Test
    void lesArgumentsNulsSontRefuses() {
        Partie partie = PartieDeTest.creer(10);
        assertThrows(NullPointerException.class, () -> new ControleurPartie(null, () -> { }));
        assertThrows(NullPointerException.class, () -> new ControleurPartie(partie, null));
    }
}
