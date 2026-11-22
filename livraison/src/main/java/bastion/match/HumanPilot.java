package bastion.match;

import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;
import java.util.Objects;
import java.util.Optional;

/**
 * Pilote d'un joueur humain (US24) : il ne décide rien tout seul, il rend le coup que l'interface
 * lui a confié.
 *
 * <p>Tant qu'aucun coup n'a été proposé, {@link #decider} renvoie « rien » : le {@link Match} ne
 * joue pas et la partie <strong>attend</strong> le choix de l'humain. Dès qu'un coup est proposé, la
 * prochaine étape du match le joue, une seule fois.
 */
public final class HumanPilot implements Pilote {

    private Action choix;

    /**
     * Confie un coup au pilote (il remplace un éventuel coup non encore joué).
     *
     * @param action le coup choisi par l'humain
     * @throws NullPointerException si l'action est nulle
     */
    public void proposer(Action action) {
        this.choix = Objects.requireNonNull(action, "action");
    }

    /**
     * Indique si un coup attend d'être joué.
     *
     * @return vrai si un coup a été proposé et pas encore joué
     */
    public boolean aUnChoixEnAttente() {
        return choix != null;
    }

    @Override
    public Optional<Action> decider(Plateau vue, EtatCombattant moi) {
        Action action = choix;
        choix = null;
        if (action == null || !action.estPermise(vue, moi)) {
            return Optional.empty();
        }
        return Optional.of(action);
    }
}
