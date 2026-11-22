package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Deplacer;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests d'intégration validant le déplacement des combattants dans une partie (US06).
 */
class PartieDeplacementTest {

    private Grille grille;
    private Combattant atlas;
    private Combattant nova;
    private Partie partie;
    private List<Evenement> evenements;

    @BeforeEach
    void preparer() {
        grille = new Grille(6, 6);
        atlas = new CombattantBase(1, "Atlas", new Position(1, 1), 20, 2, 2, 5);
        nova = new CombattantBase(2, "Nova", new Position(4, 4), 20, 2, 2, 5);
        partie = new Partie(grille, List.of(atlas, nova), new OrdreFixe(), 100);
        evenements = new ArrayList<>();
        partie.ajouterEcouteur(evenements::add);
        partie.demarrer();
    }

    @Test
    void testDeplacementValideCoutEnergieEtPosition() {
        Position destination = new Position(2, 1);
        boolean succes = partie.jouer(new Deplacer(Direction.BAS));

        assertTrue(succes);
        assertEquals(destination, atlas.position());
        assertEquals(19, atlas.energie()); // 20 - 1 (cout deplacement)

        boolean evenementTrouve = evenements.stream().anyMatch(e -> e instanceof CombattantDeplace cd
                && cd.depart().equals(new Position(1, 1))
                && cd.arrivee().equals(destination));
        assertTrue(evenementTrouve);
    }

    @Test
    void testDeplacementRamassePastille() {
        Position casePastille = new Position(1, 2);
        grille.ajouterPastille(casePastille, 10);

        boolean succes = partie.jouer(new Deplacer(Direction.DROITE));

        assertTrue(succes);
        assertEquals(casePastille, atlas.position());
        assertEquals(29, atlas.energie()); // 20 - 1 + 10 = 29
        assertFalse(grille.aPastille(casePastille));

        boolean ramassageAnnonce = evenements.stream().anyMatch(e -> e instanceof PastilleRamassee pr
                && pr.position().equals(casePastille)
                && pr.energie() == 10);
        assertTrue(ramassageAnnonce);
    }

    @Test
    void testDeplacementVersMurEstRefuse() {
        Position caseMur = new Position(0, 1);
        grille.placerMur(caseMur);

        boolean succes = partie.jouer(new Deplacer(Direction.HAUT));

        assertFalse(succes);
        assertEquals(new Position(1, 1), atlas.position());
        assertEquals(20, atlas.energie());

        boolean actionImpossibleAnnoncee = evenements.stream().anyMatch(e -> e instanceof ActionImpossible);
        assertTrue(actionImpossibleAnnoncee);
    }

    @Test
    void testDeplacementVersCaseOccupeeEstRefuse() {
        // Rapproche Nova sur la case voisine d'Atlas
        nova.deplacerVers(new Position(1, 2));

        boolean succes = partie.jouer(new Deplacer(Direction.DROITE));

        assertFalse(succes);
        assertEquals(new Position(1, 1), atlas.position());
        assertEquals(20, atlas.energie());
    }

    @Test
    void testDeplacementCoutProvoqueEliminationSiEnergieNulle() {
        atlas.retirerEnergie(19); // reste 1 PE
        assertEquals(1, atlas.energie());

        boolean succes = partie.jouer(new Deplacer(Direction.BAS));

        assertTrue(succes);
        assertEquals(0, atlas.energie());
        assertFalse(atlas.estVivant());

        boolean eliminationAnnoncee = evenements.stream().anyMatch(e -> e instanceof CombattantElimine ce
                && ce.combattant().identifiant() == atlas.identifiant());
        assertTrue(eliminationAnnoncee);
    }
}
