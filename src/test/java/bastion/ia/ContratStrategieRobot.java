package bastion.ia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Le contrat que toute {@link StrategieRobot} doit respecter.
 *
 * <p>Chaque stratégie a une classe de test qui hérite de celle-ci et fournit la stratégie à
 * tester : elle passe ainsi automatiquement toutes ces vérifications.
 */
abstract class ContratStrategieRobot {

    /** Faux combattant : le vrai arrivera avec US04. */
    private record CombattantTest(int identifiant, String nom, Position position) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 2; }
        @Override public int bombes() { return 2; }
        @Override public int tirs() { return 5; }
    }

    private Plateau vueDuRobot;
    private EtatCombattant moi;

    /**
     * La stratégie à vérifier.
     *
     * @return une nouvelle instance de la stratégie
     */
    protected abstract StrategieRobot creerStrategie();

    @BeforeEach
    void preparer() {
        moi = new CombattantTest(1, "Robot", new Position(2, 2));
        EtatCombattant adversaire = new CombattantTest(2, "Adversaire", new Position(4, 4));
        Partie partie = new Partie(new Grille(5, 5), List.of(moi, adversaire), new OrdreFixe(), 10);
        partie.demarrer();
        vueDuRobot = new ProxyPlateauJoueur(partie, moi.identifiant());
    }

    @Test
    void laStrategieChoisitToujoursUnCoup() {
        assertNotNull(creerStrategie().choisirAction(vueDuRobot, moi, new Random(1)));
    }

    @Test
    void leCoupChoisiEstPermis() {
        StrategieRobot strategie = creerStrategie();
        Random hasard = new Random(1);
        for (int essai = 0; essai < 50; essai++) {
            Action coup = strategie.choisirAction(vueDuRobot, moi, hasard);
            assertTrue(coup.estPermise(vueDuRobot, moi), "coup interdit choisi : " + coup.decrire());
        }
    }

    @Test
    void avecLaMemeGraineLaStrategieFaitLesMemesChoix() {
        Random hasard1 = new Random(42);
        Random hasard2 = new Random(42);
        StrategieRobot strategie1 = creerStrategie();
        StrategieRobot strategie2 = creerStrategie();
        for (int essai = 0; essai < 20; essai++) {
            assertEquals(strategie1.choisirAction(vueDuRobot, moi, hasard1).decrire(),
                    strategie2.choisirAction(vueDuRobot, moi, hasard2).decrire());
        }
    }
}
