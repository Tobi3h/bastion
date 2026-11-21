package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.controleur.ControleurHumain;
import bastion.controleur.ControleurPartie;
import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.modele.action.Passer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.animation.SuiviPartie;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests du pavé du joueur humain (US24) : les flèches déplacent le combattant (US06). */
class PanneauActionsTest {

    private CombattantBase alice;
    private PanneauActions pave;

    @BeforeEach
    void preparer() {
        alice = new CombattantBase(1, "Alice", new Position(2, 2), 10, 1, 1, 1);
        Partie partie = new Partie(new Grille(5, 5), List.of(alice,
                new CombattantBase(2, "Bob", new Position(4, 4), 10, 1, 1, 1)), new OrdreFixe(), 10);
        HumanPilot pilote = new HumanPilot();
        Match match = new Match(partie, Map.of(1, pilote, 2, (vue, moi) -> Optional.of(new Passer())));
        partie.demarrer();
        ProxyPlateauJoueur vue = match.vueDe(1);
        ControleurHumain humain = new ControleurHumain(partie, vue, ControleurPartie.pour(match), pilote, 1, 1000);
        SuiviPartie suivi = new SuiviPartie(vue);
        pave = new PanneauActions(humain, new PanneauPlateau(vue, suivi), suivi);
    }

    private void appuyer(String touche) {
        pave.getActionMap().get(touche).actionPerformed(null);
    }

    @Test
    void laFlecheDroiteDeplaceLeCombattantDUneCase() {
        appuyer("droite");

        assertEquals(new Position(2, 3), alice.position());
    }

    @Test
    void laFlecheHautDeplaceLeCombattantVersLeHaut() {
        appuyer("haut");

        assertEquals(new Position(1, 2), alice.position());
    }

    @Test
    void laToucheSActiveLeBouclier() {
        appuyer("bouclier");

        assertTrue(alice.aBouclier());
    }

    private java.util.List<String> textesDesBoutons() {
        java.util.List<String> textes = new java.util.ArrayList<>();
        for (java.awt.Component c : pave.getComponents()) {
            if (c instanceof javax.swing.AbstractButton b) {
                textes.add(b.getText());
            }
        }
        return textes;
    }

    @Test
    void lesBoutonsAffichentLesMunitionsRestantesPuisQuIlNyEnAPlus() {
        assertTrue(textesDesBoutons().contains("Tir horizontal (H) · 1"), textesDesBoutons().toString());

        appuyer("tirH");                         // Alice tire sa seule munition

        assertTrue(textesDesBoutons().contains("Plus de tirs"), textesDesBoutons().toString());
        assertTrue(textesDesBoutons().contains("Mine (M) · 1"));
    }
}
