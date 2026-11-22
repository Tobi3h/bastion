package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Deplacer;
import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Déplacement et mines réunis : marcher sur une mine la fait exploser. */
class PartieDeplacementSurEnginTest {

    @Test
    void marcherSurUneMineCacheeLaFaitExploser() {
        ConfigurationJeu config = ConfigurationJeu.creerParDefaut();
        CombattantBase poseur = new CombattantBase(1, "Ada", new Position(1, 4), 100, 2, 2, 5);
        CombattantBase victime = new CombattantBase(2, "Bob", new Position(2, 2), 100, 2, 2, 5);
        Partie partie = new Partie(new Grille(5, 5), List.of(poseur, victime), new OrdreFixe(), 10, config);
        partie.demarrer();
        partie.jouer(new PoserEngin(new Position(2, 3), false, false));   // mine cachée à droite de Bob
        int avant = victime.energie();

        assertTrue(partie.jouer(new Deplacer(Direction.DROITE)));          // Bob marche dessus

        assertEquals(avant - config.getCoutDeplacement() - config.getDegatsMine(), victime.energie());
        assertTrue(partie.engins().isEmpty());
    }
}
