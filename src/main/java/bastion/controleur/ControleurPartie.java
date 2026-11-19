package bastion.controleur;

import bastion.match.Match;
import bastion.modele.action.Passer;
import bastion.modele.partie.Partie;
import bastion.modele.plateau.Plateau;
import java.util.Objects;

/**
 * Contrôleur de la partie (US15) : il reçoit les demandes de l'interface (« Suivant ») et fait jouer
 * le combattant dont c'est le tour.
 *
 * <p>Il ne sait pas <em>comment</em> un coup est choisi : ce travail revient au match et aux robots
 * (US14). On lui donne donc un {@link Runnable} « joue un coup » : pour une vraie partie, c'est
 * {@code match::etape}, voir {@link #pour(Match)}. La vue, elle, n'appelle jamais le modèle directement pour
 * jouer : tout passe par ici. Et elle se redessine grâce aux événements, pas grâce à ce contrôleur.
 */
public final class ControleurPartie {

    private final Plateau plateau;
    private final Runnable jouerUnCoup;

    /**
     * Crée un contrôleur.
     *
     * @param plateau     la partie, en lecture, pour savoir si elle est terminée
     * @param jouerUnCoup ce qu'il faut faire pour qu'un combattant joue un coup
     * @throws NullPointerException si un argument est nul
     */
    public ControleurPartie(Plateau plateau, Runnable jouerUnCoup) {
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        this.jouerUnCoup = Objects.requireNonNull(jouerUnCoup, "Le coup à jouer ne peut pas être nul");
    }

    /**
     * Contrôleur d'une vraie partie : « Suivant » fait jouer le combattant courant par son pilote
     * (robot ou, plus tard, humain), via le {@link Match}.
     *
     * @param match le match, dont la partie est déjà démarrée
     * @return un contrôleur branché sur ce match
     */
    public static ControleurPartie pour(Match match) {
        return new ControleurPartie(match.plateau(), match::etape);
    }

    /**
     * Contrôleur provisoire : chaque combattant se contente d'attendre. Utile pour tester l'interface
     * tant que les robots (US14) ne sont pas fusionnés.
     *
     * @param partie la partie, déjà démarrée
     * @return un contrôleur qui fait passer le combattant courant
     */
    public static ControleurPartie attendeSeulement(Partie partie) {
        return new ControleurPartie(partie, () -> partie.jouer(new Passer()));
    }

    /**
     * Fait jouer le combattant courant, sauf si la partie est finie.
     *
     * @return vrai si un coup a été joué, faux si la partie était déjà terminée
     */
    public boolean suivant() {
        if (plateau.estTerminee()) {
            return false;
        }
        jouerUnCoup.run();
        return true;
    }

    /**
     * Indique si la partie est terminée.
     *
     * @return vrai si plus aucun coup ne peut être joué
     */
    public boolean estTerminee() {
        return plateau.estTerminee();
    }
}
