package bastion.vue.animation;

import bastion.modele.grille.Position;
import java.util.List;

/**
 * Un effet visuel à jouer (tir, explosion, déplacement...). C'est une pure description : elle
 * ne dit rien des règles, seulement ce qu'il faut montrer, où et pendant combien de temps.
 */
public sealed interface Effet {

    /**
     * Durée de l'effet.
     *
     * @return la durée en millisecondes
     */
    long dureeMs();

    /**
     * Phrase pour le journal.
     *
     * @return le texte, ou une chaîne vide s'il n'y a rien à écrire
     */
    String texte();

    /**
     * Un combattant glisse d'une case à une autre.
     *
     * @param identifiant identifiant du combattant
     * @param nom         son nom
     * @param de          case de départ
     * @param vers        case d'arrivée
     */
    record Deplacement(int identifiant, String nom, Position de, Position vers) implements Effet {
        @Override
        public long dureeMs() {
            return 260;
        }

        @Override
        public String texte() {
            return nom + " va en " + vers.libelle();
        }
    }

    /**
     * Un tir : le rayon part du tireur, des deux côtés, sur toute sa portée.
     *
     * @param nom         le nom du tireur
     * @param origine     sa case
     * @param trajectoire les cases traversées par le tir (jusqu'au mur ou à la portée)
     * @param cibles      les cases des combattants touchés
     */
        record Tir(String nom, Position origine, List<Position> trajectoire, List<Position> cibles)
            implements Effet {
        @Override
        public long dureeMs() {
            return 420;
        }

        @Override
        public String texte() {
            return cibles.isEmpty() ? nom + " tire dans le vide" : nom + " tire et touche " + cibles.size()
                    + (cibles.size() > 1 ? " cibles" : " cible");
        }
    }

    /**
     * Gain ou perte d'énergie, affiché en nombre flottant.
     *
     * @param nom      nom du combattant
     * @param position sa case
     * @param delta    variation (négative = dégâts)
     */
    record Variation(String nom, Position position, int delta) implements Effet {
        @Override
        public long dureeMs() {
            return 950;
        }

        @Override
        public String texte() {
            return delta < 0 ? nom + " perd " + -delta + " d'énergie" : nom + " gagne " + delta + " d'énergie";
        }
    }

    /**
     * Explosion d'une mine ou d'une bombe.
     *
     * @param position case de l'engin
     * @param bombe    vrai pour une bombe (grande explosion), faux pour une mine
     */
    record Explosion(Position position, boolean bombe) implements Effet {
        @Override
        public long dureeMs() {
            return 700;
        }

        @Override
        public String texte() {
            return (bombe ? "Une bombe" : "Une mine") + " explose en " + position.libelle();
        }
    }

    /**
     * Un engin vient d'être posé.
     *
     * @param position case de l'engin
     * @param bombe    vrai pour une bombe, faux pour une mine
     */
    record Pose(Position position, boolean bombe) implements Effet {
        @Override
        public long dureeMs() {
            return 450;
        }

        @Override
        public String texte() {
            return (bombe ? "Une bombe" : "Une mine") + " est posée en " + position.libelle();
        }
    }

    /**
     * Un combattant vient d'être éliminé.
     *
     * @param nom      son nom
     * @param position sa dernière case
     */
    record Elimination(String nom, Position position) implements Effet {
        @Override
        public long dureeMs() {
            return 800;
        }

        @Override
        public String texte() {
            return nom + " est éliminé";
        }
    }

    /**
     * Une pastille vient d'être ramassée.
     *
     * @param position la case de la pastille
     */
    record Ramassage(Position position) implements Effet {
        @Override
        public long dureeMs() {
            return 450;
        }

        @Override
        public String texte() {
            return "Une pastille est ramassée en " + position.libelle();
        }
    }
}
