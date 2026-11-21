package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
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

    private Plateau vueDAda;
    private CombattantBase ada;

    @BeforeEach
    void preparer() {
        ada = new CombattantBase(1, "Ada", new Position(2, 2), 10, 2, 2, 5);
        CombattantBase bob = new CombattantBase(2, "Bob", new Position(4, 4), 10, 2, 2, 5);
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

    @Test
    void lesDeuxTirsSontProposesQuandIlResteDesMunitions() {
        long tirs = CatalogueActions.actionsPermises(vueDAda, ada).stream()
                .filter(action -> action instanceof Tirer).count();

        assertEquals(2, tirs);
    }

    @Test
    void uneMineEtUneBombeSontProposeesSurChacuneDesHuitCasesVoisines() {
        long poses = CatalogueActions.actionsPermises(vueDAda, ada).stream()
                .filter(action -> action instanceof PoserEngin).count();

        assertEquals(8 * 2, poses); // 8 cases × (mine ou bombe) ; la visibilité découle du type
    }

    @Test
    void sansMunitionsAucunTirNiEnginNEstPropose() {
        CombattantBase desarme = new CombattantBase(3, "Cyd", new Position(0, 0), 10, 0, 0, 0);
        CombattantBase autre = new CombattantBase(4, "Dan", new Position(4, 4), 10, 0, 0, 0);
        Partie partie = new Partie(new Grille(5, 5), List.of(desarme, autre), new OrdreFixe(), 10);
        partie.demarrer();

        List<Action> coups = CatalogueActions.actionsPermises(new ProxyPlateauJoueur(partie, 3), desarme);

        assertTrue(coups.stream().noneMatch(c -> c instanceof Tirer || c instanceof PoserEngin));
        assertTrue(coups.stream().anyMatch(c -> c instanceof Passer));
    }

    @Test
    void lesQuatreDeplacementsSontProposesAuMilieuDUneGrilleVide() {
        long pas = CatalogueActions.actionsPermises(vueDAda, ada).stream()
                .filter(action -> action instanceof Deplacer).count();

        assertEquals(4, pas);
    }

    @Test
    void leBouclierEstPropose() {
        assertTrue(CatalogueActions.actionsPermises(vueDAda, ada).stream()
                .anyMatch(action -> action instanceof ActiverBouclier));
    }
}
