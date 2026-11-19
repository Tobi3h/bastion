package bastion.modele.engin;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/** Tests d'un engin : visibilité et compte à rebours. */
class EnginTest {

    @Test
    void unEnginPublicEstVuParTous() {
        Engin engin = new Engin(new Position(1, 1), 1, false, true, 3);
        assertTrue(engin.estVisiblePar(1));
        assertTrue(engin.estVisiblePar(2));
    }

    @Test
    void unEnginCacheNEstVuQueParSonPoseur() {
        Engin engin = new Engin(new Position(1, 1), 1, true, false, 3);
        assertTrue(engin.estVisiblePar(1));
        assertFalse(engin.estVisiblePar(2));
    }

    @Test
    void uneBombeExploseQuandLeCompteARebourAtteintZero() {
        Engin bombe = new Engin(new Position(1, 1), 1, true, true, 2);
        assertFalse(bombe.decompter());
        assertTrue(bombe.decompter());
    }
}