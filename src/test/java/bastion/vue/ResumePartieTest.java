package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Passer;
import bastion.modele.partie.Partie;
import org.junit.jupiter.api.Test;

/** Tests du texte de la barre d'état. */
class ResumePartieTest {

    @Test
    void indiqueLeTourEtLeJoueurCourant() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        String texte = ResumePartie.decrire(partie);
        assertTrue(texte.contains("Tour 1"));
        assertTrue(texte.contains("Alice"));
    }

    @Test
    void indiqueLaFinDeLaPartie() {
        Partie partie = PartieDeTest.creer(1);
        partie.demarrer();
        while (!partie.estTerminee()) {
            partie.jouer(new Passer());
        }
        assertTrue(ResumePartie.decrire(partie).startsWith("Partie terminée"));
    }
}
