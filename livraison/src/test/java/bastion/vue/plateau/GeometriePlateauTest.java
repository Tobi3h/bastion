package bastion.vue.plateau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/** Tests de la correspondance entre cases et pixels. */
class GeometriePlateauTest {

    @Test
    void laGrilleEstCentreeEtTientDansLaZone() {
        GeometriePlateau geo = GeometriePlateau.ajuster(800, 600, 10, 15, 26);

        assertEquals(49, geo.cote());
        assertTrue(geo.largeur() <= 800 - 2 * 26 && geo.hauteur() <= 600 - 2 * 26);
        assertEquals(800 - geo.largeur(), 2 * geo.origineX(), 1);
        assertEquals(geo.x(2) + geo.cote() / 2, geo.cx(2));
    }

    @Test
    void unPointDonneSaCaseOuRienHorsDeLaGrille() {
        GeometriePlateau geo = new GeometriePlateau(40, 100, 50, 5, 6);

        assertEquals(new Position(1, 2), geo.caseEn(100 + 2 * 40 + 5, 50 + 40 + 39).orElseThrow());
        assertTrue(geo.caseEn(99, 60).isEmpty());
        assertTrue(geo.caseEn(100 + 6 * 40, 60).isEmpty());
    }
}
