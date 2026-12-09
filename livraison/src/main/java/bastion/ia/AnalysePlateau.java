package bastion.ia;

import bastion.config.ConfigurationJeu;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Outils d'analyse partagés par les robots : distances, lignes de tir, menaces.
 *
 * <p>Tout est calculé à partir du {@link Plateau} reçu, c'est-à-dire du proxy du robot : il ne
 * raisonne qu'avec ce qu'il a le droit de voir.
 */
public final class AnalysePlateau {

    /** Distance d'une case qu'on ne peut pas atteindre. */
    public static final int INACCESSIBLE = Integer.MAX_VALUE / 4;

    private AnalysePlateau() {
    }

    // ===================================================================== lecture du plateau

    /** Nombre de pas entre deux cases, sans diagonale (distance de Manhattan). */
    static int distance(Position a, Position b) {
        return Math.abs(a.ligne() - b.ligne()) + Math.abs(a.colonne() - b.colonne());
    }

    /** Distance « roi des échecs » : 1 pour les 8 voisines. */
    static int distanceDiagonale(Position a, Position b) {
        return Math.max(Math.abs(a.ligne() - b.ligne()), Math.abs(a.colonne() - b.colonne()));
    }

    /** Les combattants encore en jeu. */
    static List<EtatCombattant> enJeu(Plateau plateau) {
        return plateau.combattants().stream().filter(c -> c.estVivant() && c.energie() > 0).toList();
    }

    /** Les adversaires encore en jeu. */
    static List<EtatCombattant> adversaires(Plateau plateau, EtatCombattant moi) {
        return enJeu(plateau).stream().filter(c -> c.identifiant() != moi.identifiant()).toList();
    }

    /** Les cases qui portent une pastille. */
    static List<Position> pastilles(Plateau plateau) {
        List<Position> cases = new ArrayList<>();
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            for (int c = 0; c < plateau.nombreColonnes(); c++) {
                if (plateau.aPastille(new Position(l, c))) {
                    cases.add(new Position(l, c));
                }
            }
        }
        return cases;
    }

    /** Une case où l'on peut aller : sans mur ni combattant. */
    static boolean estPraticable(Plateau plateau, Position p) {
        return !plateau.estMur(p) && plateau.combattantEn(p).isEmpty();
    }

    /** Une case où l'on peut poser un engin : praticable et sans engin connu. */
    static boolean estLibre(Plateau plateau, Position p) {
        return estPraticable(plateau, p) && plateau.engins().stream().noneMatch(e -> e.position().equals(p));
    }

    /** Nombre de voisines sans mur : 2 ou moins, c'est un couloir. */
    static int ouverture(Plateau plateau, Position p) {
        return (int) p.voisines4().stream().filter(v -> !plateau.estMur(v)).count();
    }

    // ===================================================================== distances

    /**
     * Pour chaque case, le nombre de pas jusqu'à la source la plus proche (parcours en largeur).
     *
     * @param plateau    le plateau
     * @param sources    les cases de départ
     * @param praticable les cases où l'on peut passer
     * @return la carte des distances, {@link #INACCESSIBLE} si on ne peut pas y aller
     */
    public static int[][] carteDistances(Plateau plateau, Collection<Position> sources,
                                         Predicate<Position> praticable) {
        int[][] distance = new int[plateau.nombreLignes()][plateau.nombreColonnes()];
        for (int[] ligne : distance) {
            Arrays.fill(ligne, INACCESSIBLE);
        }
        Deque<Position> file = new ArrayDeque<>();
        for (Position s : sources) {
            if (!plateau.estMur(s) && distance[s.ligne()][s.colonne()] != 0) {
                distance[s.ligne()][s.colonne()] = 0;
                file.add(s);
            }
        }
        while (!file.isEmpty()) {
            Position p = file.poll();
            int suivante = distance[p.ligne()][p.colonne()] + 1;
            for (Position v : p.voisines4()) {
                if (!plateau.estMur(v) && distance[v.ligne()][v.colonne()] > suivante && praticable.test(v)) {
                    distance[v.ligne()][v.colonne()] = suivante;
                    file.add(v);
                }
            }
        }
        return distance;
    }

    /**
     * La valeur d'une case dans une carte de distances.
     *
     * @param distances la carte
     * @param p         la case
     * @return la distance
     */
    public static int a(int[][] distances, Position p) {
        return distances[p.ligne()][p.colonne()];
    }

    // ===================================================================== tirs

    /** Les cases balayées par un tir depuis une case. */
    static List<Position> ligneDeTir(Plateau plateau, Position origine, boolean horizontal, int portee) {
        List<Position> cases = new ArrayList<>();
        Direction[] sens = horizontal ? new Direction[] {Direction.GAUCHE, Direction.DROITE}
                : new Direction[] {Direction.HAUT, Direction.BAS};
        for (Direction d : sens) {
            Position p = origine;
            for (int dist = 1; dist < portee; dist++) {
                p = p.avancer(d);
                if (plateau.estMur(p)) {
                    break;
                }
                cases.add(p);
            }
        }
        return cases;
    }

    /** Les adversaires qu'un tir toucherait. */
    static List<EtatCombattant> adversairesTouches(Plateau plateau, EtatCombattant moi, boolean horizontal,
                                                   int portee) {
        return ligneDeTir(plateau, moi.position(), horizontal, portee).stream()
                .flatMap(p -> plateau.combattantEn(p).stream())
                .filter(c -> c.identifiant() != moi.identifiant())
                .toList();
    }

    /** Les cases depuis lesquelles on peut tirer sur une cible. */
    static List<Position> positionsDeTir(Plateau plateau, Position cible, int portee) {
        List<Position> cases = new ArrayList<>(ligneDeTir(plateau, cible, true, portee));
        cases.addAll(ligneDeTir(plateau, cible, false, portee));
        return cases;
    }

    // ===================================================================== menaces

    /**
     * Les dangers connus du robot : bombes (selon leur compte à rebours), mines visibles ou
     * suspectes, lignes de tir des adversaires armés.
     *
     * @param plateau  le plateau vu par le robot
     * @param moi      le robot
     * @param suspects les cases où il soupçonne une mine cachée
     * @param config   les paramètres (dégâts, portée)
     * @return la carte des menaces
     */
    static CarteMenaces menaces(Plateau plateau, EtatCombattant moi, Set<Position> suspects, ConfigurationJeu config) {
        CarteMenaces carte = new CarteMenaces(plateau.nombreLignes(), plateau.nombreColonnes());
        suspects.forEach(p -> carte.ajouterPiege(p, config.getDegatsMine()));
        for (EtatEngin engin : plateau.engins()) {
            if (engin.estBombe()) {
                // une bombe à 1 explose à la fin de ce tour ; à 2, on a encore un coup pour fuir
                int reste = engin.toursRestants();
                double poids = reste <= 1 ? 1.0 : reste == 2 ? 0.45 : 0.15;
                carte.ajouterParable(engin.position(), config.getDegatsBombe() * poids);
                engin.position().voisines8().forEach(p -> carte.ajouterParable(p, config.getDegatsBombe() * poids));
            }
            carte.ajouterPiege(engin.position(), engin.estBombe() ? config.getDegatsBombe() : config.getDegatsMine());
        }
        for (EtatCombattant adversaire : adversaires(plateau, moi)) {
            if (adversaire.tirs() > 0) {
                for (boolean horizontal : List.of(true, false)) {
                    ligneDeTir(plateau, adversaire.position(), horizontal, portee(adversaire, config))
                            .forEach(p -> carte.ajouterParable(p, config.getDegatsTir() * 0.5));
                }
            }
        }
        return carte;
    }

    /**
     * La portée du tir d'un combattant : celle de son type, ou à défaut celle de la configuration.
     *
     * @param combattant le tireur
     * @param config     les paramètres de la partie
     * @return la portée d
     */
    static int portee(EtatCombattant combattant, ConfigurationJeu config) {
        return combattant.portee() > 0 ? combattant.portee() : config.getPorteeTir();
    }
}
