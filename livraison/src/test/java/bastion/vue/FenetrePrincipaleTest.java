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
            // on mesure le contenu, pas le cadre : la barre de titre du système varie d'un écran à l'autre
            int hauteur = fenetre.getContentPane().getPreferredSize().height;
            assertTrue(hauteur <= 1000, "hauteur du contenu : " + hauteur);   // écran 1080 px moins barres système
        } finally {
            fenetre.dispose();
        }
    }

    @Test
    void leBoutonOuvrePuisFermeLesVuesDesJoueurs() {
        Plateau plateau = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 3).plateau();
        FenetrePrincipale fenetre = new FenetrePrincipale(plateau, new ControleurPartie(plateau, () -> { }));
        javax.swing.JFrame alpha = new javax.swing.JFrame("Alpha");
        javax.swing.JFrame bravo = new javax.swing.JFrame("Bravo");
        try {
            javax.swing.AbstractButton bouton = fenetre.proposerVuesJoueurs(List.of(alpha, bravo));

            bouton.doClick(0);
            assertTrue(alpha.isVisible() && bravo.isVisible(), "un clic ouvre les vues");
            bouton.doClick(0);
            assertTrue(!alpha.isVisible() && !bravo.isVisible(), "un second clic les referme");
            assertEquals(javax.swing.WindowConstants.HIDE_ON_CLOSE, alpha.getDefaultCloseOperation(),
                    "la croix cache la vue au lieu de la détruire : le bouton peut la rouvrir");
        } finally {
            alpha.dispose();
            bravo.dispose();
            fenetre.dispose();
        }
    }

    @Test
    void unBoutonDeCommandeAjouteEstAffiche() {
        Plateau plateau = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 3).plateau();
        FenetrePrincipale fenetre = new FenetrePrincipale(plateau, new ControleurPartie(plateau, () -> { }));
        try {
            int[] clics = {0};
            BoutonBastion nouvelle = new BoutonBastion("Nouvelle partie", Theme.VERT);
            nouvelle.addActionListener(e -> clics[0]++);
            fenetre.ajouterCommande(nouvelle);

            assertTrue(nouvelle.isDisplayable(), "le bouton est dans la fenêtre");
            nouvelle.doClick(0);
            assertEquals(1, clics[0]);
        } finally {
            fenetre.dispose();
        }
    }
}
