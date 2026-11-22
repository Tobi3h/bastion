package bastion.modele.generation;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests du générateur aléatoire et de la vérification de connexité, sur 40 graines. */
class GenerateurAleatoireTest {

    private static final int LIGNES = 12;
    private static final int COLONNES = 15;
    private static final int NB_JOUEURS = 4;
    private static final int NB_MURS = 30;
    private static final int NB_PASTILLES = 10;
    private static final int ENERGIE = 20;
    private static final int DISTANCE_MIN = 6;
    private static final int NB_GRAINES = 40;
    private static final int GRAINE_FIXE = 7;
    private static final int PETITE_TAILLE = 3;

    private static List<Position> generer(Grille grille, long graine) {
        GridGenerator generateur =
                new GenerateurAleatoire(NB_MURS, NB_PASTILLES, ENERGIE, DISTANCE_MIN);
        return generateur.generer(grille, NB_JOUEURS, new Random(graine));
    }

    @Test
    void toutesLesCasesLibresSontRelieesSur40Graines() {
        for (long graine = 0; graine < NB_GRAINES; graine++) {
            Grille grille = new Grille(LIGNES, COLONNES);
            generer(grille, graine);
            assertTrue(Connexite.casesLibresReliees(grille), "graine " + graine);
        }
    }

    @Test
    void lesDepartsSontLibresDistinctsEtEloignesSur40Graines() {
        for (long graine = 0; graine < NB_GRAINES; graine++) {
            Grille grille = new Grille(LIGNES, COLONNES);
            List<Position> departs = generer(grille, graine);
            assertEquals(NB_JOUEURS, departs.size(), "graine " + graine);
            for (int i = 0; i < departs.size(); i++) {
                assertFalse(grille.estMur(departs.get(i)), "graine " + graine);
                for (int j = i + 1; j < departs.size(); j++) {
                    int d = GenerateurAleatoire.distance(departs.get(i), departs.get(j));
                    assertTrue(d >= DISTANCE_MIN, "graine " + graine + " : départs trop proches");
                }
            }
        }
    }

    @Test
    void lesPastillesSontSurDesCasesLibresHorsDeparts() {
        for (long graine = 0; graine < NB_GRAINES; graine++) {
            Grille grille = new Grille(LIGNES, COLONNES);
            List<Position> departs = generer(grille, graine);
            for (int l = 0; l < LIGNES; l++) {
                for (int c = 0; c < COLONNES; c++) {
                    Position p = new Position(l, c);
                    if (grille.aPastille(p)) {
                        assertFalse(grille.estMur(p), "graine " + graine);
                        assertFalse(departs.contains(p), "graine " + graine);
                    }
                }
            }
        }
    }

    @Test
    void memeGraineDonneLaMemeGrille() {
        Grille a = new Grille(LIGNES, COLONNES);
        Grille b = new Grille(LIGNES, COLONNES);
        assertEquals(generer(a, GRAINE_FIXE), generer(b, GRAINE_FIXE));
        for (int l = 0; l < LIGNES; l++) {
            for (int c = 0; c < COLONNES; c++) {
                Position p = new Position(l, c);
                assertEquals(a.estMur(p), b.estMur(p));
                assertEquals(a.aPastille(p), b.aPastille(p));
            }
        }
    }

    @Test
    void connexiteDetecteUneZoneIsolee() {
        Grille grille = new Grille(PETITE_TAILLE, PETITE_TAILLE);
        assertTrue(Connexite.casesLibresReliees(grille));
        for (int l = 0; l < PETITE_TAILLE; l++) {
            grille.placerMur(new Position(l, 1));
        }
        assertFalse(Connexite.casesLibresReliees(grille));
    }
}
