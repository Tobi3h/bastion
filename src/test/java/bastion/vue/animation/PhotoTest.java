package bastion.vue.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.List;
import org.junit.jupiter.api.Test;

/** La photo retient qui a posé chaque engin, pour l'afficher dans sa couleur. */
class PhotoTest {

    @Test
    void laPhotoRetientLePoseurEtLaVisibiliteDeChaqueEngin() {
        Partie partie = new Partie(new Grille(5, 5), List.of(
                new CombattantBase(1, "Ada", new Position(2, 2), 100, 2, 2, 5),
                new CombattantBase(2, "Bob", new Position(4, 4), 100, 2, 2, 5)), new OrdreFixe(), 10);
        partie.demarrer();
        partie.jouer(new PoserEngin(new Position(1, 1), false, true));

        Photo.PhotoEngin engin = Photo.de(partie).engins().get(0);

        assertEquals(1, engin.proprietaire());
        assertTrue(engin.visiblePourTous());
    }
}
