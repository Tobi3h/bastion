package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du dessin : on peint dans une image en mémoire (pas besoin d'écran). */
class PanneauPlateauTest {

    private static final int COTE = 50;
    /** Marge du panneau autour de la grille (voir PanneauPlateau). */
    private static final int MARGE = 14;

    private static BufferedImage peindre(Plateau plateau) {
        PanneauPlateau panneau = new PanneauPlateau(plateau);
        panneau.setSize(plateau.nombreColonnes() * COTE + 2 * MARGE, plateau.nombreLignes() * COTE + 2 * MARGE);
        BufferedImage image = new BufferedImage(panneau.getWidth(), panneau.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panneau.paint(g);
        g.dispose();
        return image;
    }

    private static int couleurAuCentre(BufferedImage image, int ligne, int colonne) {
        return image.getRGB(MARGE + colonne * COTE + COTE / 2, MARGE + ligne * COTE + COTE / 2);
    }

    @Test
    void lesMursSontDessinesEnSombre() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        BufferedImage image = peindre(partie);
        assertEquals(Theme.MUR.getRGB(), couleurAuCentre(image, 2, 2));
        assertFalse(Theme.MUR.getRGB() == couleurAuCentre(image, 1, 3));
    }

    @Test
    void lesMursOntDesCoinsArrondis() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        BufferedImage image = peindre(partie);
        int coinDuMur = image.getRGB(MARGE + 2 * COTE + 1, MARGE + 2 * COTE + 1);   // mur en (2, 2)

        assertNotEquals(Theme.MUR.getRGB(), coinDuMur, "le coin d'un mur est arrondi");
        assertNotEquals(Theme.MUR_CLAIR.getRGB(), coinDuMur, "le coin d'un mur est arrondi");
    }

    @Test
    void chaqueCombattantAUneBarreDeVieVerteSiEnFormeEtRougeSiBlesse() {
        Partie partie = new Partie(new Grille(5, 5), List.of(
                new CombattantBase(1, "Alice", new Position(1, 1), 20, 1, 1, 1),
                new CombattantBase(2, "Bob", new Position(3, 3), 4, 1, 1, 1)), new OrdreFixe(), 10);
        partie.demarrer();
        BufferedImage image = peindre(partie);
        int cx = MARGE + COTE + COTE / 2;
        int cy = MARGE + COTE + COTE / 2;
        int bx = MARGE + 3 * COTE + COTE / 2;
        int by = MARGE + 3 * COTE + COTE / 2;

        assertEquals(Theme.VERT.getRGB(), image.getRGB(cx + 15, cy + 19), "Alice, 20/20 : barre pleine et verte");
        assertEquals(Theme.DANGER.getRGB(), image.getRGB(bx - 18, by + 19), "Bob, 4/20 : barre courte et rouge");
    }

    @Test
    void uneMineApparaitSeulementPourSonProprietaire() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        Plateau avecMine = PartieDeTest.avecEngins(partie,
                List.of(new PartieDeTest.Mine(new bastion.modele.grille.Position(1, 3), 1)));
        int sansMine = couleurAuCentre(peindre(partie), 1, 3);

        int vuParAlice = couleurAuCentre(peindre(new ProxyPlateauJoueur(avecMine, 1)), 1, 3);
        int vuParBob = couleurAuCentre(peindre(new ProxyPlateauJoueur(avecMine, 2)), 1, 3);

        assertFalse(sansMine == vuParAlice);
        assertEquals(sansMine, vuParBob);
    }

    @Test
    void sAbonneUneSeuleFoisEtSeDesabonne() {
        Partie partie = PartieDeTest.creer(10);
        PanneauPlateau panneau = new PanneauPlateau(partie);
        panneau.connecter();
        panneau.connecter();
        panneau.deconnecter();
        panneau.deconnecter();
        partie.demarrer();
        assertTrue(partie.numeroTour() >= 1);
    }
}
