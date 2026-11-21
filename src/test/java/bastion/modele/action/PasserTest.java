package bastion.modele.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link Passer}.
 */
class PasserTest {

    /** Faux combattant pour les tests. */
    private record CombattantTest(int identifiant, String nom) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public Position position() { return new Position(0, 0); }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 0; }
        @Override public int bombes() { return 0; }
        @Override public int tirs() { return 0; }
    }

    /**
     * Faux moteur qui note les opérations qu'on lui demande (un « espion »).
     * Toute opération autre que passer() fait échouer le test.
     */
    private static final class ContexteEspion implements ContexteAction {
        private final List<String> appels = new ArrayList<>();
        private EtatCombattant dernierActeur;

        @Override
        public void passer(EtatCombattant acteur) {
            appels.add("passer");
            dernierActeur = acteur;
        }

        @Override
        public void deplacer(EtatCombattant acteur, Direction direction) {
            appels.add("deplacer");
        }

        @Override
        public void poserEngin(EtatCombattant acteur, Position cible, boolean estBombe, boolean visiblePourTous) {
            appels.add("poserEngin");
        }

        @Override
        public void tirer(EtatCombattant acteur, boolean horizontal) {
            appels.add("tirer");
        }

        @Override
        public void activerBouclier(EtatCombattant acteur) {
            appels.add("activerBouclier");
        }

        // Partie lecture du plateau
        @Override public int nombreLignes() { return 5; }
        @Override public int nombreColonnes() { return 5; }
        @Override public boolean estMur(Position position) { return false; }
        @Override public boolean aPastille(Position position) { return false; }
        @Override public List<EtatCombattant> combattants() { return List.of(); }
        @Override public Optional<EtatCombattant> combattantEn(Position position) { return Optional.empty(); }
        @Override public List<EtatEngin> engins() { return List.of(); }
        @Override public int numeroTour() { return 1; }
        @Override public Optional<EtatCombattant> combattantCourant() { return Optional.empty(); }
        @Override public boolean estTerminee() { return false; }
        @Override public Optional<EtatCombattant> vainqueur() { return Optional.empty(); }
        @Override public void ajouterEcouteur(EcouteurPartie ecouteur) { }
        @Override public void retirerEcouteur(EcouteurPartie ecouteur) { }
    }

    private final CombattantTest ada = new CombattantTest(1, "Ada");
    private final Action passer = new Passer();

    @Test
    void passerEstToujoursPermis() {
        assertTrue(passer.estPermise(new ContexteEspion(), ada));
    }

    @Test
    void executerDemandeAuMoteurDePasserEtRienDAutre() {
        ContexteEspion moteur = new ContexteEspion();
        passer.executer(moteur, ada);
        assertEquals(List.of("passer"), moteur.appels);
        assertSame(ada, moteur.dernierActeur);
    }

    @Test
    void laDescriptionDitQueLeCombattantAttend() {
        assertEquals("attend", passer.decrire());
    }
}
