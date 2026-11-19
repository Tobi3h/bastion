package bastion.modele.generation;

import java.util.List;
import java.util.Random;
import bastion.modele.grille.Position;
import bastion.modele.grille.Grille;

/**
 * Stratégie de génération de la grille : murs, pastilles et positions de départ.
 */
public interface GridGenerator {
    /**
     * Remplit la grille, puis génère la liste des positions de départ des joueurs.
     *
     * @param grille     la grille à remplir
     * @param nbJoueurs  le nombre de joueurs
     * @param hasard     la source de hasard
     * @return la liste des positions de départ
     */
    List<Position> generer(Grille grille, int nbJoueurs, Random hasard);
}