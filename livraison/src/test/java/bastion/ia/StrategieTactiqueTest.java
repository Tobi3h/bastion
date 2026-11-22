package bastion.ia;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bastion.modele.action.Action;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link StrategieTactique} : respecte le contrat général et privilégie le tir quand un
 * ennemi est dans sa ligne de mire.
 */
class StrategieTactiqueTest extends ContratStrategieRobot {

    @Override
    protected StrategieRobot creerStrategie() {
        return new StrategieTactique();
    }

    @Test
    void tireHorizontalementQuandUnEnnemiEstSurLaMemeLigne() {
        CombattantBase moi = new CombattantBase(1, "Tactique", new Position(2, 1), 10, 2, 2, 5);
        CombattantBase cible = new CombattantBase(2, "Cible", new Position(2, 3), 10, 2, 2, 5);
        Partie partie = new Partie(new Grille(5, 5), List.of(moi, cible), new OrdreFixe(), 10);
        partie.demarrer();

        Action choix = new StrategieTactique().choisirAction(new ProxyPlateauJoueur(partie, 1), moi, new Random(1));

        assertEquals(new Tirer(true).decrire(), choix.decrire());
    }

    @Test
    void tireVerticalementQuandUnEnnemiEstSurLaMemeColonne() {
        CombattantBase moi = new CombattantBase(1, "Tactique", new Position(1, 2), 10, 2, 2, 5);
        CombattantBase cible = new CombattantBase(2, "Cible", new Position(3, 2), 10, 2, 2, 5);
        Partie partie = new Partie(new Grille(5, 5), List.of(moi, cible), new OrdreFixe(), 10);
        partie.demarrer();

        Action choix = new StrategieTactique().choisirAction(new ProxyPlateauJoueur(partie, 1), moi, new Random(1));

        assertEquals(new Tirer(false).decrire(), choix.decrire());
    }
}