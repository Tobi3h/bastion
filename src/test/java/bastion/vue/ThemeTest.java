package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import org.junit.jupiter.api.Test;

/** La police de l'interface est embarquée dans le .jar : elle est la même sur toutes les machines. */
class ThemeTest {

    @Test
    void laPoliceEstUbuntuChargeeDepuisLeJar() {
        Font police = Theme.police(Font.PLAIN, 13f);

        assertEquals("Ubuntu", police.getFamily());
        assertEquals(13f, police.getSize2D());
    }

    @Test
    void lesTitresSontEnGras() {
        Font titre = Theme.police(Font.BOLD, 20f);

        assertEquals("Ubuntu", titre.getFamily());
        assertTrue(titre.isBold());
    }

    @Test
    void chaqueJoueurAUneCouleurDifferenteQuelQueSoitLeurNombre() {
        java.util.Set<Integer> couleurs = new java.util.HashSet<>();
        for (int id = 1; id <= 30; id++) {
            couleurs.add(Theme.couleurJoueur(id).getRGB());
        }

        assertEquals(30, couleurs.size());
    }

    @Test
    void lesDouzePremiersJoueursOntDesCouleursBienDistinctes() {
        for (int a = 1; a <= 12; a++) {
            for (int b = a + 1; b <= 12; b++) {
                java.awt.Color x = Theme.couleurJoueur(a);
                java.awt.Color y = Theme.couleurJoueur(b);
                double ecart = Math.abs(x.getRed() - y.getRed()) + Math.abs(x.getGreen() - y.getGreen())
                        + Math.abs(x.getBlue() - y.getBlue());
                assertTrue(ecart > 90, "joueurs " + a + " et " + b + " trop proches : " + ecart);
            }
        }
    }

    @Test
    void leGrasUtiliseLaVraiePoliceGrasseEtNonUnGrasSimule() {
        assertEquals("Ubuntu Bold", Theme.police(Font.BOLD, 13f).getFontName());
        assertEquals("Ubuntu", Theme.police(Font.PLAIN, 13f).getFamily());
    }

    @Test
    void leThemeInstalleFlatLafEnSombre() throws Exception {
        javax.swing.LookAndFeel avant = javax.swing.UIManager.getLookAndFeel();
        try {
            Theme.installer();

            assertTrue(javax.swing.UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatDarkLaf,
                    "FlatLaf sombre attendu : " + javax.swing.UIManager.getLookAndFeel().getName());
        } finally {
            javax.swing.UIManager.setLookAndFeel(avant);
        }
    }
}
