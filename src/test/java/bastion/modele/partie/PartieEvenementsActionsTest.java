package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * US11 : la partie annonce aussi les tirs, les poses d'engins, les explosions et les dégâts. La
 * vue s'en sert pour animer ces actions, sans avoir à les deviner.
 */
class PartieEvenementsActionsTest {

    private static final ConfigurationJeu CONFIG = ConfigurationJeu.creerParDefaut();

    private final List<Evenement> recus = new ArrayList<>();
    private CombattantBase ada;
    private CombattantBase bob;
    private Partie partie;

    @BeforeEach
    void preparer() {
        Grille grille = new Grille(7, 7);
        grille.placerMur(new Position(3, 1));
        ada = new CombattantBase(1, "Ada", new Position(3, 3), 100, 2, 2, 5);
        bob = new CombattantBase(2, "Bob", new Position(3, 5), 100, 2, 2, 5);
        partie = new Partie(grille, List.of(ada, bob), new OrdreFixe(), 20, CONFIG);
        partie.ajouterEcouteur(recus::add);
        partie.demarrer();
        recus.clear();
    }

    private <E extends Evenement> List<E> recusDeType(Class<E> type) {
        return recus.stream().filter(type::isInstance).map(type::cast).toList();
    }

    @Test
    void unTirEstAnnonceAvecSesCasesEtSesCibles() {
        partie.jouer(new Tirer(true));

        TirEffectue tir = recusDeType(TirEffectue.class).get(0);
        assertEquals(ada, tir.tireur());
        assertEquals(List.of(bob), tir.touches());
        assertTrue(tir.trajectoire().contains(new Position(3, 5)));
        assertTrue(!tir.trajectoire().contains(new Position(3, 1)), "le mur arrête le tir");
    }

    @Test
    void lesDegatsDUnTirSontAnnonces() {
        partie.jouer(new Tirer(true));

        CombattantTouche touche = recusDeType(CombattantTouche.class).get(0);
        assertEquals(bob, touche.combattant());
        assertEquals(CONFIG.getDegatsTir(), touche.degats());
    }

    @Test
    void unEnginCacheNEstAnnonceQuASonPoseur() {
        List<Evenement> vusParAda = new ArrayList<>();
        List<Evenement> vusParBob = new ArrayList<>();
        new ProxyPlateauJoueur(partie, 1).ajouterEcouteur(vusParAda::add);
        new ProxyPlateauJoueur(partie, 2).ajouterEcouteur(vusParBob::add);

        partie.jouer(new PoserEngin(new Position(2, 3), false, false));

        assertTrue(vusParAda.stream().anyMatch(e -> e instanceof EnginPose));
        assertTrue(vusParBob.stream().noneMatch(e -> e instanceof EnginPose));
    }

    @Test
    void uneExplosionEstAnnonceeAvecSaZoneEtSesVictimes() {
        partie.jouer(new PoserEngin(new Position(3, 4), true, true));   // bombe entre Ada et Bob
        for (int coup = 0; coup < 2 * CONFIG.getDelaiBombe() + 2 && recusDeType(Explosion.class).isEmpty(); coup++) {
            partie.jouer(new Passer());
        }

        Explosion explosion = recusDeType(Explosion.class).get(0);
        assertEquals(new Position(3, 4), explosion.engin().position());
        assertEquals(9, explosion.zone().size());
        assertEquals(List.of(ada, bob), explosion.touches());
    }
}
