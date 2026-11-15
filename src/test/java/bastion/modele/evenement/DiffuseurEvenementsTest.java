
package bastion.modele.evenement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests du mécanisme Observer de US11.
 *
 * <p>Ces tests vérifient que le diffuseur prévient correctement les écouteurs
 * lorsqu'un événement survient dans la partie.
 */
class DiffuseurEvenementsTest {

    /**
     * Événement fictif utilisé uniquement pour les tests.
     *
     * @param nom description de l'événement
     */
    private record EvenementTest(String nom) implements Evenement {
    }

    /**
     * Écouteur de test qui simule une vue.
     *
     * <p>Il conserve les événements reçus et enregistre son nom
     * dans un journal pour vérifier l'ordre des notifications.
     */
    private static final class Enregistreur implements EcouteurPartie {

        private final List<Evenement> recus = new ArrayList<>();
        private final List<String> journal;
        private final String nom;

        /**
         * Construit un écouteur de test.
         *
         * @param nom nom de l'écouteur
         * @param journal journal partagé des notifications
         */
        Enregistreur(String nom, List<String> journal) {
            this.nom = nom;
            this.journal = journal;
        }

        /**
         * Enregistre l'événement reçu et affiche un message.
         *
         * @param evenement événement transmis par le diffuseur
         */
        @Override
        public void evenementSurvenu(Evenement evenement) {
            recus.add(evenement);
            journal.add(nom);
            System.out.println("Le modèle a changé !");
        }
    }

    private final List<String> journal = new ArrayList<>();
    private final DiffuseurEvenements diffuseur = new DiffuseurEvenements();

    /**
     * Vérifie qu'un écouteur inscrit reçoit l'événement transmis.
     */
    @Test
    void unEcouteurAbonneRecoitLEvenement() {
        Enregistreur vue = new Enregistreur("vue", journal);
        diffuseur.ajouter(vue);

        Evenement deplacement = new EvenementTest("déplacement");

        diffuseur.notifier(deplacement);

        assertEquals(List.of(deplacement), vue.recus);
    }

    /**
     * Vérifie que notifier ne provoque aucune erreur sans écouteur inscrit.
     */
    @Test
    void notifierSansEcouteurNeFaitRien() {
        diffuseur.notifier(new EvenementTest("tir"));

        assertEquals(0, diffuseur.nombreEcouteurs());
    }

    /**
     * Vérifie que tous les écouteurs sont prévenus dans leur ordre d'inscription.
     */
    @Test
    void tousLesEcouteursSontPrevenusDansLOrdreDAbonnement() {
        Enregistreur premier = new Enregistreur("premier", journal);
        Enregistreur deuxieme = new Enregistreur("deuxieme", journal);
        Enregistreur troisieme = new Enregistreur("troisieme", journal);

        diffuseur.ajouter(premier);
        diffuseur.ajouter(deuxieme);
        diffuseur.ajouter(troisieme);

        diffuseur.notifier(new EvenementTest("explosion"));

        assertEquals(List.of("premier", "deuxieme", "troisieme"), journal);
    }

    /**
     * Vérifie qu'un écouteur reçoit les événements dans leur ordre d'arrivée.
     */
    @Test
    void unEcouteurRecoitChaqueEvenementDansLOrdreOuIlsSurviennent() {
        Enregistreur vue = new Enregistreur("vue", journal);
        diffuseur.ajouter(vue);

        Evenement premier = new EvenementTest("premier");
        Evenement second = new EvenementTest("second");

        diffuseur.notifier(premier);
        diffuseur.notifier(second);

        assertEquals(List.of(premier, second), vue.recus);
    }

    /**
     * Vérifie qu'un écouteur désinscrit ne reçoit plus de notification.
     */
    @Test
    void unEcouteurDesabonneNeRecoitPlusRien() {
        Enregistreur vue = new Enregistreur("vue", journal);

        diffuseur.ajouter(vue);
        diffuseur.retirer(vue);
        diffuseur.notifier(new EvenementTest("tir"));

        assertTrue(vue.recus.isEmpty());
        assertEquals(0, diffuseur.nombreEcouteurs());
    }

    /**
     * Vérifie que retirer un écouteur ne désinscrit pas les autres.
     */
    @Test
    void desabonnerUnEcouteurNeToucheQuLui() {
        Enregistreur reste = new Enregistreur("reste", journal);
        Enregistreur part = new Enregistreur("part", journal);

        diffuseur.ajouter(reste);
        diffuseur.ajouter(part);

        diffuseur.retirer(part);
        diffuseur.notifier(new EvenementTest("tir"));

        assertEquals(List.of("reste"), journal);
    }

    /**
     * Vérifie qu'un même écouteur inscrit plusieurs fois ne reçoit
     * qu'une seule notification.
     */
    @Test
    void abonnerDeuxFoisLeMemeEcouteurNeLePrevientQuUneFois() {
        Enregistreur vue = new Enregistreur("vue", journal);

        diffuseur.ajouter(vue);
        diffuseur.ajouter(vue);
        diffuseur.notifier(new EvenementTest("tir"));

        assertEquals(1, vue.recus.size());
        assertEquals(1, diffuseur.nombreEcouteurs());
    }

    /**
     * Vérifie que retirer un écouteur absent ne perturbe pas les abonnements.
     */
    @Test
    void retirerUnEcouteurInconnuNeFaitRien() {
        Enregistreur abonne = new Enregistreur("abonne", journal);

        diffuseur.ajouter(abonne);
        diffuseur.retirer(new Enregistreur("inconnu", journal));

        assertEquals(1, diffuseur.nombreEcouteurs());
    }

    /**
     * Vérifie qu'un écouteur peut se désinscrire pendant une notification.
     */
    @Test
    void unEcouteurPeutSeDesabonnerPendantLaNotification() {
        List<Evenement> recus = new ArrayList<>();

        EcouteurPartie seDesabonne = new EcouteurPartie() {
            @Override
            public void evenementSurvenu(Evenement evenement) {
                recus.add(evenement);
                diffuseur.retirer(this);
            }
        };

        Enregistreur suivant = new Enregistreur("suivant", journal);

        diffuseur.ajouter(seDesabonne);
        diffuseur.ajouter(suivant);

        diffuseur.notifier(new EvenementTest("fin"));
        diffuseur.notifier(new EvenementTest("apres"));

        assertEquals(1, recus.size());
        assertEquals(2, suivant.recus.size());
    }

    /**
     * Vérifie qu'un écouteur retiré par un autre pendant la notification
     * ne reçoit pas l'événement en attente.
     */
    @Test
    void unEcouteurRetireParUnAutrePendantLaNotificationNEstPlusPrevenu() {
        Enregistreur victime = new Enregistreur("victime", journal);

        EcouteurPartie bourreau = evenement -> diffuseur.retirer(victime);

        diffuseur.ajouter(bourreau);
        diffuseur.ajouter(victime);

        diffuseur.notifier(new EvenementTest("tir"));

        assertTrue(victime.recus.isEmpty());
    }

    /**
     * Vérifie qu'un écouteur ajouté pendant une notification
     * ne reçoit que les événements suivants.
     */
    @Test
    void unEcouteurAjoutePendantLaNotificationRecoitSeulementLesSuivants() {
        Enregistreur nouveau = new Enregistreur("nouveau", journal);

        EcouteurPartie ajouteur = evenement -> diffuseur.ajouter(nouveau);

        diffuseur.ajouter(ajouteur);

        Evenement premier = new EvenementTest("premier");
        Evenement second = new EvenementTest("second");

        diffuseur.notifier(premier);
        diffuseur.notifier(second);

        assertEquals(List.of(second), nouveau.recus);
    }

    /**
     * Vérifie que le diffuseur refuse les arguments nuls.
     */
    @Test
    void lesArgumentsNulsSontRefuses() {
        assertThrows(
            NullPointerException.class,
            () -> diffuseur.ajouter(null)
        );

        assertThrows(
            NullPointerException.class,
            () -> diffuseur.retirer(null)
        );

        assertThrows(
            NullPointerException.class,
            () -> diffuseur.notifier(null)
        );
    }
}
