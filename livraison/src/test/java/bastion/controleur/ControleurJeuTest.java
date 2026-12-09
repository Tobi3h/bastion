package bastion.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.Main;
import bastion.config.ConfigurationJeu;
import bastion.config.JoueurConfigure;
import bastion.match.Match;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests du contrôleur de l'interface graphique (sans afficher les fenêtres). */
class ControleurJeuTest {

    private ControleurJeu controleur;

    private ControleurJeu demarrer(ConfigurationJeu config) {
        controleur = new ControleurJeu(Main::creerMatch);
        controleur.demarrer(config, 3L);
        return controleur;
    }

    @AfterEach
    void fermer() {
        if (controleur != null) {
            controleur.fenetresJoueurs().forEach(f -> f.fermer());
            controleur.principale().dispose();
        }
    }

    @Test
    void uneFenetreParJoueurEtLeBoutonSuivantFaitJouer() {
        demarrer(ConfigurationJeu.creerParDefaut());
        Match match = controleur.match();
        assertEquals(4, controleur.fenetresJoueurs().size());
        assertTrue(controleur.fenetresJoueurs().stream().noneMatch(f -> f.estHumaine()));
        int avant = match.plateau().combattantCourant().orElseThrow().identifiant();

        controleur.principale().commandes().suivant().doClick();

        assertTrue(match.plateau().combattantCourant().orElseThrow().identifiant() != avant);
        assertTrue(controleur.principale().journal().nombreLignes() > 0);
    }

    @Test
    void leBoutonTourTermineLeTourEnCours() {
        demarrer(ConfigurationJeu.creerParDefaut());
        controleur.principale().commandes().tour().doClick();
        assertEquals(2, controleur.match().plateau().numeroTour());
    }

    @Test
    void unHumainBloqueSuivantEtLAutoAttendSaDecision() {
        ConfigurationJeu config = ConfigurationJeu.creerParDefaut().avecJoueurs(List.of(
                new JoueurConfigure("Ada", "soldat", "humain"), new JoueurConfigure("Bot", "colosse", "chasseur")));
        demarrer(config);
        Match match = controleur.match();

        assertTrue(match.attendUnHumain());
        assertTrue(controleur.fenetresJoueurs().get(0).estHumaine());
        assertFalse(controleur.principale().commandes().suivant().isEnabled());
        assertTrue(controleur.principale().commandes().auto().isSelected(), "les robots jouent seuls");

        controleur.tic();

        assertTrue(match.attendUnHumain(), "le minuteur ne joue pas à la place de l'humain");
        assertTrue(controleur.principale().panneau().consigne().contains("Ada"));
    }

    @Test
    void laVitesseReglaLeDelaiDeLaLectureAutomatique() {
        demarrer(ConfigurationJeu.creerParDefaut());
        controleur.principale().commandes().vitesse().setValue(0);
        assertEquals(ControleurJeu.DELAI_LENT_MS, controleur.delai());
        controleur.principale().commandes().vitesse().setValue(100);
        assertEquals(ControleurJeu.DELAI_RAPIDE_MS, controleur.delai());
    }

    @Test
    void changerDePointDeVueMontreLeProxyDuJoueur() {
        demarrer(ConfigurationJeu.creerParDefaut());
        controleur.principale().bandeau().pointDeVue().setSelectedIndex(2);
        assertEquals(controleur.match().vueDe(2), controleur.principale().panneau().plateau());
    }
}
