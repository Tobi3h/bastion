package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.DiffuseurEvenements;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import bastion.modele.plateau.Plateau;
import org.junit.jupiter.api.Test;

/**
 * Tests du proxy : chaque joueur n'a qu'une vue partielle de la partie (Proxy).
 *
 * <p>Scénario : le joueur 1 pose une mine cachée, le joueur 2 pose une bombe publique.
 * Le joueur 1 voit les deux engins, le joueur 2 ne voit que la bombe.
 */
class ProxyPlateauJoueurTest {

    private static final int JOUEUR_1 = 1;
    private static final int JOUEUR_2 = 2;
    private static final int JOUEUR_3 = 3;

    /** Engin de test, avec la règle de visibilité du sujet (public, ou caché sauf pour son propriétaire). */
    private record EnginTest(Position position, int identifiantProprietaire, boolean estBombe, boolean publique)
        implements EtatEngin {
        @Override
        public boolean estVisiblePar(int identifiantCombattant) {
            return publique || identifiantCombattant == identifiantProprietaire;
        }
    }

    /** Combattant de test. */
    private record CombattantTest(int identifiant, String nom, int energie, Position position, boolean estVivant,
                                  boolean aBouclier, int mines, int bombes, int tirs) implements EtatCombattant {
    }

    /** Événement de test : public, ou caché sauf pour le combattant qui l'a provoqué. */
    private record EvenementTest(String nom, int proprietaire, boolean publique) implements Evenement {
        @Override
        public boolean estVisiblePar(int identifiantCombattant) {
            return publique || identifiantCombattant == proprietaire;
        }
    }

    /** Vue de test : note tous les événements reçus. */
    private static final class Enregistreur implements EcouteurPartie {
        private final List<Evenement> recus = new ArrayList<>();

        @Override
        public void evenementSurvenu(Evenement evenement) {
            recus.add(evenement);
        }
    }

    /** Fausse partie réelle : renvoie des données fixes et gère ses propres écouteurs. */
    private static final class PlateauTest implements Plateau {
        private final DiffuseurEvenements diffuseur = new DiffuseurEvenements();
        private final List<EtatEngin> engins = new ArrayList<>();
        private final List<EtatCombattant> combattants = new ArrayList<>();

        @Override
        public int nombreLignes() {
            return 10;
        }

        @Override
        public int nombreColonnes() {
            return 12;
        }

        @Override
        public boolean estMur(Position position) {
            return position.equals(new Position(0, 0));
        }

        @Override
        public boolean aPastille(Position position) {
            return position.equals(new Position(2, 2));
        }

        @Override
        public List<EtatCombattant> combattants() {
            return combattants;
        }

        @Override
        public Optional<EtatCombattant> combattantEn(Position position) {
            return combattants.stream().filter(c -> c.position().equals(position)).findFirst();
        }

        @Override
        public List<EtatEngin> engins() {
            return engins;
        }

        @Override
        public int numeroTour() {
            return 7;
        }

        @Override
        public Optional<EtatCombattant> combattantCourant() {
            return combattants.stream().findFirst();
        }

        @Override
        public boolean estTerminee() {
            return false;
        }

        @Override
        public Optional<EtatCombattant> vainqueur() {
            return Optional.empty();
        }

        @Override
        public void ajouterEcouteur(EcouteurPartie ecouteur) {
            diffuseur.ajouter(ecouteur);
        }

        @Override
        public void retirerEcouteur(EcouteurPartie ecouteur) {
            diffuseur.retirer(ecouteur);
        }

        void publier(Evenement evenement) {
            diffuseur.notifier(evenement);
        }
    }

    private final PlateauTest reel = new PlateauTest();
    private final EtatEngin mineCachee = new EnginTest(new Position(3, 4), JOUEUR_1, false, false);
    private final EtatEngin bombePublique = new EnginTest(new Position(5, 5), JOUEUR_2, true, true);
    private final ProxyPlateauJoueur vueJoueur1 = new ProxyPlateauJoueur(reel, JOUEUR_1);
    private final ProxyPlateauJoueur vueJoueur2 = new ProxyPlateauJoueur(reel, JOUEUR_2);

    // ---------- Filtrage des engins ----------

    @Test
    void lePoseurVoitSonEnginCache() {
        reel.engins.add(mineCachee);

        assertEquals(List.of(mineCachee), vueJoueur1.engins());
    }

    @Test
    void unAutreJoueurNeVoitPasLEnginCache() {
        reel.engins.add(mineCachee);

        assertTrue(vueJoueur2.engins().isEmpty());
    }

    @Test
    void tousLesJoueursVoientUnEnginPublic() {
        reel.engins.add(bombePublique);

        assertEquals(List.of(bombePublique), vueJoueur1.engins());
        assertEquals(List.of(bombePublique), vueJoueur2.engins());
    }

    @Test
    void chaqueJoueurNeVoitQueSesEnginsEtLesEnginsPublics() {
        reel.engins.add(mineCachee);
        reel.engins.add(bombePublique);

        assertEquals(List.of(mineCachee, bombePublique), vueJoueur1.engins());
        assertEquals(List.of(bombePublique), vueJoueur2.engins());
        assertEquals(List.of(bombePublique), new ProxyPlateauJoueur(reel, JOUEUR_3).engins());
    }

    @Test
    void laVueSuitLesChangementsDeLaPartieSansCopie() {
        assertTrue(vueJoueur1.engins().isEmpty());

        reel.engins.add(mineCachee);

        assertEquals(List.of(mineCachee), vueJoueur1.engins());
    }

    @Test
    void modifierLaListeDesEnginsDuProxyNeToucheNiLaPartieNiLesEnginsCaches() {
        reel.engins.add(mineCachee);
        reel.engins.add(bombePublique);

        List<EtatEngin> vue = vueJoueur2.engins();

        assertThrows(UnsupportedOperationException.class, () -> vue.add(mineCachee));
        assertEquals(2, reel.engins.size());
    }

    // ---------- Délégation du reste du plateau ----------

    @Test
    void lesInformationsPubliquesSontDelegueesAuPlateauReel() {
        EtatCombattant combattant = new CombattantTest(JOUEUR_1, "Ada", 80, new Position(1, 1), true, false, 2, 2, 3);
        reel.combattants.add(combattant);

        assertEquals(10, vueJoueur2.nombreLignes());
        assertEquals(12, vueJoueur2.nombreColonnes());
        assertTrue(vueJoueur2.estMur(new Position(0, 0)));
        assertFalse(vueJoueur2.estMur(new Position(1, 1)));
        assertTrue(vueJoueur2.aPastille(new Position(2, 2)));
        assertEquals(7, vueJoueur2.numeroTour());
        assertFalse(vueJoueur2.estTerminee());
        assertEquals(Optional.empty(), vueJoueur2.vainqueur());
        assertEquals(List.of(combattant), vueJoueur2.combattants());
        assertEquals(Optional.of(combattant), vueJoueur2.combattantEn(new Position(1, 1)));
        assertEquals(Optional.empty(), vueJoueur2.combattantEn(new Position(9, 9)));
        assertEquals(Optional.of(combattant), vueJoueur2.combattantCourant());
    }

    @Test
    void leProxyConnaitLeJoueurDontIlDonneLePointDeVue() {
        assertEquals(JOUEUR_2, vueJoueur2.identifiantJoueur());
    }

    // ---------- Filtrage des événements ----------

    @Test
    void unEvenementPublicArriveChezTousLesJoueurs() {
        Enregistreur ecouteur1 = new Enregistreur();
        Enregistreur ecouteur2 = new Enregistreur();
        vueJoueur1.ajouterEcouteur(ecouteur1);
        vueJoueur2.ajouterEcouteur(ecouteur2);
        Evenement tir = new EvenementTest("tir", JOUEUR_1, true);

        reel.publier(tir);

        assertEquals(List.of(tir), ecouteur1.recus);
        assertEquals(List.of(tir), ecouteur2.recus);
    }

    @Test
    void unEvenementCacheNArriveQueChezSonProprietaire() {
        Enregistreur ecouteur1 = new Enregistreur();
        Enregistreur ecouteur2 = new Enregistreur();
        vueJoueur1.ajouterEcouteur(ecouteur1);
        vueJoueur2.ajouterEcouteur(ecouteur2);
        Evenement minePosee = new EvenementTest("mine posée en secret", JOUEUR_1, false);

        reel.publier(minePosee);

        assertEquals(List.of(minePosee), ecouteur1.recus);
        assertTrue(ecouteur2.recus.isEmpty(), "le joueur 2 ne doit pas apprendre l'existence de la mine");
    }

    @Test
    void leFiltrageGardeLOrdreDesEvenementsAutorises() {
        Enregistreur ecouteur2 = new Enregistreur();
        vueJoueur2.ajouterEcouteur(ecouteur2);
        Evenement premier = new EvenementTest("1", JOUEUR_1, true);
        Evenement cache = new EvenementTest("caché", JOUEUR_1, false);
        Evenement dernier = new EvenementTest("3", JOUEUR_1, true);

        reel.publier(premier);
        reel.publier(cache);
        reel.publier(dernier);

        assertEquals(List.of(premier, dernier), ecouteur2.recus);
    }

    @Test
    void plusieursEcouteursDUnMemeJoueurSontTousPrevenus() {
        Enregistreur fenetre = new Enregistreur();
        Enregistreur robot = new Enregistreur();
        vueJoueur1.ajouterEcouteur(fenetre);
        vueJoueur1.ajouterEcouteur(robot);
        Evenement evenement = new EvenementTest("tir", JOUEUR_2, true);

        reel.publier(evenement);

        assertEquals(List.of(evenement), fenetre.recus);
        assertEquals(List.of(evenement), robot.recus);
    }

    // ---------- Abonnements ----------

    @Test
    void unEcouteurNEstJamaisAbonneDirectementALaPartieReelle() {
        // S'il l'était, il recevrait aussi les événements cachés et le filtre ne servirait à rien.
        vueJoueur2.ajouterEcouteur(new Enregistreur());
        vueJoueur2.ajouterEcouteur(new Enregistreur());
        vueJoueur2.ajouterEcouteur(new Enregistreur());

        assertEquals(1, reel.diffuseur.nombreEcouteurs(), "seul le proxy écoute la partie réelle");
    }

    @Test
    void unEcouteurDesabonneNeRecoitPlusRien() {
        Enregistreur ecouteur = new Enregistreur();
        vueJoueur1.ajouterEcouteur(ecouteur);
        vueJoueur1.retirerEcouteur(ecouteur);

        reel.publier(new EvenementTest("tir", JOUEUR_1, true));

        assertTrue(ecouteur.recus.isEmpty());
    }

    @Test
    void leProxyQuitteLaPartieReelleQuandSonDernierEcouteurPart() {
        Enregistreur premier = new Enregistreur();
        Enregistreur second = new Enregistreur();
        vueJoueur1.ajouterEcouteur(premier);
        vueJoueur1.ajouterEcouteur(second);

        vueJoueur1.retirerEcouteur(premier);
        assertEquals(1, reel.diffuseur.nombreEcouteurs(), "il reste un écouteur : le proxy continue d'écouter");

        vueJoueur1.retirerEcouteur(second);
        assertEquals(0, reel.diffuseur.nombreEcouteurs(), "plus personne à prévenir : le proxy se désabonne");
    }

    @Test
    void leProxySAbonneDeNouveauSiUnEcouteurRevient() {
        Enregistreur ecouteur = new Enregistreur();
        vueJoueur1.ajouterEcouteur(ecouteur);
        vueJoueur1.retirerEcouteur(ecouteur);
        vueJoueur1.ajouterEcouteur(ecouteur);
        Evenement evenement = new EvenementTest("tir", JOUEUR_2, true);

        reel.publier(evenement);

        assertEquals(List.of(evenement), ecouteur.recus);
    }

    @Test
    void sansEcouteurLeProxyNEcoutePasLaPartieReelle() {
        assertEquals(0, reel.diffuseur.nombreEcouteurs());
    }

    @Test
    void retirerUnEcouteurInconnuNeCassePas() {
        vueJoueur1.retirerEcouteur(new Enregistreur());

        assertEquals(0, reel.diffuseur.nombreEcouteurs());
    }

    @Test
    void lesDeuxProxiesDeLaMemePartieSontIndependants() {
        Enregistreur ecouteur1 = new Enregistreur();
        Enregistreur ecouteur2 = new Enregistreur();
        vueJoueur1.ajouterEcouteur(ecouteur1);
        vueJoueur2.ajouterEcouteur(ecouteur2);

        vueJoueur1.retirerEcouteur(ecouteur1);
        Evenement evenement = new EvenementTest("tir", JOUEUR_1, true);
        reel.publier(evenement);

        assertTrue(ecouteur1.recus.isEmpty());
        assertEquals(List.of(evenement), ecouteur2.recus);
        assertEquals(1, reel.diffuseur.nombreEcouteurs());
    }

    @Test
    void lesArgumentsNulsSontRefuses() {
        assertThrows(NullPointerException.class, () -> new ProxyPlateauJoueur(null, JOUEUR_1));
        assertThrows(NullPointerException.class, () -> vueJoueur1.ajouterEcouteur(null));
        assertThrows(NullPointerException.class, () -> vueJoueur1.retirerEcouteur(null));
        assertEquals(0, reel.diffuseur.nombreEcouteurs(), "un abonnement refusé ne doit rien laisser derrière lui");
    }
}
