package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

/** Les deux styles de bouton, repris de la référence : un bouton principal bleu, les autres sombres. */
class BoutonBastionTest {

    private static int couleurDuFond(BoutonBastion bouton) {
        bouton.setSize(160, 40);
        BufferedImage image = new BufferedImage(160, 40, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        bouton.paint(g);
        g.dispose();
        return image.getRGB(150, 20);          // à droite du texte, loin des bords arrondis
    }

    @Test
    void leBoutonPrincipalEstBleu() {
        assertEquals(Theme.PRINCIPAL.getRGB(), couleurDuFond(BoutonBastion.principal("Suivant")));
    }

    @Test
    void lesAutresBoutonsSontSombres() {
        assertEquals(Theme.BOUTON.getRGB(), couleurDuFond(new BoutonBastion("Mine (M)", Theme.MINE)));
    }
}
