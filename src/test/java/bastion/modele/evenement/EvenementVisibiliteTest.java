package bastion.modele.evenement;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test de la règle de visibilité par défaut d'un événement (utilisée par le proxy, US13).
 */
class EvenementVisibiliteTest {

    /** Événement qui ne redéfinit rien : il est donc public. */
    private static final class EvenementPublic implements Evenement {
    }

    @Test
    void unEvenementEstVisibleParTousParDefaut() {
        Evenement evenement = new EvenementPublic();

        assertTrue(evenement.estVisiblePar(0));
        assertTrue(evenement.estVisiblePar(42));
    }
}
