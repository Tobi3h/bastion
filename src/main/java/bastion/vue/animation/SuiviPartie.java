package bastion.vue.animation;

import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pont entre le modèle et les composants graphiques d'une fenêtre.
 *
 * <p>Il s'abonne une seule fois au plateau (Observer). À chaque événement, il photographie le plateau,
 * compare avec la photo précédente et prévient les composants (dessin, tableau, journal) avec
 * l'événement et la liste des effets à jouer. Ainsi, tous les composants d'une fenêtre voient la même
 * chose, et jamais plus que ce que leur plateau montre (important pour la vue d'un joueur).
 */
public final class SuiviPartie implements EcouteurPartie {

    /** Composant qui veut être prévenu des changements. */
    @FunctionalInterface
    public interface Observateur {
        /**
         * Appelé après chaque événement de la partie.
         *
         * @param evenement l'événement reçu
         * @param effets    les effets visuels déduits (peut être vide)
         */
        void changement(Evenement evenement, List<Effet> effets);
    }

    private final Plateau plateau;
    private final List<Observateur> observateurs = new ArrayList<>();
    private Photo derniere;
    private int energieMax = 1;
    private boolean connecte;

    /**
     * Crée un suivi (il faut ensuite appeler {@link #connecter()}).
     *
     * @param plateau le plateau à suivre
     * @throws NullPointerException si le plateau est nul
     */
    public SuiviPartie(Plateau plateau) {
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        this.derniere = Photo.de(plateau);
        this.energieMax = derniere.energieMaximale();
    }

    /**
     * Le plateau suivi.
     *
     * @return le plateau
     */
    public Plateau plateau() {
        return plateau;
    }

    /**
     * La dernière photo prise.
     *
     * @return la photo la plus récente
     */
    public Photo photo() {
        return derniere;
    }

    /**
     * Plus grande énergie vue jusqu'ici (sert à graduer les barres d'énergie).
     *
     * @return l'énergie maximale, au moins 1
     */
    public int energieMax() {
        return energieMax;
    }

    /**
     * Ajoute un composant à prévenir.
     *
     * @param observateur le composant
     * @throws NullPointerException si l'observateur est nul
     */
    public void abonner(Observateur observateur) {
        observateurs.add(Objects.requireNonNull(observateur, "observateur"));
    }

    /** S'abonne au plateau (sans effet si c'est déjà fait). */
    public void connecter() {
        if (!connecte) {
            derniere = Photo.de(plateau);
            energieMax = Math.max(energieMax, derniere.energieMaximale());
            plateau.ajouterEcouteur(this);
            connecte = true;
        }
    }

    /** Se désabonne du plateau (sans effet si ce n'est pas connecté). */
    public void deconnecter() {
        if (connecte) {
            plateau.retirerEcouteur(this);
            connecte = false;
        }
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        Photo nouvelle = Photo.de(plateau);
        List<Effet> effets = DetecteurEffets.comparer(derniere, nouvelle);
        derniere = nouvelle;
        energieMax = Math.max(energieMax, nouvelle.energieMaximale());
        for (Observateur o : List.copyOf(observateurs)) {
            o.changement(evenement, effets);
        }
    }
}
