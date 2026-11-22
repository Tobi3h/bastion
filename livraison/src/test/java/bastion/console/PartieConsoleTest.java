package bastion.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.Main;
import bastion.config.ConfigurationJeu;
import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.match.Pilote;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Le mode console (US23) : la même partie et les mêmes robots que la fenêtre, une autre vue.
 * Preuve que le modèle ne dépend pas de Swing.
 */
class PartieConsoleTest {

    private static ByteArrayInputStream entree(String script) {
        return new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
    }

    // ----- partie entre robots -----

    @Test
    void lesRobotsDuJeuSeBattentJusquALaFin() {
        Match match = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 7);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        new PartieConsole(match, null, entree("s\nt\nf\n"), new PrintStream(sortie, true, StandardCharsets.UTF_8))
                .lancer();

        String texte = sortie.toString(StandardCharsets.UTF_8);
        assertTrue(match.estTerminee());
        assertTrue(texte.contains("tire"), "les robots tirent");
        assertTrue(texte.contains("Fin de partie"));
    }

    @Test
    void qArreteLaPartie() {
        Match match = Main.creerMatch(ConfigurationJeu.creerParDefaut(), 7);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        new PartieConsole(match, null, entree("q\n"), new PrintStream(sortie, true, StandardCharsets.UTF_8)).lancer();

        assertFalse(match.estTerminee());
        assertTrue(sortie.toString(StandardCharsets.UTF_8).contains("Partie interrompue"));
    }

    // ----- joueur humain -----

    private static Match matchAvecHumain(HumanPilot humain) {
        Partie partie = new Partie(new Grille(5, 5), List.of(
                new CombattantBase(1, "Atlas", new Position(0, 0), 20, 2, 2, 5),
                new CombattantBase(2, "Lyra", new Position(4, 4), 20, 2, 2, 5)), new OrdreFixe(), 20);
        Pilote robotQuiAttend = (vue, moi) -> Optional.of(new Passer());
        Match match = new Match(partie, Map.of(1, humain, 2, robotQuiAttend));
        partie.demarrer();
        return match;
    }

    @Test
    void lHumainJoueAuClavierEtLesRobotsEnchainent() {
        HumanPilot humain = new HumanPilot();
        Match match = matchAvecHumain(humain);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        new PartieConsole(match, humain, entree("droite\nq\n"), new PrintStream(sortie, true, StandardCharsets.UTF_8))
                .lancer();

        assertEquals(new Position(0, 1), match.plateau().combattants().get(0).position());
        assertTrue(sortie.toString(StandardCharsets.UTF_8).contains("Lyra attend"), "le robot a joué ensuite");
    }

    @Test
    void uneCommandeIncompriseOuInterditeEstRefusee() {
        HumanPilot humain = new HumanPilot();
        Match match = matchAvecHumain(humain);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        new PartieConsole(match, humain, entree("danser\nhaut\nq\n"), new PrintStream(sortie, true,
                StandardCharsets.UTF_8)).lancer();

        String texte = sortie.toString(StandardCharsets.UTF_8);
        assertTrue(texte.contains("Commande inconnue"));
        assertTrue(texte.contains("Coup impossible"), "haut sort de la grille");
        assertEquals(new Position(0, 0), match.plateau().combattants().get(0).position());
    }

    // ----- lecture des commandes -----

    @Test
    void lesCommandesDeviennentDesCoups() {
        assertEquals(new Deplacer(Direction.HAUT).decrire(), PartieConsole.lireCoup("haut").orElseThrow().decrire());
        assertTrue(((Tirer) PartieConsole.lireCoup("tir h").orElseThrow()).estHorizontal());
        assertTrue(PartieConsole.lireCoup("bouclier").orElseThrow() instanceof ActiverBouclier);
        assertTrue(PartieConsole.lireCoup("passer").orElseThrow() instanceof Passer);
    }

    @Test
    void uneMineEstCacheeParDefautEtVisibleSiOnLeDemande() {
        PoserEngin cachee = (PoserEngin) PartieConsole.lireCoup("mine C4").orElseThrow();
        PoserEngin visible = (PoserEngin) PartieConsole.lireCoup("bombe c4 visible").orElseThrow();

        assertEquals(new Position(3, 2), cachee.cible());
        assertFalse(cachee.estVisiblePourTous());
        assertTrue(visible.estBombe());
        assertTrue(visible.estVisiblePourTous());
    }

    @Test
    void uneCommandeMalEcriteNeDonneAucunCoup() {
        assertTrue(PartieConsole.lireCoup("danser").isEmpty());
        assertTrue(PartieConsole.lireCoup("tir").isEmpty());
        assertTrue(PartieConsole.lireCoup("mine").isEmpty());
    }
}
