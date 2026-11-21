package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.MunitionsEpuisees;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Quand une arme est vide, la partie le dit : à la dernière munition, et quand on essaie quand même. */
class PartieMunitionsTest {

    private final CombattantBase alice = new CombattantBase(1, "Alice", new Position(0, 0), 20, 1, 1, 1);
    private final CombattantBase bob = new CombattantBase(2, "Bob", new Position(4, 4), 20, 1, 1, 1);
    private final Partie partie = new Partie(new Grille(5, 5), List.of(alice, bob), new OrdreFixe(), 10);

    private List<Evenement> ecouter(Plateau vue) {
        List<Evenement> recus = new ArrayList<>();
        vue.ajouterEcouteur(recus::add);
        return recus;
    }

    @Test
    void laDerniereMunitionDUneArmeEstAnnoncee() {
        List<Evenement> recus = ecouter(partie);
        partie.demarrer();

        partie.jouer(new Tirer(true));

        assertTrue(recus.contains(new MunitionsEpuisees(alice, "tirs")), recus.toString());
    }

    @Test
    void lesAutresJoueursNApprennentPasQuUneMineCacheeAEtePosee() {
        List<Evenement> vuParBob = ecouter(new ProxyPlateauJoueur(partie, 2));
        List<Evenement> vuParAlice = ecouter(new ProxyPlateauJoueur(partie, 1));
        partie.demarrer();

        partie.jouer(new PoserEngin(new Position(1, 1), false, false));     // sa seule mine, cachée

        assertTrue(vuParAlice.contains(new MunitionsEpuisees(alice, "mines")));
        assertTrue(vuParBob.stream().noneMatch(e -> e instanceof MunitionsEpuisees));
    }

    @Test
    void tirerSansMunitionDitPourquoiCEstImpossible() {
        List<Evenement> recus = ecouter(partie);
        partie.demarrer();
        partie.jouer(new Tirer(true));          // Alice tire sa seule munition
        partie.jouer(new Tirer(true));          // Bob aussi

        partie.jouer(new Tirer(false));         // Alice n'a plus rien

        ActionImpossible refus = recus.stream().filter(e -> e instanceof ActionImpossible)
                .map(e -> (ActionImpossible) e).reduce((a, b) -> b).orElseThrow();
        assertEquals("Alice n'a plus de tirs", refus.raison());
    }
}
