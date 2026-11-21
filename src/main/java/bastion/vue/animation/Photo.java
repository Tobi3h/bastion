package bastion.vue.animation;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Photographie, à un instant donné, de ce qu'un plateau montre : combattants, engins, pastilles.
 *
 * <p>C'est une copie immuable. En comparant deux photos, on sait ce qui a changé (voir
 * {@link DetecteurEffets}), sans que le modèle ait besoin d'émettre un événement par détail.
 *
 * @param combattants les combattants (vivants ou non)
 * @param engins      les engins visibles depuis ce plateau
 * @param pastilles   les cases qui portent une pastille
 */
public record Photo(List<PhotoCombattant> combattants, List<PhotoEngin> engins, Set<Position> pastilles) {

    /**
     * Copie d'un combattant.
     *
     * @param identifiant identifiant du combattant
     * @param nom         son nom
     * @param position    sa case
     * @param energie     son énergie
     * @param tirs        ses tirs restants
     * @param mines       ses mines restantes
     * @param bombes      ses bombes restantes
     * @param vivant      vrai s'il est encore en jeu
     * @param bouclier    vrai si son bouclier est actif
     */
    public record PhotoCombattant(int identifiant, String nom, Position position, int energie, int tirs,
                                  int mines, int bombes, boolean vivant, boolean bouclier) {
    }

    /**
     * Copie d'un engin.
     *
     * @param position        sa case
     * @param bombe           vrai pour une bombe, faux pour une mine
     * @param visiblePourTous vrai si tous les joueurs le voient
     * @param proprietaire    l'identifiant du combattant qui l'a posé
     */
    public record PhotoEngin(Position position, boolean bombe, boolean visiblePourTous, int proprietaire) {
    }

    /**
     * Photographie un plateau.
     *
     * @param plateau le plateau (réel ou vue d'un joueur)
     * @return la photo
     */
    public static Photo de(Plateau plateau) {
        List<PhotoCombattant> combattants = new ArrayList<>();
        for (EtatCombattant c : plateau.combattants()) {
            combattants.add(new PhotoCombattant(c.identifiant(), c.nom(), c.position(), c.energie(), c.tirs(),
                    c.mines(), c.bombes(), c.estVivant(), c.aBouclier()));
        }
        List<PhotoEngin> engins = new ArrayList<>();
        for (EtatEngin e : plateau.engins()) {
            // Un engin visible par un identifiant qui n'existe pas est visible par tout le monde.
            engins.add(new PhotoEngin(e.position(), e.estBombe(), e.estVisiblePar(Integer.MIN_VALUE),
                    e.identifiantProprietaire()));
        }
        Set<Position> pastilles = new HashSet<>();
        for (int ligne = 0; ligne < plateau.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < plateau.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                if (plateau.aPastille(p)) {
                    pastilles.add(p);
                }
            }
        }
        return new Photo(List.copyOf(combattants), List.copyOf(engins), Set.copyOf(pastilles));
    }

    /**
     * Plus grande énergie parmi les combattants de la photo.
     *
     * @return l'énergie maximale, au moins 1
     */
    public int energieMaximale() {
        int max = 1;
        for (PhotoCombattant c : combattants) {
            max = Math.max(max, c.energie());
        }
        return max;
    }
}
