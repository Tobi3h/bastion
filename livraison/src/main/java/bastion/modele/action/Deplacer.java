package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.Objects;

/**
 * L'action « se déplacer » d'une case dans l'une des 4 directions cardinales (pattern Command).
 *
 * <p>Permise si le combattant est vivant, que la case visée n'est pas un mur
 * et qu'aucun autre combattant vivant ne s'y trouve.
 */
public final class Deplacer implements Action {

    private final Direction direction;

    /**
     * Crée une action de déplacement dans la direction indiquée.
     *
     * @param direction direction cardinale (haut, bas, gauche, droite)
     */
    public Deplacer(Direction direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    /**
     * Direction visée par le déplacement.
     *
     * @return la direction
     */
    public Direction direction() {
        return direction;
    }

    @Override
    public boolean estPermise(Plateau plateau, EtatCombattant acteur) {
        if (!acteur.estVivant()) {
            return false;
        }
        Position cible = acteur.position().avancer(direction);
        return !plateau.estMur(cible) && plateau.combattantEn(cible).isEmpty();
    }

    @Override
    public void executer(ContexteAction contexte, EtatCombattant acteur) {
        contexte.deplacer(acteur, direction);
    }

    @Override
    public String decrire() {
        return "se déplace vers " + libelleDirection(direction);
    }

    private static String libelleDirection(Direction d) {
        return switch (d) {
            case HAUT -> "le haut";
            case BAS -> "le bas";
            case GAUCHE -> "la gauche";
            case DROITE -> "la droite";
        };
    }
}
