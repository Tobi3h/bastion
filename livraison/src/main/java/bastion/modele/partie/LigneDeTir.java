package bastion.modele.partie;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.List;

/**
 * Calcule les combattants touchés par un tir horizontal ou vertical.
 *
 * <p>Le tir part de la case du tireur, des deux côtés, et touche les combattants situés à une
 * distance strictement inférieure à la portée. Un mur, ou le bord de la grille, arrête le tir
 * de son côté. Le tireur lui-même n'est jamais touché.
 */
public final class LigneDeTir {

    private LigneDeTir() {
    }
        /**
     * Liste des combattants en jeu touchés par un tir.
     *
     * @param <C>         le type des combattants
     * @param grille      le terrain, pour les murs
     * @param combattants tous les combattants
     * @param origine     la case du tireur
     * @param horizontal  vrai pour un tir sur la ligne, faux pour un tir sur la colonne
     * @param portee      la portée d : seules les cases à distance strictement inférieure sont touchées
     * @return les combattants touchés, de chaque côté du plus proche au plus lointain
     */
    public static <C extends EtatCombattant> List<C> cibles(Grille grille, List<C> combattants,
                                                            Position origine, boolean horizontal,
                                                            int portee) {
        List<C> touches = new ArrayList<>();
        Direction[] sens = horizontal
                ? new Direction[] {Direction.GAUCHE, Direction.DROITE}
                : new Direction[] {Direction.HAUT, Direction.BAS};
        for (Direction direction : sens) {
            Position courante = origine;
            for (int distance = 1; distance < portee; distance++) {
                courante = courante.avancer(direction);
                if (grille.estMur(courante)) {
                    break;
                }
                for (C c : combattants) {
                    if (c.estVivant() && c.energie() > 0 && c.position().equals(courante)) {
                        touches.add(c);
                    }
                }
            }
        }
        return touches;
    }

    /**
     * Les cases traversées par un tir, pour l'afficher : de chaque côté du tireur, jusqu'au mur,
     * au bord de la grille ou à la portée.
     *
     * @param grille     le terrain, pour les murs
     * @param origine    la case du tireur
     * @param horizontal vrai pour un tir sur la ligne, faux pour un tir sur la colonne
     * @param portee     la portée d : seules les cases à distance strictement inférieure sont traversées
     * @return les cases traversées
     */
    public static List<Position> trajectoire(Grille grille, Position origine, boolean horizontal, int portee) {
        List<Position> cases = new ArrayList<>();
        Direction[] sens = horizontal
                ? new Direction[] {Direction.GAUCHE, Direction.DROITE}
                : new Direction[] {Direction.HAUT, Direction.BAS};
        for (Direction direction : sens) {
            Position courante = origine;
            for (int distance = 1; distance < portee; distance++) {
                courante = courante.avancer(direction);
                if (grille.estMur(courante)) {
                    break;
                }
                cases.add(courante);
            }
        }
        return cases;
    }
}
