package bastion.vue.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests du suivi avec une vraie partie : les effets viennent bien des vrais changements. */
class SuiviPartieTest {

    private static Partie partie() {
        Grille grille = new Grille(5, 5);
        List<CombattantBase> combattants = List.of(
                new CombattantBase(1, "Alice", new Position(0, 0), 10, 2, 2, 3),
                new CombattantBase(2, "Bob", new Position(0, 2), 10, 2, 2, 3));
        return new Partie(grille, combattants, new OrdreFixe(), 10);
    }

    @Test
    void unVraiTirDonneLeTirEtLesDegats() {
        Partie partie = partie();
        SuiviPartie suivi = new SuiviPartie(partie);
        List<Effet> recus = new ArrayList<>();
        suivi.abonner((evenement, effets) -> recus.addAll(effets));
        suivi.connecter();
        partie.demarrer();

        partie.jouer(new Tirer(true));

        assertTrue(recus.stream().anyMatch(e -> e instanceof Effet.Tir t && t.cibles().size() == 1));
        assertTrue(recus.stream().anyMatch(e -> e instanceof Effet.Variation v && v.delta() < 0));
    }

    @Test
    void uneMineCacheeNeSeVoitQueChezSonProprietaire() {
        Partie partie = partie();
        SuiviPartie chezAlice = new SuiviPartie(new ProxyPlateauJoueur(partie, 1));
        SuiviPartie chezBob = new SuiviPartie(new ProxyPlateauJoueur(partie, 2));
        List<Effet> effetsAlice = new ArrayList<>();
        List<Effet> effetsBob = new ArrayList<>();
        chezAlice.abonner((evenement, effets) -> effetsAlice.addAll(effets));
        chezBob.abonner((evenement, effets) -> effetsBob.addAll(effets));
        chezAlice.connecter();
        chezBob.connecter();
        partie.demarrer();

        partie.jouer(new PoserEngin(new Position(1, 0), false, false));

        assertTrue(effetsAlice.stream().anyMatch(e -> e instanceof Effet.Pose));
        assertTrue(effetsBob.stream().noneMatch(e -> e instanceof Effet.Pose));
    }

    @Test
    void apresDeconnexionOnNeRecoitPlusRien() {
        Partie partie = partie();
        SuiviPartie suivi = new SuiviPartie(partie);
        int[] appels = {0};
        suivi.abonner((evenement, effets) -> appels[0]++);
        suivi.connecter();
        suivi.deconnecter();
        partie.demarrer();
        assertEquals(0, appels[0]);
    }

    @Test
    void leMaximumDEnergieDUnCombattantRetientLesPastillesAuDessusDeSonDepart() {
        CombattantBase bravo = new CombattantBase(2, "Bravo", new Position(0, 0), 19, 1, 1, 1);
        Partie partie = new Partie(new Grille(5, 5), List.of(bravo,
                new CombattantBase(3, "Charlie", new Position(4, 4), 17, 1, 1, 1)), new OrdreFixe(), 10);
        SuiviPartie suivi = new SuiviPartie(partie);
        assertEquals(19, suivi.energieMax(bravo), "au départ : son énergie de type");

        bravo.soignerEnergie(4);                  // une pastille : 23
        assertEquals(23, suivi.energieMax(bravo));
        bravo.retirerEnergie(5);                  // touché : 18 / 23
        assertEquals(23, suivi.energieMax(bravo), "le maximum atteint ne redescend pas");
    }
}
