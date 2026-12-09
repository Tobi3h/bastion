package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Passer;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.BouclierExpire;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests d'intégration validant le cycle de vie du bouclier protecteur.
 */
class PartieBouclierTest {

    private Grille grille;
    private Combattant atlas;
    private Combattant bob;
    private Partie partie;
    private List<Evenement> evenements;

    @BeforeEach
    void preparer() {
        grille = new Grille(5, 5);
        atlas = new CombattantBase(1, "Atlas", new Position(1, 1), 20, 2, 2, 5);
        bob = new CombattantBase(2, "Bob", new Position(3, 3), 20, 2, 2, 5);
        partie = new Partie(grille, List.of(atlas, bob), new OrdreFixe(), 100);
        evenements = new ArrayList<>();
        partie.ajouterEcouteur(evenements::add);
        partie.demarrer();
    }

    @Test
    void testActivationBouclierCoutEnergieEtEtat() {
        boolean succes = partie.jouer(new ActiverBouclier());

        assertTrue(succes);
        assertEquals(20 - ConfigurationJeu.COUT_BOUCLIER_DEFAUT, atlas.energie());
        assertTrue(atlas.aBouclier());

        boolean evenementActive = evenements.stream().anyMatch(e -> e instanceof BouclierActive ba
                && ba.combattant().identifiant() == atlas.identifiant());
        assertTrue(evenementActive);
    }

    @Test
    void testBouclierResteActifPendantTourAdverseEtExpireAuProchainTour() {
        // Tour 1 : Atlas active son bouclier
        partie.jouer(new ActiverBouclier());
        assertTrue(atlas.aBouclier());

        // Tour 1 : Bob joue (passe son tour), le bouclier d'Atlas reste actif
        assertEquals(bob.identifiant(), partie.combattantCourant().orElseThrow().identifiant());
        assertTrue(atlas.aBouclier());
        partie.jouer(new Passer());

        // Tour 2 commence : Atlas reprend la main, son bouclier expire au début de son tour !
        assertEquals(2, partie.numeroTour());
        assertEquals(atlas.identifiant(), partie.combattantCourant().orElseThrow().identifiant());
        assertFalse(atlas.aBouclier());

        boolean evenementExpire = evenements.stream().anyMatch(e -> e instanceof BouclierExpire be
                && be.combattant().identifiant() == atlas.identifiant());
        assertTrue(evenementExpire);
    }

    @Test
    void testActivationImpossibleSiBouclierDejaActif() {
        atlas.activerBouclier();

        boolean succes = partie.jouer(new ActiverBouclier());

        assertFalse(succes);
        boolean actionImpossible = evenements.stream().anyMatch(e -> e instanceof ActionImpossible);
        assertTrue(actionImpossible);
    }
}
