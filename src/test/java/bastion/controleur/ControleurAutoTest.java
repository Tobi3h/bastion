package bastion.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.partie.Partie;
import bastion.vue.PartieDeTest;
import org.junit.jupiter.api.Test;

/** Tests du mode automatique (US22), sans attendre le vrai minuteur : on appelle tic() à la main. */
class ControleurAutoTest {

    @Test
    void sArreteToutSeulALaFinDeLaPartie() {
        Partie partie = PartieDeTest.creer(2);
        partie.demarrer();
        ControleurAuto auto = new ControleurAuto(ControleurPartie.attendeSeulement(partie), 100);
        auto.demarrer();
        assertTrue(auto.estEnMarche());

        int garde = 0;
        while (auto.estEnMarche() && garde++ < 100) {
            auto.tic();
        }
        assertTrue(partie.estTerminee());
        assertFalse(auto.estEnMarche());
    }

    @Test
    void neDemarrePasSiLaPartieEstFinie() {
        Partie partie = PartieDeTest.creer(1);
        partie.demarrer();
        ControleurPartie controleur = ControleurPartie.attendeSeulement(partie);
        while (controleur.suivant()) {
            // fin de partie
        }
        ControleurAuto auto = new ControleurAuto(controleur, 100);
        auto.demarrer();
        assertFalse(auto.estEnMarche());
    }

    @Test
    void ledelaiResteDansLesBornes() {
        Partie partie = PartieDeTest.creer(5);
        ControleurAuto auto = new ControleurAuto(ControleurPartie.attendeSeulement(partie), 100);
        auto.fixerDelai(1);
        assertEquals(ControleurAuto.DELAI_MIN_MS, auto.delai());
        auto.fixerDelai(1_000_000);
        assertEquals(ControleurAuto.DELAI_MAX_MS, auto.delai());
    }

    @Test
    void previentCeluiQuiEcouteAuDemarrageEtALArret() {
        Partie partie = PartieDeTest.creer(5);
        partie.demarrer();
        ControleurAuto auto = new ControleurAuto(ControleurPartie.attendeSeulement(partie), 100);
        int[] compteur = {0};
        auto.surChangement(() -> compteur[0]++);
        auto.demarrer();
        auto.arreter();
        assertEquals(2, compteur[0]);
    }

    @Test
    void neNotifiePasDeuxFoisUnDemarrage() {
        Partie partie = PartieDeTest.creer(5);
        partie.demarrer();

        ControleurAuto auto = new ControleurAuto(
            ControleurPartie.attendeSeulement(partie), 100
        );

        int[] compteur = {0};
        auto.surChangement(() -> compteur[0]++);

        auto.demarrer();
        auto.demarrer();

        assertEquals(1, compteur[0]);
    }

    @Test
    void neNotifiePasDeuxFoisUnArret() {
        Partie partie = PartieDeTest.creer(5);
        partie.demarrer();

        ControleurAuto auto = new ControleurAuto(
            ControleurPartie.attendeSeulement(partie), 100
        );

        int[] compteur = {0};
        auto.surChangement(() -> compteur[0]++);

        auto.demarrer();
        auto.arreter();
        auto.arreter();

        assertEquals(2, compteur[0]);
    }
}
