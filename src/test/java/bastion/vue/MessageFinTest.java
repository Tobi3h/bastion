package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Passer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Le grand message de fin : le vainqueur pour l'arbitre, « Victoire ! » ou « Défaite » pour chaque joueur. */
class MessageFinTest {

    /** Un combattant ; avec 0 d'énergie, il est éliminé dès le début de la partie. */
    private static CombattantBase combattant(int id, String nom, int ligne, int energie) {
        CombattantBase c = new CombattantBase(id, nom, new Position(ligne, 0), Math.max(1, energie), 1, 1, 1);
        if (energie <= 0) {
            c.retirerEnergie(1);
        }
        return c;
    }

    /** Alpha gagne dès le départ : Bravo n'a plus d'énergie. */
    private static Partie partieGagneeParAlpha() {
        Partie p = new Partie(new Grille(5, 5), List.of(combattant(1, "Alpha", 0, 10), combattant(2, "Bravo", 4, 0)),
                new OrdreFixe(), 10);
        p.demarrer();
        return p;
    }

    @Test
    void pendantLaPartieLArbitreNAAucunMessage() {
        Partie p = new Partie(new Grille(5, 5), List.of(combattant(1, "Alpha", 0, 10), combattant(2, "Bravo", 4, 10)),
                new OrdreFixe(), 10);
        p.demarrer();

        assertTrue(MessageFin.pour(p).isEmpty());
    }

    @Test
    void lArbitreVoitLeVainqueur() {
        assertEquals("Victoire de Alpha", MessageFin.pour(partieGagneeParAlpha()).orElseThrow().titre());
    }

    @Test
    void leGagnantVoitVictoire() {
        MessageFin message = MessageFin.pour(new ProxyPlateauJoueur(partieGagneeParAlpha(), 1)).orElseThrow();

        assertEquals("Victoire !", message.titre());
    }

    @Test
    void lePerdantVoitDefaiteEtLeNomDuVainqueur() {
        MessageFin message = MessageFin.pour(new ProxyPlateauJoueur(partieGagneeParAlpha(), 2)).orElseThrow();

        assertEquals("Défaite", message.titre());
        assertEquals("Victoire de Alpha", message.sousTitre());
    }

    @Test
    void unJoueurEliminePendantLaPartieLeSait() {
        Partie p = new Partie(new Grille(5, 5), List.of(combattant(1, "Alpha", 0, 10), combattant(2, "Bravo", 2, 0),
                combattant(3, "Charlie", 4, 10)), new OrdreFixe(), 10);
        p.demarrer();

        assertEquals("Éliminé", MessageFin.pour(new ProxyPlateauJoueur(p, 2)).orElseThrow().titre());
        assertTrue(MessageFin.pour(new ProxyPlateauJoueur(p, 1)).isEmpty(), "Alpha joue encore");
    }

    @Test
    void uneEgaliteEstAnnonceeATous() {
        Partie p = new Partie(new Grille(5, 5), List.of(combattant(1, "Alpha", 0, 10), combattant(2, "Bravo", 4, 10)),
                new OrdreFixe(), 1);
        p.demarrer();
        p.jouer(new Passer());
        p.jouer(new Passer());

        assertEquals("Égalité", MessageFin.pour(p).orElseThrow().titre());
        assertEquals("Égalité", MessageFin.pour(new ProxyPlateauJoueur(p, 1)).orElseThrow().titre());
    }
}
