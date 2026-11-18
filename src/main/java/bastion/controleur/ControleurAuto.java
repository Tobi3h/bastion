package bastion.controleur;

import java.util.Objects;
import javax.swing.Timer;

/**
 * Mode automatique (US22) : joue un coup à intervalle régulier avec un {@link Timer} Swing.
 *
 * <p>Le minuteur Swing s'exécute sur le fil de l'interface : pas de fil séparé à gérer, donc pas de
 * problème de concurrence. Le mode s'arrête tout seul à la fin de la partie.
 */
public final class ControleurAuto {

    /** Délai le plus court entre deux coups, en millisecondes. */
    public static final int DELAI_MIN_MS = 50;
    /** Délai le plus long entre deux coups, en millisecondes. */
    public static final int DELAI_MAX_MS = 2000;

    private final ControleurPartie controleur;
    private final Timer minuteur;
    private Runnable surChangement = () -> { };

    /**
     * Crée le mode automatique (arrêté au départ).
     *
     * @param controleur le contrôleur qui joue les coups
     * @param delaiMs    délai initial entre deux coups, ramené entre {@link #DELAI_MIN_MS} et
     *                   {@link #DELAI_MAX_MS}
     * @throws NullPointerException si le contrôleur est nul
     */
    public ControleurAuto(ControleurPartie controleur, int delaiMs) {
        this.controleur = Objects.requireNonNull(controleur, "Le contrôleur ne peut pas être nul");
        this.minuteur = new Timer(limiter(delaiMs), e -> tic());
    }

    private static int limiter(int delaiMs) {
        return Math.max(DELAI_MIN_MS, Math.min(DELAI_MAX_MS, delaiMs));
    }

    /**
     * Enregistre ce qu'il faut faire quand le mode démarre ou s'arrête (pour mettre à jour un bouton).
     *
     * @param action l'action à exécuter
     * @throws NullPointerException si l'action est nulle
     */
    public void surChangement(Runnable action) {
        this.surChangement = Objects.requireNonNull(action, "L'action ne peut pas être nulle");
    }

    /** Démarre le mode automatique (sans effet si la partie est terminée). */
    public void demarrer() {
        if (controleur.estTerminee() || minuteur.isRunning()) {
            return;
        }
        minuteur.start();
        surChangement.run();
    }

    /** Arrête le mode automatique. */
    public void arreter() {
        if (!minuteur.isRunning()) {
            return;
        }
        minuteur.stop();
        surChangement.run();
    }

    /**
     * Indique si le mode automatique tourne.
     *
     * @return vrai s'il est en marche
     */
    public boolean estEnMarche() {
        return minuteur.isRunning();
    }

    /**
     * Change la vitesse : le nouveau délai s'applique dès le prochain coup.
     *
     * @param delaiMs délai entre deux coups, ramené entre {@link #DELAI_MIN_MS} et {@link #DELAI_MAX_MS}
     */
    public void fixerDelai(int delaiMs) {
        int delai = limiter(delaiMs);
        minuteur.setDelay(delai);
        minuteur.setInitialDelay(delai);
    }

    /**
     * Délai actuel entre deux coups.
     *
     * @return le délai en millisecondes
     */
    public int delai() {
        return minuteur.getDelay();
    }

    /**
     * Un « tic » du minuteur : joue un coup, puis s'arrête si la partie est finie.
     * Public pour pouvoir être testé sans attendre le minuteur.
     */
    public void tic() {
        boolean aJoue = controleur.suivant();
        if (!aJoue || controleur.estTerminee()) {
            arreter();
        }
    }
}
