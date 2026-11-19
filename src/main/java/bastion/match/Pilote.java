package bastion.match;

import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;
import java.util.Optional;

/**
 * Celui qui décide du coup d'un combattant : un robot ou, plus tard, un humain.
 *
 * <p>Le {@link Match} ne connaît que cette interface : à chaque tour, il demande son coup au
 * pilote du combattant courant, sans savoir qui se trouve derrière.
 */
public interface Pilote {

    /**
     * Demande le coup à jouer.
     *
     * <p>Un robot répond tout de suite. Un humain répondra vide tant qu'il n'a pas cliqué :
     * le match attendra alors son choix.
     *
     * @param vue le plateau vu par le combattant (son proxy)
     * @param moi le combattant piloté
     * @return le coup choisi, ou vide si le pilote n'a pas encore décidé
     */
    Optional<Action> decider(Plateau vue, EtatCombattant moi);
}
