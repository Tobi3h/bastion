package bastion.modele.grille;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link Grille} : dimensions, bords, murs et pastilles.
 */
class GrilleTest {

    // ----- création -----

    @Test
    void uneGrilleNeuveNaNiMurNiPastille() {
        // Préparer
        Grille grille = new Grille(4, 5);

        // Vérifier
        assertEquals(4, grille.nombreLignes());
        assertEquals(5, grille.nombreColonnes());
        assertEquals(20, grille.nombreCasesLibres());
        assertTrue(grille.pastilles().isEmpty());
    }

    @Test
    void uneGrilleTropPetiteEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Grille(1, 9));
        assertThrows(IllegalArgumentException.class, () -> new Grille(9, 1));
    }

    // ----- bords -----

    @Test
    void estDedansReconnaitLesBords() {
        Grille grille = new Grille(4, 5);

        assertTrue(grille.estDedans(new Position(0, 0)), "coin haut-gauche");
        assertTrue(grille.estDedans(new Position(3, 4)), "coin bas-droite");
        assertFalse(grille.estDedans(new Position(-1, 0)), "au-dessus");
        assertFalse(grille.estDedans(new Position(4, 0)), "en dessous");
        assertFalse(grille.estDedans(new Position(0, 5)), "à droite");
    }

    @Test
    void uneCaseHorsGrilleCompteCommeUnMur() {
        Grille grille = new Grille(4, 5);

        // Avancer depuis le coin sort de la grille : la case obtenue est traitée comme un mur
        Position horsGrille = new Position(0, 0).avancer(Direction.HAUT);

        assertTrue(grille.estMur(horsGrille));
    }

    // ----- murs -----

    @Test
    void placerUnMurPuisLeRetirer() {
        Grille grille = new Grille(4, 5);
        Position p = new Position(2, 3);

        grille.placerMur(p);
        assertTrue(grille.estMur(p));
        assertEquals(19, grille.nombreCasesLibres());

        grille.retirerMur(p);
        assertFalse(grille.estMur(p));
        assertEquals(20, grille.nombreCasesLibres());
    }

    @Test
    void placerOuRetirerUnMurHorsGrilleEstRefuse() {
        Grille grille = new Grille(4, 5);
        Position horsGrille = new Position(9, 9);

        assertThrows(IllegalArgumentException.class, () -> grille.placerMur(horsGrille));
        assertThrows(IllegalArgumentException.class, () -> grille.retirerMur(horsGrille));
    }

    @Test
    void placerUnMurSupprimeLaPastilleDeLaCase() {
        Grille grille = new Grille(3, 3);
        Position p = new Position(1, 1);
        grille.ajouterPastille(p, 10);

        grille.placerMur(p);

        assertTrue(grille.pastilles().isEmpty());
    }

    @Test
    void retirerUnMurNeFaitPasRevenirLaPastille() {
        Grille grille = new Grille(3, 3);
        Position p = new Position(1, 1);
        grille.ajouterPastille(p, 10);
        grille.placerMur(p);

        grille.retirerMur(p);

        assertFalse(grille.aPastille(p));
    }

    // ----- pastilles -----

    @Test
    void ajouterUnePastilleLaRendVisibleSurSaCaseSeulement() {
        Grille grille = new Grille(4, 5);
        Position p = new Position(1, 2);

        grille.ajouterPastille(p, 10);

        assertTrue(grille.aPastille(p));
        assertFalse(grille.aPastille(new Position(0, 0)), "pas de pastille ailleurs");
        assertTrue(grille.pastilles().contains(new Pastille(p, 10)));
    }

    @Test
    void uneCaseNePorteQuUnePastille() {
        Grille grille = new Grille(4, 5);
        Position p = new Position(1, 2);

        grille.ajouterPastille(p, 10);
        grille.ajouterPastille(p, 25);

        // La seconde remplace la première
        assertEquals(1, grille.pastilles().size());
        assertEquals(25, grille.ramasserPastille(p));
    }

    @Test
    void unePastilleSurUnMurOuHorsGrilleEstRefusee() {
        Grille grille = new Grille(4, 5);
        Position mur = new Position(1, 1);
        grille.placerMur(mur);

        assertThrows(IllegalArgumentException.class, () -> grille.ajouterPastille(mur, 10));
        assertThrows(IllegalArgumentException.class, () -> grille.ajouterPastille(new Position(-1, 0), 10));
    }

    @Test
    void ramasserUnePastilleRendSonEnergieEtLaFaitDisparaitre() {
        Grille grille = new Grille(4, 5);
        Position p = new Position(1, 2);
        grille.ajouterPastille(p, 10);

        int energie = grille.ramasserPastille(p);

        assertEquals(10, energie);
        assertFalse(grille.aPastille(p));
        assertEquals(0, grille.ramasserPastille(p), "on ne ramasse pas deux fois la même pastille");
    }

    @Test
    void ramasserSurUneCaseVideRendZero() {
        Grille grille = new Grille(4, 5);

        assertEquals(0, grille.ramasserPastille(new Position(0, 0)));
    }

    @Test
    void laListeDesPastillesNePeutPasEtreModifieeDeLExterieur() {
        Grille grille = new Grille(4, 5);
        grille.ajouterPastille(new Position(1, 2), 10);

        Collection<Pastille> vue = grille.pastilles();

        
        assertThrows(UnsupportedOperationException.class, vue::clear);
    }
}
