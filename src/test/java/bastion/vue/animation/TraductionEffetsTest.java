package bastion.vue.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
import bastion.modele.engin.Engin;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.evenement.TourCommence;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Chaque événement de la partie devient l'effet animé qui le montre. */
class TraductionEffetsTest {

    private final CombattantBase alice = new CombattantBase(1, "Alice", new Position(0, 0), 10, 2, 2, 3);
    private final CombattantBase bob = new CombattantBase(2, "Bob", new Position(0, 2), 10, 2, 2, 3);

    @Test
    void unTirDevientUnEffetTirAvecToutesSesCasesEtSesCibles() {
        List<Position> trajectoire = List.of(new Position(0, 1), new Position(0, 2), new Position(0, 3));
        List<Effet> effets = SuiviPartie.effetsDe(new TirEffectue(alice, true, trajectoire, List.of(bob)));

        assertEquals(List.of(new Effet.Tir("Alice", new Position(0, 0), trajectoire, List.of(new Position(0, 2)))),
                effets);
    }

    @Test
    void desDegatsDeviennentUneVariationNegative() {
        assertEquals(List.of(new Effet.Variation("Bob", new Position(0, 2), -3)),
                SuiviPartie.effetsDe(new CombattantTouche(bob, 3)));
    }

    @Test
    void unDeplacementDevientUnGlissement() {
        assertEquals(List.of(new Effet.Deplacement(1, "Alice", new Position(0, 0), new Position(1, 0))),
                SuiviPartie.effetsDe(new CombattantDeplace(alice, new Position(0, 0), new Position(1, 0))));
    }

    @Test
    void poseEtExplosionDEngins() {
        Engin bombe = new Engin(new Position(1, 1), 1, true, true, 3);

        assertEquals(List.of(new Effet.Pose(new Position(1, 1), true)), SuiviPartie.effetsDe(new EnginPose(alice, bombe)));
        assertEquals(List.of(new Effet.Explosion(new Position(1, 1), true)),
                SuiviPartie.effetsDe(new Explosion(bombe, Set.of(new Position(1, 1)), List.of())));
    }

    @Test
    void unePastilleRamasseeMontreLeRamassageEtLEnergieGagnee() {
        List<Effet> effets = SuiviPartie.effetsDe(new PastilleRamassee(alice, new Position(0, 1), 5));

        assertTrue(effets.contains(new Effet.Ramassage(new Position(0, 1))));
        assertTrue(effets.contains(new Effet.Variation("Alice", new Position(0, 1), 5)));
    }

    @Test
    void uneEliminationEstMontree() {
        assertEquals(List.of(new Effet.Elimination("Bob", new Position(0, 2))),
                SuiviPartie.effetsDe(new CombattantElimine(bob)));
    }

    @Test
    void unEvenementSansActionVisibleNeDonneAucunEffet() {
        assertTrue(SuiviPartie.effetsDe(new TourCommence(2)).isEmpty());
    }
}
