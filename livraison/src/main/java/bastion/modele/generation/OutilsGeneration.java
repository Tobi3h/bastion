package bastion.modele.generation;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Algorithmes communs aux générateurs d'arène. */
final class OutilsGeneration {

    private OutilsGeneration() {
    }

    /** Toutes les cases libres (non murs) de la grille. */
    static List<Position> casesLibres(Grille grille) {
        List<Position> cases = new ArrayList<>();
        for (int ligne = 0; ligne < grille.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < grille.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                if (!grille.estMur(p)) {
                    cases.add(p);
                }
            }
        }
        return cases;
    }

    /** Parcours en largeur : nombre de pas depuis une case vers chaque case libre accessible. */
    static Map<Position, Integer> distancesDepuis(Grille grille, Position depart) {
        Map<Position, Integer> distances = new HashMap<>();
        Deque<Position> file = new ArrayDeque<>();
        distances.put(depart, 0);
        file.add(depart);
        while (!file.isEmpty()) {
            Position p = file.poll();
            for (Position voisine : p.voisines4()) {
                if (!grille.estMur(voisine) && !distances.containsKey(voisine)) {
                    distances.put(voisine, distances.get(p) + 1);
                    file.add(voisine);
                }
            }
        }
        return distances;
    }

    /**
     * Garantit que toutes les cases libres communiquent : seule la plus grande zone reste ouverte,
     * les autres sont murées.
     *
     * @return le nombre de cases libres restantes
     */
    static int garderLaPlusGrandeZone(Grille grille) {
        Set<Position> vues = new HashSet<>();
        Set<Position> meilleure = Set.of();
        for (Position p : casesLibres(grille)) {
            if (!vues.contains(p)) {
                Set<Position> zone = distancesDepuis(grille, p).keySet();
                vues.addAll(zone);
                if (zone.size() > meilleure.size()) {
                    meilleure = zone;
                }
            }
        }
        for (Position p : casesLibres(grille)) {
            if (!meilleure.contains(p)) {
                grille.placerMur(p);
            }
        }
        return meilleure.size();
    }

    /**
     * Choisit des départs éloignés les uns des autres (point le plus lointain) : chaque nouveau départ
     * maximise sa distance au plus proche des départs déjà choisis.
     */
    static List<Position> departsEloignes(Grille grille, int nombre, Random hasard) {
        List<Position> libres = casesLibres(grille);
        if (libres.size() < nombre) {
            throw new IllegalStateException("pas assez de cases libres pour " + nombre + " joueurs");
        }
        List<Position> departs = new ArrayList<>();
        departs.add(libres.get(hasard.nextInt(libres.size())));
        Map<Position, Integer> plusProche = new HashMap<>(distancesDepuis(grille, departs.get(0)));
        while (departs.size() < nombre) {
            List<Position> candidates = new ArrayList<>(libres);
            Collections.shuffle(candidates, hasard);
            Position meilleure = null;
            int meilleureDistance = -1;
            for (Position p : candidates) {
                int d = plusProche.getOrDefault(p, Integer.MAX_VALUE);
                if (!departs.contains(p) && d > meilleureDistance) {
                    meilleure = p;
                    meilleureDistance = d;
                }
            }
            departs.add(meilleure);
            distancesDepuis(grille, meilleure).forEach((p, d) -> plusProche.merge(p, d, Math::min));
        }
        return departs;
    }

    /** Dépose des pastilles sur des cases libres, à au moins deux pas de chaque départ. */
    static void semerPastilles(Grille grille, int nombre, int energie, List<Position> departs, Random hasard) {
        List<Position> candidates = new ArrayList<>(casesLibres(grille).stream()
                .filter(p -> !grille.aPastille(p))
                .filter(p -> departs.stream().allMatch(d -> GenerateurAleatoire.distance(d, p) >= 2))
                .toList());
        Collections.shuffle(candidates, hasard);
        for (int i = 0; i < Math.min(nombre, candidates.size()); i++) {
            grille.ajouterPastille(candidates.get(i), energie);
        }
    }

    /** Libère une case et ses voisines orthogonales, pour ne pas emmurer un joueur. */
    static void degager(Grille grille, Position p) {
        if (grille.estDedans(p)) {
            grille.retirerMur(p);
        }
        for (Position voisine : p.voisines4()) {
            if (grille.estDedans(voisine)) {
                grille.retirerMur(voisine);
            }
        }
    }

    /** Retire tous les murs et toutes les pastilles. */
    static void vider(Grille grille) {
        for (int ligne = 0; ligne < grille.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < grille.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                grille.retirerMur(p);
                grille.ramasserPastille(p);
            }
        }
    }
}
