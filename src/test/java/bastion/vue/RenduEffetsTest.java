package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

import bastion.modele.grille.Position;
import bastion.vue.animation.Effet;
import bastion.vue.animation.MoteurAnimation.EnCours;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Le tir se dessine sur toute sa longueur, des deux côtés du tireur, comme dans les règles. */
class RenduEffetsTest {

    private static final int COTE = 40;
    private static final Repere REPERE = new Repere(0, 0, COTE);
    private static final int FOND = Color.BLACK.getRGB();

    private static BufferedImage dessiner(Effet effet, double progression) {
        BufferedImage image = new BufferedImage(7 * COTE, 3 * COTE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, image.getWidth(), image.getHeight());
        RenduEffets.dessiner(g2, REPERE, List.of(new EnCours(effet, progression)));
        g2.dispose();
        return image;
    }

    private static int centre(BufferedImage image, int colonne) {
        return image.getRGB(colonne * COTE + COTE / 2, COTE + COTE / 2);
    }

    @Test
    void unTirHorizontalEclaireLesDeuxCotesMemeSansCibleAGauche() {
        // tireur en colonne 3 ; le tir traverse les colonnes 1 à 5 ; seul celui de la colonne 5 est touché
        Effet.Tir tir = new Effet.Tir("Ada", new Position(1, 3),
                List.of(new Position(1, 2), new Position(1, 1), new Position(1, 4), new Position(1, 5)),
                List.of(new Position(1, 5)));

        BufferedImage image = dessiner(tir, 0.5);

        assertNotEquals(FOND, centre(image, 1), "le tir part aussi vers la gauche");
        assertNotEquals(FOND, centre(image, 5), "et atteint sa cible à droite");
    }

    @Test
    void unTirDansLeVideSeVoitQuandMeme() {
        Effet.Tir tir = new Effet.Tir("Ada", new Position(1, 3),
                List.of(new Position(1, 2), new Position(1, 4)), List.of());

        BufferedImage image = dessiner(tir, 0.5);

        assertNotEquals(FOND, centre(image, 2));
        assertNotEquals(FOND, centre(image, 4));
    }
}
