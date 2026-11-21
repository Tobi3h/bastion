package bastion.console;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Le rendu texte de la grille : murs, pastilles, combattants et engins. */
class RenduGrilleTexteTest {

    private Partie partie;

    @BeforeEach
    void preparer() {
        Grille grille = new Grille(5, 5);
        grille.placerMur(new Position(1, 1));
        grille.ajouterPastille(new Position(2, 2), 10);
        partie = new Partie(grille, List.of(
                new CombattantBase(1, "Atlas", new Position(0, 0), 20, 2, 2, 5),
                new CombattantBase(2, "Lyra", new Position(4, 4), 20, 2, 2, 5)), new OrdreFixe(), 20);
        partie.demarrer();
    }

    @Test
    void laGrilleMontreMursPastillesEtCombattants() {
        String rendu = RenduGrilleTexte.afficher(partie);

        assertTrue(rendu.contains("A B C D E"));
        assertTrue(rendu.contains("#"));
        assertTrue(rendu.contains("+"));
        assertTrue(rendu.contains("Atlas"));
        assertTrue(rendu.contains("20 PE"));
    }

    @Test
    void uneMineCacheeEstEnMinusculeEtUneBombeVisibleEnMajuscule() {
        partie.jouer(new PoserEngin(new Position(0, 1), false, false));   // Atlas : mine cachée en B1
        partie.jouer(new PoserEngin(new Position(3, 4), true, true));     // Lyra : bombe visible en E4

        String rendu = RenduGrilleTexte.afficher(partie);

        assertTrue(rendu.contains(" 1 1 m"), rendu);
        assertTrue(rendu.contains(" 4 . . . . B"), rendu);
    }

    @Test
    void laVueDUnJoueurNeMontrePasLaMineCacheeDUnAutre() {
        partie.jouer(new PoserEngin(new Position(0, 1), false, false));   // Atlas : mine cachée en B1

        String vueDeLyra = RenduGrilleTexte.afficher(new ProxyPlateauJoueur(partie, 2));

        assertFalse(vueDeLyra.contains(" 1 1 m"), vueDeLyra);
    }
}
