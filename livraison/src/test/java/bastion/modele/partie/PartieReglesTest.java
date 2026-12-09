package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.ProfilCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.AttaqueBloquee;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests des règles ajoutées : armure, coût des armes, réactions en chaîne, partie bloquée. */
class PartieReglesTest {

    private static final int TOURS_MAX = 20;
    private static final int ENERGIE = 200;

    private static Partie demarrer(ConfigurationJeu config, CombattantBase... combattants) {
        Partie partie = new Partie(new Grille(9, 9), List.of(combattants), new OrdreFixe(), TOURS_MAX, config);
        partie.demarrer();
        return partie;
    }

    @Test
    void lArmureReduitLesDegatsMaisJamaisAZero() {
        assertEquals(14, Partie.degatsApresArmure(18, 25));
        assertEquals(18, Partie.degatsApresArmure(18, 0));
        assertEquals(1, Partie.degatsApresArmure(1, 90));
        assertEquals(0, Partie.degatsApresArmure(0, 25));
    }

    @Test
    void unTirCouteDeLEnergieEtLArmureProtegeLaCible() {
        CombattantBase tireur = new CombattantBase(1, "tireur", new Position(4, 2), ENERGIE, 0, 0, 3);
        CombattantBase blinde = new CombattantBase(2, "blindé", new Position(4, 4),
                new ProfilCombattant("Colosse", ENERGIE, 0, 0, 0, 4, 25));
        ConfigurationJeu config = ConfigurationJeu.creerParDefaut();
        Partie partie = demarrer(config, tireur, blinde);

        assertTrue(partie.jouer(new Tirer(true)));

        assertEquals(ENERGIE - config.getCoutTir(), tireur.energie());
        assertEquals(ENERGIE - Partie.degatsApresArmure(config.getDegatsTir(), 25), blinde.energie());
    }

    @Test
    void laPorteeDuTypeRemplaceCelleDeLaConfiguration() {
        CombattantBase tireur = new CombattantBase(1, "tireur", new Position(4, 0),
                new ProfilCombattant("Tireur d'élite", ENERGIE, 0, 0, 3, 8, 0));
        CombattantBase cible = new CombattantBase(2, "cible", new Position(4, 7), ENERGIE, 0, 0, 0);
        Partie partie = demarrer(ConfigurationJeu.creerParDefaut(), tireur, cible);

        assertEquals(8, partie.porteeDe(tireur));
        partie.jouer(new Tirer(true));

        assertEquals(ENERGIE - ConfigurationJeu.DEGATS_TIR_DEFAUT, cible.energie());
    }

    @Test
    void poserUnEnginCouteDeLEnergie() {
        CombattantBase poseur = new CombattantBase(1, "poseur", new Position(4, 4), ENERGIE, 1, 0, 0);
        CombattantBase autre = new CombattantBase(2, "autre", new Position(0, 0), ENERGIE, 0, 0, 0);
        Partie partie = demarrer(ConfigurationJeu.creerParDefaut(), poseur, autre);

        partie.jouer(new PoserEngin(new Position(4, 5), false, true));

        assertEquals(ENERGIE - ConfigurationJeu.COUT_POSE_DEFAUT, poseur.energie());
    }

    @Test
    void uneBombeFaitSauterLaMineVoisineEnChaine() {
        assertEquals(0, enginsRestantsApresLaBombe(ConfigurationJeu.creerParDefaut()));
    }

    @Test
    void sansReactionEnChaineLaMineVoisineReste() {
        assertEquals(1, enginsRestantsApresLaBombe(ConfigurationJeu.creerParDefaut().avecExplosions(false, false)));
    }

    /** Une mine en (3, 3), puis une bombe juste à côté en (3, 4) : combien d'engins restent après la bombe ? */
    private static int enginsRestantsApresLaBombe(ConfigurationJeu config) {
        CombattantBase poseur = new CombattantBase(1, "poseur", new Position(4, 4), ENERGIE, 1, 1, 0);
        CombattantBase autre = new CombattantBase(2, "autre", new Position(8, 8), ENERGIE, 0, 0, 1);
        Partie partie = demarrer(config, poseur, autre);
        partie.jouer(new PoserEngin(new Position(3, 3), false, true));
        partie.jouer(new Passer());
        partie.jouer(new PoserEngin(new Position(3, 4), true, true));
        while (!partie.estTerminee() && partie.engins().stream().anyMatch(EtatEngin::estBombe)) {
            partie.jouer(new Passer());
        }
        return partie.engins().size();
    }

    @Test
    void sansMunitionsNiBombesLaPartieSeTermineALEnergie() {
        CombattantBase fort = new CombattantBase(1, "fort", new Position(0, 0), ENERGIE, 0, 0, 0);
        CombattantBase faible = new CombattantBase(2, "faible", new Position(8, 8), ENERGIE / 2, 0, 0, 0);
        Partie partie = demarrer(ConfigurationJeu.creerParDefaut(), fort, faible);

        partie.jouer(new Passer());
        assertFalse(partie.estTerminee());
        partie.jouer(new Passer());

        assertTrue(partie.estTerminee());
        assertEquals(1, partie.numeroTour());
        assertEquals(fort.identifiant(), partie.vainqueur().orElseThrow().identifiant());
    }

    @Test
    void unBouclierQuiArreteUnTirLAnnonce() {
        CombattantBase protege = new CombattantBase(1, "protégé", new Position(4, 4), ENERGIE, 0, 0, 0);
        CombattantBase tireur = new CombattantBase(2, "tireur", new Position(4, 2), ENERGIE, 0, 0, 3);
        Partie partie = demarrer(ConfigurationJeu.creerParDefaut(), protege, tireur);
        List<Evenement> evenements = new ArrayList<>();
        partie.ajouterEcouteur(evenements::add);

        partie.jouer(new ActiverBouclier());
        partie.jouer(new Tirer(true));

        assertTrue(evenements.stream().anyMatch(e -> e instanceof AttaqueBloquee b
                && b.combattant().identifiant() == protege.identifiant()));
        assertEquals(ENERGIE - ConfigurationJeu.COUT_BOUCLIER_DEFAUT, protege.energie());
    }

    @Test
    void lOrdreDuTourEstPublic() {
        CombattantBase a = new CombattantBase(1, "a", new Position(0, 0), ENERGIE, 0, 0, 1);
        CombattantBase b = new CombattantBase(2, "b", new Position(8, 8), ENERGIE, 0, 0, 1);
        Partie partie = demarrer(ConfigurationJeu.creerParDefaut(), a, b);

        assertEquals(List.of(1, 2), partie.ordreDuTour().stream().map(c -> c.identifiant()).toList());
        assertEquals(partie.ordreDuTour(), new ProxyPlateauJoueur(partie, 2).ordreDuTour());
    }
}
