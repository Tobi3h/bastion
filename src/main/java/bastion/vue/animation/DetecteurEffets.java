package bastion.vue.animation;

import bastion.modele.grille.Position;
import bastion.vue.animation.Photo.PhotoCombattant;
import bastion.vue.animation.Photo.PhotoEngin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compare deux {@link Photo} et en déduit les effets à montrer.
 *
 * <p>Classe de présentation uniquement : elle ne décide de rien et n'appelle jamais le moteur de jeu.
 * Elle lit seulement ce que le plateau affiche déjà (énergie, tirs restants, engins, cases).
 */
public final class DetecteurEffets {

    private DetecteurEffets() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * Liste ce qui a changé entre deux photos.
     *
     * @param avant la photo précédente (peut être nulle : rien à comparer)
     * @param apres la photo actuelle
     * @return les effets à jouer, dans un ordre stable
     */
    public static List<Effet> comparer(Photo avant, Photo apres) {
        List<Effet> effets = new ArrayList<>();
        if (avant == null) {
            return effets;
        }
        Map<Integer, PhotoCombattant> anciens = new HashMap<>();
        for (PhotoCombattant c : avant.combattants()) {
            anciens.put(c.identifiant(), c);
        }
        List<Position> blesses = new ArrayList<>();
        for (PhotoCombattant nouveau : apres.combattants()) {
            PhotoCombattant ancien = anciens.get(nouveau.identifiant());
            if (ancien != null) {
                comparerCombattant(ancien, nouveau, effets, blesses);
            }
        }
        for (PhotoCombattant nouveau : apres.combattants()) {
            PhotoCombattant ancien = anciens.get(nouveau.identifiant());
            if (ancien != null && nouveau.tirs() < ancien.tirs()) {
                effets.add(new Effet.Tir(nouveau.nom(), ancien.position(), cibles(ancien.position(), blesses)));
            }
        }
        comparerEngins(avant.engins(), apres.engins(), effets);
        comparerPastilles(avant.pastilles(), apres.pastilles(), effets);
        return effets;
    }

    private static void comparerCombattant(PhotoCombattant ancien, PhotoCombattant nouveau, List<Effet> effets,
                                           List<Position> blesses) {
        if (!ancien.position().equals(nouveau.position()) && nouveau.vivant()) {
            effets.add(new Effet.Deplacement(nouveau.identifiant(), nouveau.nom(), ancien.position(),
                    nouveau.position()));
        }
        if (nouveau.energie() != ancien.energie()) {
            effets.add(new Effet.Variation(nouveau.nom(), nouveau.position(), nouveau.energie() - ancien.energie()));
            if (nouveau.energie() < ancien.energie()) {
                blesses.add(nouveau.position());
            }
        }
        if (ancien.vivant() && !nouveau.vivant()) {
            effets.add(new Effet.Elimination(nouveau.nom(), ancien.position()));
        }
    }

    /** Les blessés alignés (même ligne ou même colonne) avec le tireur sont ses cibles probables. */
    private static List<Position> cibles(Position origine, List<Position> blesses) {
        List<Position> cibles = new ArrayList<>();
        for (Position p : blesses) {
            boolean aligne = p.ligne() == origine.ligne() || p.colonne() == origine.colonne();
            if (aligne && !p.equals(origine)) {
                cibles.add(p);
            }
        }
        return cibles;
    }

    private static void comparerEngins(List<PhotoEngin> avant, List<PhotoEngin> apres, List<Effet> effets) {
        for (PhotoEngin ancien : avant) {
            if (!contient(apres, ancien)) {
                effets.add(new Effet.Explosion(ancien.position(), ancien.bombe()));
            }
        }
        for (PhotoEngin nouveau : apres) {
            if (!contient(avant, nouveau)) {
                effets.add(new Effet.Pose(nouveau.position(), nouveau.bombe()));
            }
        }
    }

    private static boolean contient(List<PhotoEngin> engins, PhotoEngin cherche) {
        for (PhotoEngin e : engins) {
            if (e.position().equals(cherche.position()) && e.bombe() == cherche.bombe()) {
                return true;
            }
        }
        return false;
    }

    private static void comparerPastilles(Set<Position> avant, Set<Position> apres, List<Effet> effets) {
        for (Position p : avant) {
            if (!apres.contains(p)) {
                effets.add(new Effet.Ramassage(p));
            }
        }
    }
}
