package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Color;
import java.awt.Font;
import org.junit.jupiter.api.Test;

/** Tests de la charte graphique : polices embarquées, couleurs des joueurs et des jauges. */
class ThemeTest {

    @Test
    void lesPolicesEmbarqueesSontChargeesDepuisLeJar() {
        assertEquals("Inter", Theme.ui(13f).getFamily());
        assertEquals("Inter SemiBold", Theme.ui(Font.BOLD, 13f).getFontName());
        assertEquals("Orbitron", Theme.titre(20f).getFamily());
        assertEquals(20f, Theme.titre(20f).getSize2D());
    }

    @Test
    void chaqueJoueurASaCouleurEtLesCouleursRecommencentApresHuit() {
        assertNotEquals(Theme.couleurJoueur(1), Theme.couleurJoueur(2));
        assertEquals(Theme.couleurJoueur(1), Theme.couleurJoueur(9));
    }

    @Test
    void laJaugePasseDuVertAuRouge() {
        assertEquals(Theme.SUCCES, Theme.couleurEnergie(0.9));
        assertEquals(Theme.ALERTE, Theme.couleurEnergie(0.5));
        assertEquals(Theme.DANGER, Theme.couleurEnergie(0.1));
    }

    @Test
    void opaciteEtMelange() {
        assertEquals(128, Theme.alpha(Color.RED, 0.5).getAlpha());
        assertEquals(new Color(127, 127, 127), Theme.melange(Color.BLACK, Color.WHITE, 0.5));
        assertEquals("#5B8CFF", Theme.hexa(Theme.ACCENT));
    }
}
