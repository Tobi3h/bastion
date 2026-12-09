package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests du tir appliqué par la partie : dégâts, munition, murs, portée, élimination. */
class PartieTirTest {

    private static final int TOURS_MAX = 10;
    private static final int DEGATS = ConfigurationJeu.DEGATS_TIR_DEFAUT;

    private Grille grille;

    @BeforeEach
    void preparer() {
        grille = new Grille(11, 11);
    }

    private static CombattantBase combattant(int id, int ligne, int colonne, int energie, int tirs) {
        return new CombattantBase(id, "c" + id, new Position(ligne, colonne), energie, 0, 0, tirs);
    }

    /** Démarre une partie où le tireur joue en premier. */
    private Partie demarrer(CombattantBase tireur, CombattantBase... autres) {
        List<CombattantBase> tous = new ArrayList<>();
        tous.add(tireur);
        tous.addAll(List.of(autres));
        Partie partie = new Partie(grille, tous, new OrdreFixe(), TOURS_MAX, ConfigurationJeu.creerParDefaut());
        partie.demarrer();
        assertEquals(tireur.identifiant(), partie.combattantCourant().orElseThrow().identifiant());
        return partie;
    }

    @Test
    void unTirRetireLesDegatsEtUneMunition() {
        CombattantBase tireur = combattant(1, 4, 4, 20, 5);
        CombattantBase cible = combattant(2, 4, 6, 20, 0);
        assertTrue(demarrer(tireur, cible).jouer(new Tirer(true)));
        assertEquals(20 - DEGATS, cible.energie());
        assertEquals(4, tireur.tirs());
    }

    @Test
    void unTirSansMunitionEstRefuse() {
        CombattantBase tireur = combattant(1, 4, 4, 20, 0);
        CombattantBase cible = combattant(2, 4, 6, 20, 0);
        assertFalse(demarrer(tireur, cible).jouer(new Tirer(true)));
        assertEquals(20, cible.energie());
    }

    @Test
    void unMurProtegeLaCible() {
        grille.placerMur(new Position(4, 5));
        CombattantBase tireur = combattant(1, 4, 4, 20, 5);
        CombattantBase cible = combattant(2, 4, 6, 20, 0);
        assertTrue(demarrer(tireur, cible).jouer(new Tirer(true)));
        assertEquals(20, cible.energie());
        assertEquals(4, tireur.tirs());
    }

    @Test
    void uneCibleAPorteeExacteNEstPasTouchee() {
        CombattantBase tireur = combattant(1, 4, 4, 20, 5);
        CombattantBase cible = combattant(2, 4, 4 + ConfigurationJeu.PORTEE_TIR_DEFAUT, 20, 0);
        demarrer(tireur, cible).jouer(new Tirer(true));
        assertEquals(20, cible.energie());
    }

    @Test
    void unTirPeutEliminerEtTerminerLaPartie() {
        CombattantBase tireur = combattant(1, 4, 4, 20, 5);
        CombattantBase cible = combattant(2, 2, 4, DEGATS, 0);
        Partie partie = demarrer(tireur, cible);
        partie.jouer(new Tirer(false));
        assertFalse(cible.estVivant());
        assertTrue(partie.estTerminee());
        assertEquals(tireur.identifiant(), partie.vainqueur().orElseThrow().identifiant());
    }
}