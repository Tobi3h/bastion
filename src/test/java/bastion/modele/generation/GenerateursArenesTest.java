package bastion.modele.generation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests des générateurs d'arène symétrique et caverne, et du choix du générateur. */
class GenerateursArenesTest {

    private static final int LIGNES = 11;
    private static final int COLONNES = 15;

    private static void verifierArene(Grille grille, List<Position> departs, int joueurs) {
        assertEquals(joueurs, departs.size());
        assertEquals(joueurs, new HashSet<>(departs).size(), "départs distincts");
        departs.forEach(d -> assertFalse(grille.estMur(d), "départ sur un mur : " + d));
        assertTrue(Connexite.casesLibresReliees(grille), "toutes les cases libres communiquent");
        departs.forEach(d -> assertFalse(grille.aPastille(d), "pastille sur un départ"));
    }

    @Test
    void lAreneSymetriqueEstEquitable() {
        for (long graine = 0; graine < 30; graine++) {
            Grille grille = new Grille(LIGNES, COLONNES);
            List<Position> departs = new GenerateurSymetrique(0.16, 8, 25).generer(grille, 4, new Random(graine));
            verifierArene(grille, departs, 4);
            for (int l = 0; l < LIGNES; l++) {
                for (int c = 0; c < COLONNES; c++) {
                    Position p = new Position(l, c);
                    Position miroir = new Position(LIGNES - 1 - l, COLONNES - 1 - c);
                    assertEquals(grille.estMur(p), grille.estMur(miroir), "murs symétriques en " + p);
                }
            }
            assertEquals(List.of(new Position(0, 0), new Position(LIGNES - 1, COLONNES - 1),
                    new Position(0, COLONNES - 1), new Position(LIGNES - 1, 0)), departs);
        }
    }

    @Test
    void laCaverneResteOuverteEtConnexe() {
        for (long graine = 0; graine < 30; graine++) {
            Grille grille = new Grille(LIGNES, COLONNES);
            List<Position> departs = new GenerateurCaverne(0.16, 8, 25).generer(grille, 6, new Random(graine));
            verifierArene(grille, departs, 6);
            assertTrue(grille.nombreCasesLibres() >= LIGNES * COLONNES / 2);
            assertTrue(grille.pastilles().size() <= 8);
        }
    }

    @Test
    void laMemeGraineDonneLaMemeArene() {
        Grille a = new Grille(LIGNES, COLONNES);
        Grille b = new Grille(LIGNES, COLONNES);
        assertEquals(new GenerateurCaverne(0.2, 6, 25).generer(a, 4, new Random(7)),
                new GenerateurCaverne(0.2, 6, 25).generer(b, 4, new Random(7)));
        for (int l = 0; l < LIGNES; l++) {
            for (int c = 0; c < COLONNES; c++) {
                assertEquals(a.estMur(new Position(l, c)), b.estMur(new Position(l, c)));
            }
        }
    }

    @Test
    void laConfigurationChoisitLeGenerateur() {
        ConfigurationJeu config = ConfigurationJeu.creerParDefaut();
        assertInstanceOf(GenerateurSymetrique.class, Generateurs.pour(config, 4));
        assertInstanceOf(GenerateurCaverne.class, Generateurs.pour(
                config.avecArene(ConfigurationJeu.GENERATEUR_CAVERNE, 0.2, 6, 25), 4));
        assertInstanceOf(GenerateurAleatoire.class, Generateurs.pour(
                config.avecArene(ConfigurationJeu.GENERATEUR_ALEATOIRE, 0.2, 6, 25), 4));
        assertEquals("Caverne", Generateurs.libelle(ConfigurationJeu.GENERATEUR_CAVERNE));
    }
}
