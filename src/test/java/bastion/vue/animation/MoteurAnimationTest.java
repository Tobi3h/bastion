package bastion.vue.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import bastion.vue.animation.MoteurAnimation.EnCours;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du moteur d'animation : le temps est donné à la main, on n'attend rien. */
class MoteurAnimationTest {

    private static final Effet EXPLOSION = new Effet.Explosion(new Position(0, 0), true);

    @Test
    void laProgressionAvanceAvecLeTemps() {
        MoteurAnimation moteur = new MoteurAnimation(() -> { });
        moteur.ajouter(List.of(EXPLOSION), 1_000);

        List<EnCours> milieu = moteur.enCours(1_000 + EXPLOSION.dureeMs() / 2);
        assertEquals(1, milieu.size());
        assertEquals(0.5, milieu.get(0).progression(), 0.01);
    }

    @Test
    void unEffetTermineEstOublie() {
        MoteurAnimation moteur = new MoteurAnimation(() -> { });
        moteur.ajouter(List.of(EXPLOSION), 0);
        assertTrue(moteur.enCours(EXPLOSION.dureeMs() + 1).isEmpty());
        assertFalse(moteur.estActif());
    }

    @Test
    void ajouterUneListeVideNeFaitRien() {
        MoteurAnimation moteur = new MoteurAnimation(() -> { });
        moteur.ajouter(List.of(), 0);
        assertFalse(moteur.estActif());
    }
}
