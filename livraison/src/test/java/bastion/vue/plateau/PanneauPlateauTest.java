package bastion.vue.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.Main;
import bastion.config.ConfigurationJeu;
import bastion.match.Match;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.grille.Position;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.PartieDeTest;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du plateau graphique : dessin, infobulles, surbrillance et changement de point de vue. */
class PanneauPlateauTest {

    private static BufferedImage dessiner(PanneauPlateau panneau) {
        panneau.setSize(700, 520);
        BufferedImage image = new BufferedImage(700, 520, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        panneau.paint(g);
        g.dispose();
        return image;
    }

    @Test
    void unePartieEnCoursSeDessineSansErreurDansLesDeuxVues() {
        Match match = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 7);
        for (int i = 0; i < 40 && !match.estTerminee(); i++) {
            match.etape();
        }
        PanneauPlateau arbitre = new PanneauPlateau(match.plateau());
        PanneauPlateau joueur = new PanneauPlateau(match.vueDe(1));

        BufferedImage image = dessiner(arbitre);
        dessiner(joueur);

        assertTrue(new Color(image.getRGB(350, 260), true).getAlpha() > 0, "le plateau est opaque");
    }

    @Test
    void lInfobulleDecritLeCombattantEtLeMur() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        PanneauPlateau panneau = new PanneauPlateau(partie);

        String alice = panneau.infobulle(new Position(0, 0));
        assertTrue(alice.contains("Alice") && alice.contains("Énergie : 10"), alice);
        assertTrue(panneau.infobulle(new Position(2, 2)).contains("Mur"));
    }

    @Test
    void laSurbrillanceEtLaConsigneSontMemorisees() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        PanneauPlateau panneau = new PanneauPlateau(partie);

        panneau.fixerSurbrillance(List.of(new Position(0, 1)), Color.RED);
        panneau.fixerConsigne("À vous !");
        dessiner(panneau);

        assertEquals(java.util.Set.of(new Position(0, 1)), panneau.surbrillance());
        assertEquals("À vous !", panneau.consigne());
    }

    @Test
    void changerDePointDeVueRebrancheLeComposant() {
        Partie partie = PartieDeTest.creer(10);
        partie.demarrer();
        PanneauPlateau panneau = new PanneauPlateau(partie);
        ProxyPlateauJoueur vue = new ProxyPlateauJoueur(partie, 2);

        panneau.observer(vue);

        assertEquals(vue, panneau.plateau());
        panneau.detacher();
    }

    @Test
    void unTirAUneExtremiteParDirectionParcourue() {
        CombattantBase tireur = new CombattantBase(1, "t", new Position(2, 2), 10, 0, 0, 1);
        TirEffectue tir = new TirEffectue(tireur, true, List.of(new Position(2, 1), new Position(2, 0),
                new Position(2, 3)), List.of());

        assertEquals(List.of(new Position(2, 0), new Position(2, 3)), PanneauPlateau.extremites(tir));
        assertFalse(PanneauPlateau.extremites(new TirEffectue(tireur, false, List.of(), List.of())).iterator()
                .hasNext());
    }
}
