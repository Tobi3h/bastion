package bastion.modele.partie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.action.Action;
import bastion.modele.combattant.Combattant;
import bastion.modele.action.ContexteAction;
import bastion.modele.action.Passer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link Partie} : démarrage, tour par tour, combattant courant, actions.
 */
class PartieTest {

    /** Limite de tours assez grande pour ne jamais être atteinte, sauf dans les tests qui la visent. */
    private static final int TOURS_MAX = 100;

    /**
     * Faux combattant : on peut changer son énergie ou le « tuer » pour simuler ce que
     * feront les actions des autres stories (tir, bombe…).
     */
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

    /** Fausse action qui note qui l'a exécutée ; on choisit si elle est permise. */
    private static final class ActionTest implements Action {
        private final boolean permise;
        private final List<EtatCombattant> executeePar = new ArrayList<>();

        ActionTest(boolean permise) {
            this.permise = permise;
        }

        @Override public boolean estPermise(Plateau plateau, EtatCombattant acteur) { return permise; }
        @Override public void executer(ContexteAction contexte, EtatCombattant acteur) { executeePar.add(acteur); }
        @Override public String decrire() { return "action de test"; }
    }

    /** Ordre inverse (3, 2, 1) : sert à vérifier que la partie utilise bien la stratégie reçue. */
    private static final class OrdreInverse implements StrategieOrdre {
        @Override
        public <C extends EtatCombattant> List<C> ordonner(List<C> vivants) {
            List<C> ordre = new ArrayList<>(vivants);
            ordre.sort((a, b) -> Integer.compare(b.identifiant(), a.identifiant()));
            return ordre;
        }
    }

    private Grille grille;
    private CombattantTest ada;
    private CombattantTest bob;
    private CombattantTest cyd;
    private Partie partie;

    @BeforeEach
    void preparer() {
        grille = new Grille(5, 5);
        ada = new CombattantTest(1, "Ada", new Position(0, 0));
        bob = new CombattantTest(2, "Bob", new Position(0, 4));
        cyd = new CombattantTest(3, "Cyd", new Position(4, 4));
        // Donnés dans le désordre : c'est la stratégie qui range
        partie = new Partie(grille, List.of(cyd, ada, bob), new OrdreFixe(), TOURS_MAX);
    }

    // ----- création -----

    @Test
    void ilFautAuMoinsDeuxCombattants() {
        assertThrows(IllegalArgumentException.class, () -> new Partie(grille, List.of(ada), new OrdreFixe(), TOURS_MAX));
    }

    @Test
    void deuxCombattantsNePeuventPasAvoirLeMemeIdentifiant() {
        CombattantTest faussaire = new CombattantTest(1, "Faussaire", new Position(2, 2));

        assertThrows(IllegalArgumentException.class,
                () -> new Partie(grille, List.of(ada, faussaire), new OrdreFixe(), TOURS_MAX));
    }

    @Test
    void unCombattantNePeutPasCommencerSurUnMur() {
        grille.placerMur(new Position(2, 2));
        CombattantTest emmure = new CombattantTest(4, "Emmuré", new Position(2, 2));

        assertThrows(IllegalArgumentException.class, () -> new Partie(grille, List.of(ada, emmure), new OrdreFixe(), TOURS_MAX));
    }

    // ----- démarrage -----

    @Test
    void avantLeDemarragePersonneNeJoue() {
        assertEquals(0, partie.numeroTour());
        assertTrue(partie.combattantCourant().isEmpty());
        assertThrows(IllegalStateException.class, () -> partie.jouer(new Passer()));
    }

    @Test
    void auDemarrageCestLeTour1EtLePremierDeLOrdreJoue() {
        partie.demarrer();

        assertEquals(1, partie.numeroTour());
        assertEquals(Optional.of(ada), partie.combattantCourant());
    }

    @Test
    void onNePeutPasDemarrerDeuxFois() {
        partie.demarrer();

        assertThrows(IllegalStateException.class, () -> partie.demarrer());
    }

    // ----- tour par tour -----

    @Test
    void apresUnCoupCestAuSuivant() {
        partie.demarrer();

        partie.jouer(new Passer());

        assertEquals(Optional.of(bob), partie.combattantCourant());
        assertEquals(1, partie.numeroTour(), "toujours le même tour");
    }

    @Test
    void quandToutLeMondeAJoueOnPasseAuTourSuivant() {
        partie.demarrer();

        partie.jouer(new Passer()); // Ada
        partie.jouer(new Passer()); // Bob
        partie.jouer(new Passer()); // Cyd

        assertEquals(2, partie.numeroTour());
        assertEquals(Optional.of(ada), partie.combattantCourant());
    }

    @Test
    void unCombattantMortPendantLeTourEstSaute() {
        partie.demarrer();
        bob.tuer();

        partie.jouer(new Passer()); // Ada

        assertEquals(Optional.of(cyd), partie.combattantCourant(), "Bob est mort : on passe directement à Cyd");
    }

    @Test
    void unCombattantMortNeFaitPlusPartieDesToursSuivants() {
        partie.demarrer();
        partie.jouer(new Passer()); // Ada
        bob.tuer();
        partie.jouer(new Passer()); // Bob, mort ensuite pendant son propre tour
        partie.jouer(new Passer()); // Cyd

        // Tour 2 : seulement Ada et Cyd
        assertEquals(Optional.of(ada), partie.combattantCourant());
        partie.jouer(new Passer());
        assertEquals(Optional.of(cyd), partie.combattantCourant());
        partie.jouer(new Passer());
        assertEquals(3, partie.numeroTour());
    }

    @Test
    void laPartieUtiliseLaStrategieDOrdreRecue() {
        Partie partieInverse = new Partie(grille, List.of(ada, bob, cyd), new OrdreInverse(), TOURS_MAX);

        partieInverse.demarrer();

        assertEquals(Optional.of(cyd), partieInverse.combattantCourant());
    }

    // ----- actions (Command) -----

    @Test
    void uneActionPermiseEstExecuteeParLeCombattantCourant() {
        partie.demarrer();
        ActionTest action = new ActionTest(true);

        boolean executee = partie.jouer(action);

        assertTrue(executee);
        assertEquals(List.of(ada), action.executeePar);
    }

    @Test
    void uneActionInterditeNEstPasExecuteeMaisLeCombattantPerdSonTour() {
        partie.demarrer();
        ActionTest interdite = new ActionTest(false);

        boolean executee = partie.jouer(interdite);

        assertFalse(executee);
        assertTrue(interdite.executeePar.isEmpty());
        assertEquals(Optional.of(bob), partie.combattantCourant());
    }

    @Test
    void attendreEstGratuit() {
        partie.demarrer();
        int energieAvant = ada.energie();

        assertTrue(partie.jouer(new Passer()));

        assertEquals(energieAvant, ada.energie());
    }

    // ----- lecture du plateau -----

    @Test
    void lePlateauDonneLesInformationsDeLaGrille() {
        grille.placerMur(new Position(2, 2));
        grille.ajouterPastille(new Position(1, 1), 10);

        assertEquals(5, partie.nombreLignes());
        assertEquals(5, partie.nombreColonnes());
        assertTrue(partie.estMur(new Position(2, 2)));
        assertTrue(partie.estMur(new Position(-1, 0)), "hors grille = mur");
        assertTrue(partie.aPastille(new Position(1, 1)));
    }

    @Test
    void combattantEnTrouveUnCombattantVivantSurSaCase() {
        assertEquals(Optional.of(bob), partie.combattantEn(new Position(0, 4)));
        assertTrue(partie.combattantEn(new Position(2, 2)).isEmpty());

        bob.tuer();
        assertTrue(partie.combattantEn(new Position(0, 4)).isEmpty(), "un mort n'occupe plus sa case");
    }

    @Test
    void laListeDesCombattantsNePeutPasEtreModifieeDeLExterieur() {
        List<EtatCombattant> liste = partie.combattants();

        assertEquals(3, liste.size());
        assertThrows(UnsupportedOperationException.class, () -> liste.add(ada));
    }

    @Test
    void laPartieSeDonneElleMemeCommeMoteurAuxActions() {
        partie.demarrer();
        List<ContexteAction> contextesRecus = new ArrayList<>();
        Action espionne = new Action() {
            @Override public boolean estPermise(Plateau plateau, EtatCombattant acteur) { return true; }
            @Override public void executer(ContexteAction contexte, EtatCombattant acteur) {
                contextesRecus.add(contexte);
            }
            @Override public String decrire() { return "espionne"; }
        };

        partie.jouer(espionne);

        assertSame(partie, contextesRecus.get(0));
    }

    // ----- élimination (US10) -----

    @Test
    void unCombattantSansEnergieEstSauteDansLOrdre() {
        partie.demarrer();
        bob.fixerEnergie(0);

        partie.jouer(new Passer()); // Ada

        assertEquals(Optional.of(cyd), partie.combattantCourant(), "Bob n'a plus d'énergie : il est sauté");
    }

    @Test
    void uneEnergieNegativeElimineAussi() {
        partie.demarrer();
        bob.fixerEnergie(-3);

        partie.jouer(new Passer()); // Ada

        assertEquals(Optional.of(cyd), partie.combattantCourant());
    }

    @Test
    void unCombattantElimineNeRevientPasAuTourSuivant() {
        partie.demarrer();
        bob.fixerEnergie(0);

        partie.jouer(new Passer()); // Ada
        partie.jouer(new Passer()); // Cyd → fin du tour 1

        assertEquals(2, partie.numeroTour());
        assertEquals(Optional.of(ada), partie.combattantCourant());
        partie.jouer(new Passer());
        assertEquals(Optional.of(cyd), partie.combattantCourant(), "toujours sans Bob");
    }

    @Test
    void unCombattantElimineNOccupePlusSaCase() {
        bob.fixerEnergie(0);

        assertTrue(partie.combattantEn(new Position(0, 4)).isEmpty());
    }

    // ----- victoire (US10) -----

    @Test
    void laPartieNEstPasTermineeTantQuIlResteDesAdversaires() {
        partie.demarrer();
        partie.jouer(new Passer());

        assertFalse(partie.estTerminee());
        assertTrue(partie.vainqueur().isEmpty());
    }

    @Test
    void leDernierSurvivantGagne() {
        partie.demarrer();
        bob.fixerEnergie(0);
        cyd.fixerEnergie(0);

        partie.jouer(new Passer()); // Ada joue, puis la partie constate qu'elle est seule

        assertTrue(partie.estTerminee());
        assertEquals(Optional.of(ada), partie.vainqueur());
        assertTrue(partie.combattantCourant().isEmpty(), "plus personne ne joue");
    }

    @Test
    void siToutLeMondeEstElimineEnMemeTempsIlNYAPasDeVainqueur() {
        partie.demarrer();
        ada.fixerEnergie(0);
        bob.fixerEnergie(0);
        cyd.fixerEnergie(0);

        partie.jouer(new Passer());

        assertTrue(partie.estTerminee());
        assertTrue(partie.vainqueur().isEmpty());
    }

    @Test
    void onNePeutPlusJouerQuandLaPartieEstTerminee() {
        partie.demarrer();
        bob.fixerEnergie(0);
        cyd.fixerEnergie(0);
        partie.jouer(new Passer());

        assertThrows(IllegalStateException.class, () -> partie.jouer(new Passer()));
    }

    @Test
    void uneVictoireDesLeDemarrageSiUnSeulCombattantADeLEnergie() {
        bob.fixerEnergie(0);
        cyd.fixerEnergie(0);

        partie.demarrer();

        assertTrue(partie.estTerminee());
        assertEquals(Optional.of(ada), partie.vainqueur());
    }

    // ----- limite de tours (US10) -----

    @Test
    void laLimiteDeToursDoitEtreAuMoinsUn() {
        assertThrows(IllegalArgumentException.class,
                () -> new Partie(grille, List.of(ada, bob), new OrdreFixe(), 0));
    }

    @Test
    void avantLaLimiteLaPartieContinue() {
        Partie courte = new Partie(grille, List.of(ada, bob, cyd), new OrdreFixe(), 2);
        courte.demarrer();

        jouerUnTourComplet(courte);

        assertFalse(courte.estTerminee());
        assertEquals(2, courte.numeroTour());
    }

    @Test
    void aLaFinDuDernierTourLePlusDEnergieGagne() {
        Partie courte = new Partie(grille, List.of(ada, bob, cyd), new OrdreFixe(), 2);
        ada.fixerEnergie(10);
        bob.fixerEnergie(15);
        cyd.fixerEnergie(12);
        courte.demarrer();

        jouerUnTourComplet(courte);
        jouerUnTourComplet(courte);

        assertTrue(courte.estTerminee());
        assertEquals(Optional.of(bob), courte.vainqueur());
    }

    @Test
    void uneEgaliteDEnergieALaFinDonneUnMatchNul() {
        Partie courte = new Partie(grille, List.of(ada, bob, cyd), new OrdreFixe(), 1);
        ada.fixerEnergie(15);
        bob.fixerEnergie(15);
        cyd.fixerEnergie(12);
        courte.demarrer();

        jouerUnTourComplet(courte);

        assertTrue(courte.estTerminee());
        assertTrue(courte.vainqueur().isEmpty(), "Ada et Bob sont à égalité");
    }

    @Test
    void leDepartageNeCompteQueLesCombattantsEnJeu() {
        Partie courte = new Partie(grille, List.of(ada, bob, cyd), new OrdreFixe(), 1);
        ada.fixerEnergie(8);
        bob.fixerEnergie(50);
        cyd.fixerEnergie(12);
        courte.demarrer();
        bob.tuer(); // le plus riche est mort : il ne peut pas gagner

        jouerUnTourComplet(courte);

        assertEquals(Optional.of(cyd), courte.vainqueur());
    }

    /** Fait passer chaque combattant encore en jeu jusqu'à la fin du tour en cours. */
    private static void jouerUnTourComplet(Partie p) {
        int tour = p.numeroTour();
        while (!p.estTerminee() && p.numeroTour() == tour) {
            p.jouer(new Passer());
        }
    }
   
}
