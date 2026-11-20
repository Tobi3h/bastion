package bastion.controleur;

import bastion.match.HumanPilot;
import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.Objects;
import java.util.Optional;
import javax.swing.Timer;

/**
 * Contrôleur du joueur humain (US24).
 *
 * <p>Il ne laisse jouer l'humain que quand c'est son tour et que le coup est permis, confie le coup
 * au {@link HumanPilot}, puis fait jouer les robots un par un (avec un petit délai, pour qu'on
 * voie ce qu'ils font) jusqu'à ce que la main revienne à l'humain ou que la partie se termine.
 */
public final class ControleurHumain {

    private final Plateau plateau;
    private final ProxyPlateauJoueur vue;
    private final ControleurPartie controleur;
    private final HumanPilot pilote;
    private final int identifiant;
    private final Timer minuteurRobots;

    /**
     * Crée le contrôleur.
     *
     * @param plateau       la partie réelle (pour savoir qui a la main)
     * @param vue           la partie vue par l'humain (sert à vérifier que ses coups sont permis)
     * @param controleur    le contrôleur qui fait avancer le match
     * @param pilote        le pilote de l'humain, déjà inscrit dans le match
     * @param identifiant   identifiant du combattant humain
     * @param delaiRobotsMs délai entre deux coups de robots, en millisecondes
     * @throws NullPointerException si un argument objet est nul
     */
    public ControleurHumain(Plateau plateau, ProxyPlateauJoueur vue, ControleurPartie controleur,
                            HumanPilot pilote, int identifiant, int delaiRobotsMs) {
        this.plateau = Objects.requireNonNull(plateau, "plateau");
        this.vue = Objects.requireNonNull(vue, "vue");
        this.controleur = Objects.requireNonNull(controleur, "controleur");
        this.pilote = Objects.requireNonNull(pilote, "pilote");
        this.identifiant = identifiant;
        this.minuteurRobots = new Timer(Math.max(1, delaiRobotsMs), e -> pasDeRobot());
    }

    /**
     * Le combattant de l'humain.
     *
     * @return son état, ou rien s'il n'existe pas
     */
    public Optional<EtatCombattant> moi() {
        for (EtatCombattant c : plateau.combattants()) {
            if (c.identifiant() == identifiant) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    /**
     * Indique si c'est à l'humain de jouer.
     *
     * @return vrai si la partie continue et que l'humain a la main
     */
    public boolean estMonTour() {
        return !plateau.estTerminee()
                && plateau.combattantCourant().map(c -> c.identifiant() == identifiant).orElse(false);
    }

    /**
     * Indique si un coup peut être joué maintenant par l'humain (son tour, et coup permis).
     *
     * @param action le coup envisagé
     * @return vrai s'il peut être joué
     */
    public boolean peutJouer(Action action) {
        Optional<EtatCombattant> moi = moi();
        return estMonTour() && moi.isPresent() && action.estPermise(vue, moi.get());
    }

    /**
     * Joue le coup de l'humain, puis lance les robots.
     *
     * @param action le coup choisi
     * @return vrai si le coup a été joué, faux s'il était refusé (pas son tour, coup interdit)
     */
    public boolean jouer(Action action) {
        if (!peutJouer(action)) {
            return false;
        }
        pilote.proposer(action);
        controleur.suivant();
        lancerRobots();
        return true;
    }

    /** Fait jouer les robots jusqu'à ce que ce soit à l'humain (utile si un robot commence). */
    public void demarrer() {
        lancerRobots();
    }

    /** Arrête les robots (à la fermeture de la fenêtre). */
    public void arreter() {
        minuteurRobots.stop();
    }

    /**
     * Fait jouer un robot, ou arrête les robots si c'est à l'humain ou si la partie est finie.
     * Public pour pouvoir être testé sans attendre le minuteur.
     */
    public void pasDeRobot() {
        if (plateau.estTerminee() || estMonTour()) {
            minuteurRobots.stop();
            return;
        }
        controleur.suivant();
        if (plateau.estTerminee() || estMonTour()) {
            minuteurRobots.stop();
        }
    }

    private void lancerRobots() {
        if (!plateau.estTerminee() && !estMonTour() && !minuteurRobots.isRunning()) {
            minuteurRobots.start();
        }
    }
}
