package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;

/**
 * La liste des coups qu'un combattant peut jouer, vue depuis un plateau donné.
 *
 * <p>Les robots y choisissent leur coup, et l'interface pourra s'en servir pour proposer les
 * coups possibles à un joueur humain.
 *
 * <p>Chaque action (US06 à US09) est déclarée dans {@link #actionsPermises} : on y crée
 * toutes ses variantes (chaque direction, chaque case cible…), et seules celles qui sont
 * permises sont gardées.
 */
public final class CatalogueActions {

    private CatalogueActions() {
    }

    /**
     * Les coups permis pour ce combattant.
     *
     * @param plateau le plateau vu par le combattant (en général son proxy)
     * @param acteur  le combattant qui doit jouer
     * @return les coups permis, jamais vide : {@link Passer} est toujours possible
     */
    public static List<Action> actionsPermises(Plateau plateau, EtatCombattant acteur) {
        List<Action> candidats = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            candidats.add(new Deplacer(direction));
        }
        for (boolean horizontal : List.of(true, false)) {
            candidats.add(new Tirer(horizontal));
        }
        for (Position cible : acteur.position().voisines8()) {
            for (boolean bombe : List.of(false, true)) {
                for (boolean visiblePourTous : List.of(true, false)) {
                    candidats.add(new PoserEngin(cible, bombe, visiblePourTous));
                }
            }
        }
        candidats.add(new ActiverBouclier());
        candidats.add(new Passer());
        return candidats.stream().filter(action -> action.estPermise(plateau, acteur)).toList();
    }
}
