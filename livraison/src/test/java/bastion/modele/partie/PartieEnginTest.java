package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests des mines et des bombes dans la partie : pose, visibilité, explosions, dégâts. */
class PartieEnginTest {

    private static final int TOURS_MAX = 10;
    private static final int ENERGIE = 20;

    private Grille grille;
    private CombattantBase poseur;

    @BeforeEach
    void preparer() {
        grille = new Grille(9, 9);
        poseur = new CombattantBase(1, "poseur", new Position(4, 4), ENERGIE, 2, 2, 0);
    }

    private static CombattantBase adversaire(int ligne, int colonne) {
        return new CombattantBase(2, "adversaire", new Position(ligne, colonne), ENERGIE, 0, 0, 0);
    }

    /** Démarre une partie où le poseur joue en premier. */
    private Partie demarrer(CombattantBase autre) {
        Partie partie = new Partie(grille, List.of(poseur, autre), new OrdreFixe(), TOURS_MAX,
                ConfigurationJeu.creerParDefaut());
        partie.demarrer();
        assertEquals(poseur.identifiant(), partie.combattantCourant().orElseThrow().identifiant());
        return partie;
    }

    @Test
    void poserUneMineConsommeUneMunitionEtCreeLEngin() {
        Partie partie = demarrer(adversaire(0, 0));
        assertTrue(partie.jouer(new PoserEngin(new Position(4, 5), false, true)));
        assertEquals(1, poseur.mines());
        List<EtatEngin> engins = partie.engins();
        assertEquals(1, engins.size());
        assertEquals(new Position(4, 5), engins.get(0).position());
        assertFalse(engins.get(0).estBombe());
    }

    @Test
    void unEnginCacheNEstVisibleQueParSonPoseur() {
        Partie partie = demarrer(adversaire(0, 0));
        partie.jouer(new PoserEngin(new Position(4, 5), false, false));
        EtatEngin engin = partie.engins().get(0);
        assertTrue(engin.estVisiblePar(poseur.identifiant()));
        assertFalse(engin.estVisiblePar(2));
    }

    @Test
    void onNePeutPoserQueSurUneCaseVoisineLibre() {
        grille.placerMur(new Position(3, 3));
        Partie partie = demarrer(adversaire(0, 0));
        assertFalse(partie.jouer(new PoserEngin(new Position(4, 7), false, true)));
        partie.jouer(new Passer());
        assertFalse(partie.jouer(new PoserEngin(new Position(3, 3), false, true)));
        assertEquals(2, poseur.mines());
    }

    @Test
    void onNePeutPasPoserSansMunition() {
        poseur = new CombattantBase(1, "poseur", new Position(4, 4), ENERGIE, 0, 0, 0);
        Partie partie = demarrer(adversaire(0, 0));
        assertFalse(partie.jouer(new PoserEngin(new Position(4, 5), true, true)));
        assertTrue(partie.engins().isEmpty());
    }

    @Test
    void uneMineExploseQuandOnMarcheDessus() {
        CombattantBase victime = adversaire(4, 6);
        Partie partie = demarrer(victime);
        partie.poserEngin(poseur, new Position(4, 6), false, true);
        partie.declencherEnginSous(victime);
        assertEquals(ENERGIE - ConfigurationJeu.DEGATS_MINE_DEFAUT, victime.energie());
        assertTrue(partie.engins().isEmpty());
    }

    @Test
    void uneBombeExploseApresSonDelaiSurLesHuitVoisines() {
        CombattantBase voisin = adversaire(4, 6);
        Partie partie = demarrer(voisin);
        assertTrue(partie.jouer(new PoserEngin(new Position(4, 5), true, true)));
        // Délai par défaut : 3 tours. Il faut finir les tours 1, 2 et 3.
        for (int i = 0; i < 4; i++) {
            partie.jouer(new Passer());
        }
        assertEquals(ENERGIE, voisin.energie());
        partie.jouer(new Passer());
        assertEquals(ENERGIE - ConfigurationJeu.DEGATS_BOMBE_DEFAUT, voisin.energie());
        assertEquals(ENERGIE - ConfigurationJeu.COUT_POSE_DEFAUT - ConfigurationJeu.DEGATS_BOMBE_DEFAUT, poseur.energie());
        assertTrue(partie.engins().isEmpty());
    }

    @Test
    void uneBombeLoinNeToucheAucunCombattant() {
        CombattantBase loin = adversaire(0, 0);
        Partie partie = demarrer(loin);
        partie.jouer(new PoserEngin(new Position(5, 5), true, true));
        for (int i = 0; i < 5; i++) {
            partie.jouer(new Passer());
        }
        assertEquals(ENERGIE, loin.energie());
        assertEquals(ENERGIE - ConfigurationJeu.COUT_POSE_DEFAUT - ConfigurationJeu.DEGATS_BOMBE_DEFAUT, poseur.energie());
    }
}