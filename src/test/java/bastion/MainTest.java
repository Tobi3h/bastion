package bastion;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Exemple de test JUnit 5 : il sert de modèle pour écrire les autres.
 *
 * <p>Un test suit toujours le même schéma : préparer, agir, vérifier.
 */
class MainTest {

    @Test
    void leMessageAccueilContientLeNomDuJeu() {
        // Agir
        String message = Main.messageAccueil();

        // Vérifier
        assertTrue(message.contains("Bastion"), "Le message doit citer le nom du jeu");
    }
}
