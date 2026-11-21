package bastion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.match.Match;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Exemple de test JUnit 5 : il sert de modèle pour écrire les autres.
 *
 * <p>Un test suit toujours le même schéma : préparer, agir, vérifier.
 */
class MainTest {

    private static final ConfigurationJeu CONFIG = ConfigurationJeu.creerParDefaut();

    @Test
    void leMessageAccueilContientLeNomDuJeu() {
        // Agir
        String message = Main.messageAccueil();

        // Vérifier
        assertTrue(message.contains("Bastion"), "Le message doit citer le nom du jeu");
    }

    @Test
    void lePlateauALaTailleDeLaConfiguration() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();

        assertEquals(CONFIG.getHauteurGrille(), plateau.nombreLignes());
        assertEquals(CONFIG.getLargeurGrille(), plateau.nombreColonnes());
    }

    @Test
    void lesCombattantsSontPlacesSurDesCasesLibresDifferentes() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();
        List<EtatCombattant> combattants = plateau.combattants();

        assertEquals(CONFIG.getNombreJoueurs(), combattants.size());
        Set<Position> cases = new HashSet<>();
        for (EtatCombattant combattant : combattants) {
            assertFalse(plateau.estMur(combattant.position()), combattant.nom() + " est sur un mur");
            assertTrue(cases.add(combattant.position()), "deux combattants sur la même case");
        }
    }

    @Test
    void laPartieEstDemarreeEtUnCombattantALaMain() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();

        assertTrue(plateau.combattantCourant().isPresent());
    }

    @Test
    void laMemeGraineDonneLaMemeCarte() {
        Plateau a = Main.creerMatch(CONFIG, 42).plateau();
        Plateau b = Main.creerMatch(CONFIG, 42).plateau();

        for (int ligne = 0; ligne < a.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < a.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                assertEquals(a.estMur(p), b.estMur(p));
                assertEquals(a.aPastille(p), b.aPastille(p));
            }
        }
        assertEquals(a.combattants().stream().map(EtatCombattant::position).toList(),
                b.combattants().stream().map(EtatCombattant::position).toList());
    }

    @Test
    void lesRobotsJouentLaPartieJusquAuBout() {
        Match match = Main.creerMatch(CONFIG, 7);

        match.jouerJusquALaFin();

        assertTrue(match.estTerminee());
    }

    @Test
    void leNombreDeJoueursVientDeLaConfigurationEtChacunALaSienneDeCase() {
        for (int nombre : new int[] {2, 6, ConfigurationJeu.JOUEURS_MAX}) {
            Plateau plateau = Main.creerMatch(CONFIG.avecNombreJoueurs(nombre), 3).plateau();
            List<EtatCombattant> combattants = plateau.combattants();

            assertEquals(nombre, combattants.size());
            Set<Position> cases = new HashSet<>();
            for (EtatCombattant c : combattants) {
                assertFalse(plateau.estMur(c.position()), c.nom() + " est sur un mur");
                assertTrue(cases.add(c.position()), "deux combattants sur la même case");
            }
        }
    }

    @Test
    void unePartieAHuitJoueursVaJusquAuBout() {
        Match match = Main.creerMatch(CONFIG.avecNombreJoueurs(ConfigurationJeu.JOUEURS_MAX), 11);

        match.jouerJusquALaFin();

        assertTrue(match.estTerminee());
    }

    @Test
    void lesCombattantsSontRecrutesParLesFabriquesATourDeRole() {
        List<String> types = Main.creerMatch(CONFIG.avecNombreJoueurs(5), 3).plateau().combattants().stream()
                .map(EtatCombattant::type).toList();

        assertEquals(List.of("Soldat", "Sapeur", "Tireur d'élite", "Colosse", "Soldat"), types);
    }
}
