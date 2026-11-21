package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Action;
import bastion.modele.action.ContexteAction;
import bastion.modele.action.Passer;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.TourCommence;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests des événements émis par {@link Partie} (US11) : chaque changement prévient les écouteurs.
 */
class PartieEvenementsTest {

    private static final int TOURS_MAX = 100;

    /** Faux combattant dont on peut changer l'énergie ou qu'on peut « tuer ». */
    private static final class CombattantTest implements Combattant {
        private final int identifiant;
        private final String nom;
        private final Position position;
        private boolean vivant = true;
        private int energie = 10;

        CombattantTest(int identifiant, String nom, Position position) {
            this.identifiant = identifiant;
            this.nom = nom;
            this.position = position;
        }

        void tuer() {
            vivant = false;
        }

        void fixerEnergie(int valeur) {
            energie = valeur;
        }

        @Override public int identifiant() { return identifiant; }
        @Override public String nom() { return nom; }
        @Override public int energie() { return energie; }
        @Override public Position position() { return position; }
        @Override public boolean estVivant() { return vivant; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 0; }
        @Override public int bombes() { return 0; }
        @Override public int tirs() { return 0; }
        @Override public void retirerEnergie(int valeur) { energie -= valeur; }
        @Override public void consommerTir() { }
                @Override public void consommerMine() { }
        @Override public void consommerBombe() { }
        @Override public bastion.modele.combattant.ProfilCombattant profil() {
            return new bastion.modele.combattant.ProfilCombattant("Test", 10, 0, 0, 0);
        }
        @Override public void soignerEnergie(int valeur) { energie += valeur; }
        @Override public void deplacerVers(Position nouvellePosition) { }
        @Override public void activerBouclier() { }
        @Override public void desactiverBouclier() { }
    }

    /** Action toujours interdite. */
    private static final class ActionInterdite implements Action {
        @Override public boolean estPermise(Plateau plateau, EtatCombattant acteur) { return false; }
        @Override public void executer(ContexteAction contexte, EtatCombattant acteur) { }
        @Override public String decrire() { return "action interdite"; }
    }

    /** Écouteur qui note tous les événements reçus, dans l'ordre. */
    private static final class Journal implements EcouteurPartie {
        private final List<Evenement> recus = new ArrayList<>();

        @Override
        public void evenementSurvenu(Evenement evenement) {
            recus.add(evenement);
        }
    }

    private Grille grille;
    private CombattantTest ada;
    private CombattantTest bob;
    private CombattantTest cyd;
    private Partie partie;
    private Journal journal;

    @BeforeEach
    void preparer() {
        grille = new Grille(5, 5);
        ada = new CombattantTest(1, "Ada", new Position(0, 0));
        bob = new CombattantTest(2, "Bob", new Position(0, 4));
        cyd = new CombattantTest(3, "Cyd", new Position(4, 4));
        partie = new Partie(grille, List.of(ada, bob, cyd), new OrdreFixe(), TOURS_MAX);
        journal = new Journal();
        partie.ajouterEcouteur(journal);
    }

    // ----- déroulement -----

    @Test
    void leDemarrageAnnonceLaPartieLeTour1PuisLePremierJoueur() {
        partie.demarrer();

        assertEquals(List.of(new PartieCommencee(), new TourCommence(1), new TourDuCombattant(ada, 1)),
                journal.recus);
    }

    @Test
    void passerEstAnnoncePuisLeJoueurSuivant() {
        partie.demarrer();
        journal.recus.clear();

        partie.jouer(new Passer());

        assertEquals(List.of(new CombattantAPasse(ada), new TourDuCombattant(bob, 1)), journal.recus);
    }

    @Test
    void uneActionInterditeEstAnnonceeCommeImpossible() {
        partie.demarrer();
        journal.recus.clear();

        partie.jouer(new ActionInterdite());

        assertEquals(List.of(new ActionImpossible(ada, "action impossible : action interdite"),
                new TourDuCombattant(bob, 1)), journal.recus);
    }

    @Test
    void laFinDUnTourAnnonceLeTourSuivant() {
        partie.demarrer();
        partie.jouer(new Passer());
        partie.jouer(new Passer());
        journal.recus.clear();

        partie.jouer(new Passer()); // Cyd, dernier du tour 1

        assertEquals(List.of(new CombattantAPasse(cyd), new TourCommence(2), new TourDuCombattant(ada, 2)),
                journal.recus);
    }

    // ----- élimination et fin -----

    @Test
    void uneEliminationEstAnnonceeApresLAction() {
        partie.demarrer();
        journal.recus.clear();
        bob.fixerEnergie(0); // simule un tir d'Ada

        partie.jouer(new Passer());

        assertEquals(List.of(new CombattantAPasse(ada), new CombattantElimine(bob), new TourDuCombattant(cyd, 1)),
                journal.recus);
    }

    @Test
    void uneEliminationNEstAnnonceeQuUneFois() {
        partie.demarrer();
        bob.fixerEnergie(0);
        partie.jouer(new Passer());
        journal.recus.clear();

        partie.jouer(new Passer());
        partie.jouer(new Passer());

        assertTrue(journal.recus.stream().noneMatch(e -> e instanceof CombattantElimine));
    }

    @Test
    void laVictoireDuDernierSurvivantEstAnnoncee() {
        partie.demarrer();
        journal.recus.clear();
        bob.tuer();
        cyd.fixerEnergie(0);

        partie.jouer(new Passer());

        assertEquals(List.of(new CombattantAPasse(ada), new CombattantElimine(bob),
                new CombattantElimine(cyd), new PartieTerminee(ada, 1)), journal.recus);
    }

    @Test
    void laFinAuxPointsEstAnnonceeSansNouveauTour() {
        Partie courte = new Partie(grille, List.of(ada, bob), new OrdreFixe(), 1);
        Journal journalCourt = new Journal();
        courte.ajouterEcouteur(journalCourt);
        ada.fixerEnergie(15);
        courte.demarrer();
        courte.jouer(new Passer());
        journalCourt.recus.clear();

        courte.jouer(new Passer());

        assertEquals(List.of(new CombattantAPasse(bob), new PartieTerminee(ada, 1)),
                journalCourt.recus);
    }

    @Test
    void uneVictoireDesLeDemarrageEstAnnoncee() {
        bob.fixerEnergie(0);
        cyd.fixerEnergie(0);

        partie.demarrer();

        assertEquals(List.of(new PartieCommencee(), new CombattantElimine(bob), new CombattantElimine(cyd),
                new PartieTerminee(ada, 0)), journal.recus);
    }

    // ----- abonnement -----

    @Test
    void unEcouteurRetireNeRecoitPlusRien() {
        partie.retirerEcouteur(journal);

        partie.demarrer();

        assertTrue(journal.recus.isEmpty());
    }

    @Test
    void unEcouteurAjouteDeuxFoisNeRecoitChaqueEvenementQuUneFois() {
        partie.ajouterEcouteur(journal);

        partie.demarrer();

        assertEquals(3, journal.recus.size());
    }

    @Test
    void unEcouteurBrancheSurLeProxyDUnJoueurRecoitLesEvenementsDeLaPartie() {
        partie.retirerEcouteur(journal);
        ProxyPlateauJoueur vueDAda = new ProxyPlateauJoueur(partie, ada.identifiant());
        vueDAda.ajouterEcouteur(journal);

        partie.demarrer();

        assertEquals(List.of(new PartieCommencee(), new TourCommence(1), new TourDuCombattant(ada, 1)),
                journal.recus);
    }
}
