package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du calcul des cibles d'un tir : portée, murs, sens du tir. */
class LigneDeTirTest {

    private static final int PORTEE = 4;
    private static final Position TIREUR = new Position(4, 4);

    private record CombattantTest(int identifiant, String nom, int energie, Position position,
                                  boolean estVivant, boolean aBouclier, int mines, int bombes, int tirs)
            implements EtatCombattant {
    }

    private static CombattantTest en(int identifiant, int ligne, int colonne) {
        return new CombattantTest(identifiant, "c" + identifiant, 20, new Position(ligne, colonne),
                true, false, 0, 0, 5);
    }

    @Test
    void toucheDesDeuxCotesSurLaLigne() {
        CombattantTest gauche = en(1, 4, 2);
        CombattantTest droite = en(2, 4, 6);
        List<EtatCombattant> touches = LigneDeTir.cibles(new Grille(9, 9),
                List.of(en(0, 4, 4), gauche, droite), TIREUR, true, PORTEE);
        assertEquals(List.of(gauche, droite), touches);
    }

    @Test
    void neToucheQueLesCasesAStrictementMoinsDeLaPortee() {
        CombattantTest aTrois = en(1, 4, 1);
        CombattantTest aQuatre = en(2, 4, 8);
        List<EtatCombattant> touches = LigneDeTir.cibles(new Grille(9, 9),
                List.of(aTrois, aQuatre), TIREUR, true, PORTEE);
        assertEquals(List.of(aTrois), touches);
    }

    @Test
    void unMurArreteLeTirDeSonCote() {
        Grille grille = new Grille(9, 9);
        grille.placerMur(new Position(4, 5));
        CombattantTest derriereLeMur = en(1, 4, 6);
        CombattantTest deLAutreCote = en(2, 4, 3);
        List<EtatCombattant> touches = LigneDeTir.cibles(grille,
                List.of(derriereLeMur, deLAutreCote), TIREUR, true, PORTEE);
        assertEquals(List.of(deLAutreCote), touches);
    }

    @Test
    void unTirVerticalNeToucheQueLaColonne() {
        CombattantTest surLaLigne = en(1, 4, 5);
        CombattantTest enHaut = en(2, 2, 4);
        CombattantTest enBas = en(3, 6, 4);
        List<EtatCombattant> touches = LigneDeTir.cibles(new Grille(9, 9),
                List.of(surLaLigne, enHaut, enBas), TIREUR, false, PORTEE);
        assertEquals(List.of(enHaut, enBas), touches);
    }

    @Test
    void leBordDeLaGrilleArreteLeTir() {
        List<EtatCombattant> touches = LigneDeTir.cibles(new Grille(9, 9),
                List.of(en(1, 0, 1)), new Position(0, 0), true, PORTEE);
        assertEquals(List.of(en(1, 0, 1)), touches);
        assertTrue(LigneDeTir.cibles(new Grille(9, 9), List.of(), new Position(0, 0), false, PORTEE)
                .isEmpty());
    }
}