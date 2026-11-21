package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.Main;
import bastion.config.ConfigurationJeu;
import bastion.controleur.ControleurPartie;
import bastion.modele.plateau.Plateau;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import org.junit.jupiter.api.Test;

/** La fenêtre de l'arbitre affiche le tableau Swing branché sur le modèle par l'Adapter (US16). */
class FenetrePrincipaleTest {

    private static void chercherTables(Component c, List<JTable> trouvees) {
        if (c instanceof JTable table) {
            trouvees.add(table);
        }
        if (c instanceof Container conteneur) {
            for (Component enfant : conteneur.getComponents()) {
                chercherTables(enfant, trouvees);
            }
        }
    }

    @Test
    void laFenetreDeLArbitreAfficheLeTableauDeLAdapter() {
        Plateau plateau = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 3).plateau();
        FenetrePrincipale fenetre = new FenetrePrincipale(plateau, new ControleurPartie(plateau, () -> { }));
        try {
            List<JTable> tables = new ArrayList<>();
            chercherTables(fenetre.getContentPane(), tables);

            assertEquals(1, tables.size());
            assertTrue(tables.get(0).getModel() instanceof ModeleTableauCombattants);
            assertEquals(plateau.combattants().size(), tables.get(0).getRowCount());
        } finally {
            fenetre.dispose();
        }
    }

    @Test
    void avecDouzeJoueursLaFenetreTientDansUnEcran() {
        Plateau plateau = Main.creerMatch(ConfigurationJeu.creerParDefaut().avecNombreJoueurs(12), 3).plateau();
        FenetrePrincipale fenetre = new FenetrePrincipale(plateau, new ControleurPartie(plateau, () -> { }));
        try {
            assertTrue(fenetre.getHeight() <= 1000, "hauteur : " + fenetre.getHeight());
        } finally {
            fenetre.dispose();
        }
    }
}
