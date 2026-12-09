package bastion.vue.panneaux;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Action;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.PartieDeTest;
import bastion.vue.plateau.PanneauPlateau;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests des panneaux : table des combattants (Adapter), journal, en-tête et commandes d'un humain. */
class PanneauxTest {

    private static Partie partieDemarree() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        return partie;
    }

    @Test
    void leModeleDeTablePresenteChaqueCombattantEtSonPilote() {
        Partie partie = partieDemarree();
        ModeleTableauCombattants modele = new ModeleTableauCombattants();
        modele.observer(partie, id -> id == 1 ? "Humain" : "Chasseur");

        assertEquals(2, modele.getRowCount());
        assertEquals(4, modele.getColumnCount());
        assertEquals("Énergie", modele.getColumnName(1));
        assertEquals("Alice", ((EtatCombattant) modele.getValueAt(0, 0)).nom());
        assertEquals(EtatCombattant.class, modele.getColumnClass(3));
        assertFalse(modele.isCellEditable(0, 0));
        assertEquals("Humain", modele.pilote(1));
        assertSame(partie, modele.plateau());
    }

    @Test
    void laTablePrevientSesVuesAChaqueCoup() {
        Partie partie = partieDemarree();
        ModeleTableauCombattants modele = new ModeleTableauCombattants();
        modele.observer(partie, id -> "");
        List<Integer> notifications = new ArrayList<>();
        modele.addTableModelListener(e -> notifications.add(e.getType()));

        partie.jouer(new Passer());

        assertFalse(notifications.isEmpty());
        modele.detacher();
    }

    @Test
    void laTableSeDessineAvecSesCellulesSurMesure() {
        ModeleTableauCombattants modele = new ModeleTableauCombattants();
        modele.observer(partieDemarree(), id -> "Robot");
        TableCombattants table = new TableCombattants(modele);
        table.setSize(440, 200);
        BufferedImage image = new BufferedImage(440, 200, BufferedImage.TYPE_INT_ARGB);
        table.paint(image.createGraphics());
        assertEquals(48, table.getRowHeight());
    }

    @Test
    void leJournalRaconteLaPartie() {
        Partie partie = PartieDeTest.creer(10);
        JournalCombat journal = new JournalCombat();
        journal.observer(partie);

        partie.demarrer();
        partie.jouer(new Deplacer(Direction.BAS));

        assertEquals("Que le combat commence !", journal.ligne(0));
        assertTrue(journal.nombreLignes() >= 3);
        assertTrue(journal.ligne(journal.nombreLignes() - 1).contains("Alice se déplace en A2"));
    }

    @Test
    void lHumainNePeutJouerQueSonTourEtVoitSesCibles() {
        Partie partie = partieDemarree();
        ProxyPlateauJoueur vue = new ProxyPlateauJoueur(partie, 1);
        PanneauPlateau panneau = new PanneauPlateau(vue);
        List<Action> joues = new ArrayList<>();
        new PaveActions(vue, 1, panneau, joues::add);

        assertEquals(Set.of(new Position(1, 0), new Position(0, 1)), panneau.surbrillance());
        assertTrue(panneau.consigne().startsWith("À vous"));

        new PaveActions(new ProxyPlateauJoueur(partie, 2), 2, new PanneauPlateau(partie), joues::add);
        assertTrue(joues.isEmpty());
    }

    @Test
    void unClicSurUneCaseVoisineDeplaceLeCombattant() {
        Partie partie = partieDemarree();
        ProxyPlateauJoueur vue = new ProxyPlateauJoueur(partie, 1);
        List<Action> joues = new ArrayList<>();
        PanneauPlateau panneau = new PanneauPlateau(vue);
        new PaveActions(vue, 1, panneau, joues::add);

        panneau.cliquerSur(new Position(3, 3));
        assertTrue(joues.isEmpty(), "une case éloignée ne fait rien");
        panneau.cliquerSur(new Position(0, 1));

        assertEquals(1, joues.size());
        assertTrue(joues.get(0) instanceof Deplacer d && d.direction() == Direction.DROITE);
    }

    @Test
    void lEnTeteDuJoueurSeDessine() {
        EnTeteJoueur entete = new EnTeteJoueur(partieDemarree(), 1, "Humain");
        entete.setSize(380, 96);
        entete.paint(new BufferedImage(380, 96, BufferedImage.TYPE_INT_ARGB).createGraphics());
        entete.detacher();
        assertEquals(96, entete.getPreferredSize().height);
    }
}
