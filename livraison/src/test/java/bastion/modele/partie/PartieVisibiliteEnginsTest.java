package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Règle du sujet : « les bombes et les mines peuvent avoir deux types de visibilité : visible par
 * tous les combattants, ou visible seulement par le combattant qui l'a déposée ». Le proxy de chaque
 * joueur applique cette règle.
 */
class PartieVisibiliteEnginsTest {

    private Partie partie;
    private ProxyPlateauJoueur vueDuPoseur;
    private ProxyPlateauJoueur vueDeLAdversaire;

    @BeforeEach
    void preparer() {
        CombattantBase poseur = new CombattantBase(1, "Ada", new Position(2, 2), 100, 2, 2, 5);
        CombattantBase adversaire = new CombattantBase(2, "Bob", new Position(4, 4), 100, 2, 2, 5);
        partie = new Partie(new Grille(5, 5), List.of(poseur, adversaire), new OrdreFixe(), 10);
        partie.demarrer();
        vueDuPoseur = new ProxyPlateauJoueur(partie, 1);
        vueDeLAdversaire = new ProxyPlateauJoueur(partie, 2);
    }

    @Test
    void uneMineCacheeNEstVueQueParSonPoseur() {
        partie.jouer(new PoserEngin(new Position(1, 1), false, false));

        assertEquals(1, vueDuPoseur.engins().size());
        assertTrue(vueDeLAdversaire.engins().isEmpty());
    }

    @Test
    void uneMineVisibleEstVueParTous() {
        partie.jouer(new PoserEngin(new Position(1, 1), false, true));

        assertEquals(1, vueDeLAdversaire.engins().size());
    }

    @Test
    void uneBombeCacheeNEstVueQueParSonPoseur() {
        partie.jouer(new PoserEngin(new Position(1, 1), true, false));
        partie.jouer(new Passer());

        assertEquals(1, vueDuPoseur.engins().size());
        assertTrue(vueDeLAdversaire.engins().isEmpty());
    }

    @Test
    void uneBombeVisibleEstVueParTous() {
        partie.jouer(new PoserEngin(new Position(1, 1), true, true));
        partie.jouer(new Passer());

        assertEquals(1, vueDeLAdversaire.engins().size());
    }
}
