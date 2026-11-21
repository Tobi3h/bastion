package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la commande ActiverBouclier (US09, pattern Command).
 */
class ActiverBouclierTest {

    private final Position position = new Position(1, 1);

    @Test
    void testActivationPermiseSiCombattantVivantSansBouclier() {
        EtatCombattant acteur = new CombattantBase(1, "Atlas", position, 20, 2, 2, 5);
        PlateauMock plateau = new PlateauMock();
        ActiverBouclier action = new ActiverBouclier();

        assertTrue(action.estPermise(plateau, acteur));
        assertEquals("active son bouclier", action.decrire());
    }

    @Test
    void testActivationRefuseeSiBouclierDejaActif() {
        CombattantBase acteur = new CombattantBase(1, "Atlas", position, 20, 2, 2, 5);
        acteur.activerBouclier();
        PlateauMock plateau = new PlateauMock();
        ActiverBouclier action = new ActiverBouclier();

        assertFalse(action.estPermise(plateau, acteur));
    }

    @Test
    void testActivationRefuseeSiCombattantElimine() {
        CombattantBase acteur = new CombattantBase(1, "Atlas", position, 10, 2, 2, 5);
        acteur.retirerEnergie(10); // éliminé
        PlateauMock plateau = new PlateauMock();
        ActiverBouclier action = new ActiverBouclier();

        assertFalse(action.estPermise(plateau, acteur));
    }

    /** Mock minimal de Plateau pour isoler les tests de la commande. */
    private static final class PlateauMock implements Plateau {
        @Override public int nombreLignes() { return 5; }
        @Override public int nombreColonnes() { return 5; }
        @Override public boolean estMur(Position p) { return false; }
        @Override public boolean aPastille(Position p) { return false; }
        @Override public List<EtatCombattant> combattants() { return List.of(); }
        @Override public Optional<EtatCombattant> combattantEn(Position p) { return Optional.empty(); }
        @Override public List<bastion.modele.engin.EtatEngin> engins() { return List.of(); }
        @Override public int numeroTour() { return 1; }
        @Override public Optional<EtatCombattant> combattantCourant() { return Optional.empty(); }
        @Override public boolean estTerminee() { return false; }
        @Override public Optional<EtatCombattant> vainqueur() { return Optional.empty(); }
        @Override public void ajouterEcouteur(bastion.modele.evenement.EcouteurPartie e) { }
        @Override public void retirerEcouteur(bastion.modele.evenement.EcouteurPartie e) { }
    }
}
