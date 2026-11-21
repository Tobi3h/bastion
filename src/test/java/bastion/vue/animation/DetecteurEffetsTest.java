package bastion.vue.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import bastion.vue.animation.Photo.PhotoCombattant;
import bastion.vue.animation.Photo.PhotoEngin;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests de la détection des effets : on compare deux photos écrites à la main. */
class DetecteurEffetsTest {

    private static PhotoCombattant combattant(int id, int ligne, int colonne, int energie, int tirs, boolean vivant) {
        return new PhotoCombattant(id, "c" + id, new Position(ligne, colonne), energie, tirs, 1, 1, vivant, false);
    }

    private static Photo photo(List<PhotoCombattant> combattants, List<PhotoEngin> engins, Set<Position> pastilles) {
        return new Photo(combattants, engins, pastilles);
    }

    @Test
    void sansPhotoPrecedenteIlNYARienAMontrer() {
        Photo p = photo(List.of(combattant(1, 0, 0, 10, 1, true)), List.of(), Set.of());
        assertTrue(DetecteurEffets.comparer(null, p).isEmpty());
    }

    @Test
    void deuxPhotosIdentiquesNeDonnentAucunEffet() {
        Photo p = photo(List.of(combattant(1, 0, 0, 10, 1, true)), List.of(), Set.of());
        assertTrue(DetecteurEffets.comparer(p, p).isEmpty());
    }

    @Test
    void unTirAligneMontreLeTirEtLesDegats() {
        Photo avant = photo(List.of(combattant(1, 2, 0, 10, 3, true), combattant(2, 2, 3, 10, 3, true),
                combattant(3, 5, 5, 10, 3, true)), List.of(), Set.of());
        Photo apres = photo(List.of(combattant(1, 2, 0, 10, 2, true), combattant(2, 2, 3, 7, 3, true),
                combattant(3, 5, 5, 10, 3, true)), List.of(), Set.of());

        List<Effet> effets = DetecteurEffets.comparer(avant, apres);

        Effet.Tir tir = effets.stream().filter(Effet.Tir.class::isInstance).map(Effet.Tir.class::cast)
                .findFirst().orElseThrow();
        assertEquals(new Position(2, 0), tir.origine());
        assertEquals(List.of(new Position(2, 3)), tir.cibles());
        assertTrue(effets.contains(new Effet.Variation("c2", new Position(2, 3), -3)));
    }

    @Test
    void unTirSansTouchePasDeCible() {
        Photo avant = photo(List.of(combattant(1, 2, 0, 10, 3, true)), List.of(), Set.of());
        Photo apres = photo(List.of(combattant(1, 2, 0, 10, 2, true)), List.of(), Set.of());
        Effet.Tir tir = assertInstanceOf(Effet.Tir.class, DetecteurEffets.comparer(avant, apres).get(0));
        assertTrue(tir.cibles().isEmpty());
    }

    @Test
    void unDeplacementEstDetecte() {
        Photo avant = photo(List.of(combattant(1, 0, 0, 10, 1, true)), List.of(), Set.of());
        Photo apres = photo(List.of(combattant(1, 0, 1, 10, 1, true)), List.of(), Set.of());
        assertEquals(List.of(new Effet.Deplacement(1, "c1", new Position(0, 0), new Position(0, 1))),
                DetecteurEffets.comparer(avant, apres));
    }

    @Test
    void uneBombeQuiDisparaitExplose() {
        PhotoEngin bombe = new PhotoEngin(new Position(3, 3), true, true, 1);
        Photo avant = photo(List.of(), List.of(bombe), Set.of());
        Photo apres = photo(List.of(), List.of(), Set.of());
        assertEquals(List.of(new Effet.Explosion(new Position(3, 3), true)), DetecteurEffets.comparer(avant, apres));
    }

    @Test
    void unEnginQuiApparaitEstPose() {
        PhotoEngin mine = new PhotoEngin(new Position(1, 1), false, false, 1);
        Photo avant = photo(List.of(), List.of(), Set.of());
        Photo apres = photo(List.of(), List.of(mine), Set.of());
        assertEquals(List.of(new Effet.Pose(new Position(1, 1), false)), DetecteurEffets.comparer(avant, apres));
    }

    @Test
    void uneEliminationEtUnePastilleRamassee() {
        Position p = new Position(4, 4);
        Photo avant = photo(List.of(combattant(1, 4, 4, 2, 1, true)), List.of(), Set.of(p));
        Photo apres = photo(List.of(combattant(1, 4, 4, 0, 1, false)), List.of(), Set.of());
        List<Effet> effets = DetecteurEffets.comparer(avant, apres);
        assertTrue(effets.contains(new Effet.Elimination("c1", p)));
        assertTrue(effets.contains(new Effet.Ramassage(p)));
        assertTrue(effets.contains(new Effet.Variation("c1", p, -2)));
    }

    @Test
    void lesTextesDuJournalSontLisibles() {
        assertEquals("Une bombe explose en D4", new Effet.Explosion(new Position(3, 3), true).texte());
        assertEquals("c2 perd 3 d'énergie", new Effet.Variation("c2", new Position(0, 0), -3).texte());
        assertEquals("c1 tire dans le vide", new Effet.Tir("c1", new Position(0, 0), List.of()).texte());
    }
}
