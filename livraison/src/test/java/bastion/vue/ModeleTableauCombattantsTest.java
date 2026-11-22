package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Deplacer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JScrollPane;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires validant l'adaptateur TableModel pour JTable (US16).
 */
class ModeleTableauCombattantsTest {

    private Grille grille;
    private CombattantBase atlas;
    private CombattantBase nova;
    private Partie partie;
    private ModeleTableauCombattants adaptateur;

    @BeforeEach
    void preparer() {
        grille = new Grille(6, 6);
        atlas = new CombattantBase(1, "Atlas", new Position(1, 1), 20, 2, 2, 5);
        nova = new CombattantBase(2, "Nova", new Position(4, 4), 15, 1, 3, 8);
        partie = new Partie(grille, List.of(atlas, nova), new OrdreFixe(), 100);
        adaptateur = new ModeleTableauCombattants(partie);
    }

    @Test
    void testDimensionsEtEntetes() {
        assertEquals(2, adaptateur.getRowCount());
        assertEquals(7, adaptateur.getColumnCount());

        assertEquals("Combattant", adaptateur.getColumnName(0));
        assertEquals("Énergie", adaptateur.getColumnName(1));
        assertEquals("Mines", adaptateur.getColumnName(2));
        assertEquals("Bombes", adaptateur.getColumnName(3));
        assertEquals("Tirs", adaptateur.getColumnName(4));
        assertEquals("État", adaptateur.getColumnName(5));
        assertEquals("Type", adaptateur.getColumnName(6));

        assertEquals(String.class, adaptateur.getColumnClass(0));
        assertEquals(Integer.class, adaptateur.getColumnClass(1));
        assertFalse(adaptateur.isCellEditable(0, 0));
    }

    @Test
    void testLectureDirecteSansDuplication() {
        assertEquals("Atlas", adaptateur.getValueAt(0, 0));
        assertEquals(20, adaptateur.getValueAt(0, 1));
        assertEquals(2, adaptateur.getValueAt(0, 2));
        assertEquals(2, adaptateur.getValueAt(0, 3));
        assertEquals(5, adaptateur.getValueAt(0, 4));

        assertEquals("Nova", adaptateur.getValueAt(1, 0));
        assertEquals(15, adaptateur.getValueAt(1, 1));
        assertEquals(1, adaptateur.getValueAt(1, 2));
        assertEquals(3, adaptateur.getValueAt(1, 3));
        assertEquals(8, adaptateur.getValueAt(1, 4));
    }

    @Test
    void testMiseAJourAutomatiqueSurChangementDePartie() {
        AtomicBoolean notificationRecue = new AtomicBoolean(false);
        adaptateur.addTableModelListener(e -> notificationRecue.set(true));

        partie.demarrer();
        assertTrue(notificationRecue.get());

        notificationRecue.set(false);
        // Déplacement d'Atlas (coûte 1 énergie)
        partie.jouer(new Deplacer(Direction.BAS));

        assertTrue(notificationRecue.get());
        assertEquals(19, adaptateur.getValueAt(0, 1)); // Énergie mise à jour en direct
    }

    @Test
    void testEtatsCombattants() {
        partie.demarrer();

        // Atlas a la main au tour 1
        assertEquals("En train de jouer", adaptateur.getValueAt(0, 5));
        assertEquals("Prêt", adaptateur.getValueAt(1, 5));

        atlas.activerBouclier();
        assertEquals("En jeu (Bouclier)", adaptateur.getValueAt(0, 5));

        atlas.retirerEnergie(100); // Atlas est éliminé
        assertEquals("Éliminé", adaptateur.getValueAt(0, 5));
    }

    @Test
    void testComposantGraphiqueScrollPane() {
        JScrollPane vue = ModeleTableauCombattants.creerVueTable(partie);
        assertNotNull(vue);
        assertNotNull(vue.getViewport().getView());
    }

    @Test
    void testDetachementEcouteur() {
        adaptateur.detacher();
        AtomicBoolean notificationRecue = new AtomicBoolean(false);
        adaptateur.addTableModelListener(e -> notificationRecue.set(true));

        partie.demarrer();
        assertFalse(notificationRecue.get());
    }
}
