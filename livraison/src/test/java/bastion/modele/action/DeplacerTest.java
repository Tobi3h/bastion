package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la commande Deplacer (US06, pattern Command).
 */
class DeplacerTest {

    private final Position depart = new Position(2, 2);

    @Test
    void testDeplacementVersCaseLibreEstPermis() {
        EtatCombattant acteur = new CombattantBase(1, "Atlas", depart, 20, 2, 2, 5);
        PlateauMock plateau = new PlateauMock();
        Deplacer action = new Deplacer(Direction.HAUT);

        assertTrue(action.estPermise(plateau, acteur));
        assertEquals(Direction.HAUT, action.direction());
    }

    @Test
    void testDeplacementVersMurInterdit() {
        EtatCombattant acteur = new CombattantBase(1, "Atlas", depart, 20, 2, 2, 5);
        PlateauMock plateau = new PlateauMock();
        plateau.murs.add(depart.avancer(Direction.HAUT));
        Deplacer action = new Deplacer(Direction.HAUT);

        assertFalse(action.estPermise(plateau, acteur));
    }

    @Test
    void testDeplacementVersCaseOccupeeInterdit() {
        EtatCombattant acteur = new CombattantBase(1, "Atlas", depart, 20, 2, 2, 5);
        Position cible = depart.avancer(Direction.DROITE);
        EtatCombattant obstacle = new CombattantBase(2, "Lyra", cible, 20, 2, 2, 5);

        PlateauMock plateau = new PlateauMock();
        plateau.combattants.add(obstacle);
        Deplacer action = new Deplacer(Direction.DROITE);

        assertFalse(action.estPermise(plateau, acteur));
    }

    @Test
    void testDeplacementCombattantElimineInterdit() {
        CombattantBase acteur = new CombattantBase(1, "Atlas", depart, 10, 2, 2, 5);
        acteur.retirerEnergie(10); // éliminé
        PlateauMock plateau = new PlateauMock();
        Deplacer action = new Deplacer(Direction.BAS);

        assertFalse(action.estPermise(plateau, acteur));
    }

    @Test
    void testValidationDirectionNulle() {
        assertThrows(NullPointerException.class, () -> new Deplacer(null));
    }

    @Test
    void testDescriptionsDesDirections() {
        assertEquals("se déplace vers le haut", new Deplacer(Direction.HAUT).decrire());
        assertEquals("se déplace vers le bas", new Deplacer(Direction.BAS).decrire());
        assertEquals("se déplace vers la gauche", new Deplacer(Direction.GAUCHE).decrire());
        assertEquals("se déplace vers la droite", new Deplacer(Direction.DROITE).decrire());
    }

    /** Mock minimal de Plateau pour isoler les tests de la commande. */
    private static final class PlateauMock implements Plateau {
        final List<Position> murs = new ArrayList<>();
        final List<EtatCombattant> combattants = new ArrayList<>();

        @Override public int nombreLignes() { return 5; }
        @Override public int nombreColonnes() { return 5; }
        @Override public boolean estMur(Position p) { return murs.contains(p); }
        @Override public boolean aPastille(Position p) { return false; }
        @Override public List<EtatCombattant> combattants() { return combattants; }
        @Override public Optional<EtatCombattant> combattantEn(Position p) {
            return combattants.stream().filter(c -> c.position().equals(p) && c.estVivant()).findFirst();
        }
        @Override public List<bastion.modele.engin.EtatEngin> engins() { return List.of(); }
        @Override public int numeroTour() { return 1; }
        @Override public Optional<EtatCombattant> combattantCourant() { return Optional.empty(); }
        @Override public boolean estTerminee() { return false; }
        @Override public Optional<EtatCombattant> vainqueur() { return Optional.empty(); }
        @Override public void ajouterEcouteur(bastion.modele.evenement.EcouteurPartie e) { }
        @Override public void retirerEcouteur(bastion.modele.evenement.EcouteurPartie e) { }
    }
}
