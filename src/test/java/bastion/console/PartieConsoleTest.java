package bastion.console;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.Main;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires validant le mode console et son affichage textuel (US23).
 */
class PartieConsoleTest {

    private Grille grille;
    private CombattantBase atlas;
    private CombattantBase lyra;
    private Partie partie;

    @BeforeEach
    void preparer() {
        grille = new Grille(5, 5);
        grille.placerMur(new Position(1, 1));
        grille.ajouterPastille(new Position(2, 2), 10);

        atlas = new CombattantBase(1, "Atlas", new Position(0, 0), 20, 2, 2, 5);
        lyra = new CombattantBase(2, "Lyra", new Position(4, 4), 20, 2, 2, 5);
        partie = new Partie(grille, List.of(atlas, lyra), new OrdreFixe(), 20);
    }

    @Test
    void testRenduGrilleTexteContientElementsCles() {
        String rendu = RenduGrilleTexte.afficher(partie);

        assertNotNull(rendu);
        // Lettres des colonnes
        assertTrue(rendu.contains("A B C D E"));
        // Mur (#) et pastille (+)
        assertTrue(rendu.contains("#"));
        assertTrue(rendu.contains("+"));
        // Identifiants des combattants
        assertTrue(rendu.contains("1"));
        assertTrue(rendu.contains("2"));
        // Liste des combattants
        assertTrue(rendu.contains("Atlas"));
        assertTrue(rendu.contains("Lyra"));
        assertTrue(rendu.contains("20 PE"));
    }

    @Test
    void testCommandesConsoleSuivanteTourEtFin() {
        // Enchaîne : s (action), t (tour), puis f (jusqu'à la fin)
        String scriptEntree = "s\nt\nf\n";
        ByteArrayInputStream entree = new ByteArrayInputStream(scriptEntree.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream sortieBytes = new ByteArrayOutputStream();
        PrintStream sortie = new PrintStream(sortieBytes, true, StandardCharsets.UTF_8);

        PartieConsole console = new PartieConsole(partie, entree, sortie);
        console.lancer();

        assertTrue(partie.estTerminee());
        String journal = sortieBytes.toString(StandardCharsets.UTF_8);
        assertTrue(journal.contains("La bataille commence !"));
        assertTrue(journal.contains("se déplace"));
        assertTrue(journal.contains("Fin de partie"));
    }

    @Test
    void testCommandeQuitter() {
        String scriptEntree = "q\n";
        ByteArrayInputStream entree = new ByteArrayInputStream(scriptEntree.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream sortieBytes = new ByteArrayOutputStream();
        PrintStream sortie = new PrintStream(sortieBytes, true, StandardCharsets.UTF_8);

        PartieConsole console = new PartieConsole(partie, entree, sortie);
        console.lancer();

        assertFalse(partie.estTerminee());
        String journal = sortieBytes.toString(StandardCharsets.UTF_8);
        assertTrue(journal.contains("Partie interrompue par l'utilisateur."));
    }

    @Test
    void testLancementMainOptionConsole() {
        // Teste l'argument --console de Main.java en simulant une entrée immédiate "q"
        System.setIn(new ByteArrayInputStream("q\n".getBytes(StandardCharsets.UTF_8)));
        Main.main(new String[]{"--console"});
    }
}
