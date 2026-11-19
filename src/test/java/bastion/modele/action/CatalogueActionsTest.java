package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link CatalogueActions}.
 */
class CatalogueActionsTest {

    /** Faux combattant : le vrai arrivera avec US04. */
    private record CombattantTest(int identifiant, String nom, Position position) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 2; }
        @Override public int bombes() { return 2; }
        @Override public int tirs() { return 5; }
    }

    private Plateau vueDAda;
    private EtatCombattant ada;

    @BeforeEach
    void preparer() {
        ada = new CombattantTest(1, "Ada", new Position(2, 2));
        EtatCombattant bob = new CombattantTest(2, "Bob", new Position(4, 4));
        Partie partie = new Partie(new Grille(5, 5), List.of(ada, bob), new OrdreFixe(), 10);
        partie.demarrer();
        vueDAda = new ProxyPlateauJoueur(partie, ada.identifiant());
    }

    @Test
    void ilYaToujoursAuMoinsUnCoupPossible() {
        assertFalse(CatalogueActions.actionsPermises(vueDAda, ada).isEmpty());
    }

    @Test
    void passerFaitToujoursPartieDesCoupsPossibles() {
        assertTrue(CatalogueActions.actionsPermises(vueDAda, ada).stream()
                .anyMatch(action -> action instanceof Passer));
    }

    @Test
    void chaqueCoupProposeEstPermis() {
        for (Action action : CatalogueActions.actionsPermises(vueDAda, ada)) {
            assertTrue(action.estPermise(vueDAda, ada), "coup interdit proposé : " + action.decrire());
        }
    }
}
