package bastion.match;

import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Une partie en cours avec ses joueurs : la partie, puis un pilote et un proxy par combattant.
 *
 * <p>La {@link Partie} connaît les règles mais pas les joueurs ; le match fait le lien. À chaque
 * étape, il demande son coup au pilote du combattant courant, en ne lui montrant que le plateau
 * vu par ce combattant, puis transmet le coup à la partie.
 *
 * <p>Il ne sait rien de l'affichage : la vue et le contrôleur s'en servent tels quels.
 */
public final class Match {

    private final Partie partie;
    private final Map<Integer, Pilote> pilotes;
    private final Map<Integer, ProxyPlateauJoueur> vues = new HashMap<>();

    /**
     * Associe un pilote à chaque combattant de la partie.
     *
     * @param partie  la partie, déjà démarrée
     * @param pilotes le pilote de chaque combattant, par identifiant
     * @throws IllegalArgumentException si un combattant n'a pas de pilote
     */
    public Match(Partie partie, Map<Integer, Pilote> pilotes) {
        this.partie = Objects.requireNonNull(partie, "partie");
        this.pilotes = Map.copyOf(pilotes);
        for (EtatCombattant combattant : partie.combattants()) {
            int identifiant = combattant.identifiant();
            if (!this.pilotes.containsKey(identifiant)) {
                throw new IllegalArgumentException("pas de pilote pour " + combattant.nom());
            }
            vues.put(identifiant, new ProxyPlateauJoueur(partie, identifiant));
        }
    }

    /**
     * Fait jouer le combattant courant : son pilote choisit un coup, la partie le joue.
     *
     * @return vrai si un coup a été joué ; faux si la partie est finie ou si le pilote n'a
     *         pas encore décidé
     */
    public boolean etape() {
        Optional<EtatCombattant> courant = partie.combattantCourant();
        if (courant.isEmpty()) {
            return false;
        }
        EtatCombattant combattant = courant.get();
        int identifiant = combattant.identifiant();
        Optional<Action> coup = pilotes.get(identifiant).decider(vues.get(identifiant), combattant);
        coup.ifPresent(partie::jouer);
        return coup.isPresent();
    }

    /**
     * Fait jouer les combattants jusqu'à la fin de la partie (ou jusqu'à un pilote qui n'a pas
     * encore décidé).
     *
     * @return le vainqueur, ou vide s'il n'y en a pas (encore)
     */
    public Optional<EtatCombattant> jouerJusquALaFin() {
        while (etape()) {
            // chaque tour de boucle joue un coup
        }
        return partie.vainqueur();
    }

    /**
     * La partie complète, telle que la voit un spectateur.
     *
     * @return le plateau de la partie
     */
    public Plateau plateau() {
        return partie;
    }

    /**
     * Le plateau tel que le voit un combattant.
     *
     * @param identifiant l'identifiant du combattant
     * @return son proxy, ou {@code null} si ce combattant n'existe pas
     */
    public ProxyPlateauJoueur vueDe(int identifiant) {
        return vues.get(identifiant);
    }

    /**
     * Indique si la partie attend la décision d'un joueur humain.
     *
     * @return vrai si le combattant courant est piloté par un humain
     */
    public boolean attendUnHumain() {
        return partie.combattantCourant().map(c -> pilotes.get(c.identifiant()) instanceof HumanPilot)
                .orElse(false);
    }

    /**
     * Joue le coup choisi par l'humain dont c'est le tour.
     *
     * @param action le coup choisi
     * @return vrai si le coup a été joué ; faux si ce n'est pas le tour d'un humain ou si le coup est interdit
     */
    public boolean jouerHumain(Action action) {
        Optional<EtatCombattant> courant = partie.combattantCourant();
        if (courant.isEmpty() || !(pilotes.get(courant.get().identifiant()) instanceof HumanPilot humain)) {
            return false;
        }
        humain.proposer(action);
        return etape();
    }

    /**
     * Joue jusqu'à la fin du tour de jeu en cours, ou jusqu'à ce qu'un humain doive décider.
     *
     * @return le nombre de coups joués
     */
    public int jouerLeTour() {
        int tour = partie.numeroTour();
        int joues = 0;
        while (!partie.estTerminee() && partie.numeroTour() == tour && etape()) {
            joues++;
        }
        return joues;
    }

    /**
     * Le pilote d'un combattant : un robot ou un humain.
     *
     * @param identifiant l'identifiant du combattant
     * @return son pilote, ou {@code null} si ce combattant n'existe pas
     */
    public Pilote pilote(int identifiant) {
        return pilotes.get(identifiant);
    }

    /**
     * Indique si la partie est terminée.
     *
     * @return vrai si la partie est terminée
     */
    public boolean estTerminee() {
        return partie.estTerminee();
    }
}
