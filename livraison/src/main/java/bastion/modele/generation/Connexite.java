package bastion.modele.generation;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Vérifie que toutes les cases libres d'une grille sont reliées entre elles.
 *
 * <p>Parcours en largeur (BFS) depuis une case libre : si l'on atteint autant de cases
 * que la grille compte de cases libres, aucune zone n'est isolée par les murs.
 */
public final class Connexite {

    private Connexite() {
    }

    /**
     * Indique si toutes les cases libres sont accessibles les unes depuis les autres,
     * en se déplaçant dans les 4 directions.
     *
     * @param grille la grille à vérifier
     * @return vrai si toutes les cases libres sont reliées
     */
    public static boolean casesLibresReliees(Grille grille) {
        int total = grille.nombreCasesLibres();
        if (total == 0) {
            return true;
        }
        Position depart = premiereCaseLibre(grille);
        Deque<Position> file = new ArrayDeque<>();
        Set<Position> vues = new HashSet<>();
        file.addLast(depart);
        vues.add(depart);
        while (!file.isEmpty()) {
            Position courante = file.pollFirst();
            for (Position voisine : courante.voisines4()) {
                if (!grille.estMur(voisine) && vues.add(voisine)) {
                    file.addLast(voisine);
                }
            }
        }
        return vues.size() == total;
    }

    /**
     * Première case libre en parcourant la grille ligne par ligne.
     *
     * @param grille la grille
     * @return une case qui n'est pas un mur
     */
    private static Position premiereCaseLibre(Grille grille) {
        for (int ligne = 0; ligne < grille.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < grille.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                if (!grille.estMur(p)) {
                    return p;
                }
            }
        }
        throw new IllegalStateException("aucune case libre dans la grille");
    }
}