package bastion.modele.generation;

import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Arène équitable : les murs et les pastilles sont posés par groupes symétriques (symétries
 * horizontale et verticale de la grille), et les joueurs démarrent sur des cases symétriques :
 * les coins d'abord, puis les milieux des bords.
 */
public final class GenerateurSymetrique implements GridGenerator {

    /** Nombre d'essais de pose d'un groupe de pastilles avant de les semer au hasard. */
    private static final int ESSAIS_PASTILLES = 500;
    /** Distance minimale entre une pastille et un départ, pour ne pas la donner à un seul joueur. */
    private static final int DISTANCE_PASTILLES = 3;

    private final double densiteMurs;
    private final int nbPastilles;
    private final int energiePastille;

    /**
     * Crée le générateur.
     *
     * @param densiteMurs     proportion de cases murées, entre 0 et 0,5
     * @param nbPastilles     nombre de pastilles à poser (au plus)
     * @param energiePastille énergie rendue par chaque pastille
     */
    public GenerateurSymetrique(double densiteMurs, int nbPastilles, int energiePastille) {
        if (densiteMurs < 0 || nbPastilles < 0 || energiePastille <= 0) {
            throw new IllegalArgumentException("paramètres de génération invalides");
        }
        this.densiteMurs = Math.min(densiteMurs, 0.5);
        this.nbPastilles = nbPastilles;
        this.energiePastille = energiePastille;
    }

    @Override
    public List<Position> generer(Grille grille, int nbJoueurs, Random hasard) {
        int cible = (int) (grille.nombreLignes() * grille.nombreColonnes() * densiteMurs);
        int poses = 0;
        int essais = 0;
        while (poses < cible && essais++ < 10 * cible) {
            Set<Position> groupe = symetriques(grille, positionAuHasard(grille, hasard));
            if (groupe.stream().noneMatch(grille::estMur)) {
                groupe.forEach(grille::placerMur);
                poses += groupe.size();
            }
        }
        List<Position> ancres = ancres(grille);
        List<Position> departs = new ArrayList<>(ancres.subList(0, Math.min(nbJoueurs, ancres.size())));
        departs.forEach(d -> OutilsGeneration.degager(grille, d));
        OutilsGeneration.garderLaPlusGrandeZone(grille);
        if (departs.size() < nbJoueurs || departs.stream().anyMatch(grille::estMur)) {
            // cas rare (petite grille ou beaucoup de joueurs) : placement générique
            departs = OutilsGeneration.departsEloignes(grille, nbJoueurs, hasard);
        }
        poserPastilles(grille, departs, hasard);
        return List.copyOf(departs);
    }

    /**
     * Une case et ses images par les symétries de la grille.
     *
     * @param grille la grille
     * @param p      la case
     * @return de 1 à 4 cases
     */
    static Set<Position> symetriques(Grille grille, Position p) {
        int ligne2 = grille.nombreLignes() - 1 - p.ligne();
        int colonne2 = grille.nombreColonnes() - 1 - p.colonne();
        Set<Position> groupe = new LinkedHashSet<>();
        groupe.add(p);
        groupe.add(new Position(ligne2, p.colonne()));
        groupe.add(new Position(p.ligne(), colonne2));
        groupe.add(new Position(ligne2, colonne2));
        return groupe;
    }

    /** Les départs symétriques, dans l'ordre d'attribution : coins opposés, puis milieux des bords. */
    private static List<Position> ancres(Grille grille) {
        int l = grille.nombreLignes() - 1;
        int c = grille.nombreColonnes() - 1;
        return List.of(new Position(0, 0), new Position(l, c), new Position(0, c), new Position(l, 0),
                new Position(l / 2, 0), new Position(l / 2, c), new Position(0, c / 2), new Position(l, c / 2));
    }

    private void poserPastilles(Grille grille, List<Position> departs, Random hasard) {
        int restantes = nbPastilles;
        int essais = 0;
        while (restantes > 0 && essais++ < ESSAIS_PASTILLES) {
            Set<Position> groupe = symetriques(grille, positionAuHasard(grille, hasard));
            boolean possible = groupe.size() <= restantes && groupe.stream().allMatch(q -> !grille.estMur(q)
                    && !grille.aPastille(q)
                    && departs.stream().allMatch(d -> GenerateurAleatoire.distance(d, q) >= DISTANCE_PASTILLES));
            if (possible) {
                groupe.forEach(q -> grille.ajouterPastille(q, energiePastille));
                restantes -= groupe.size();
            }
        }
        if (restantes > 0) {
            OutilsGeneration.semerPastilles(grille, restantes, energiePastille, departs, hasard);
        }
    }

    private static Position positionAuHasard(Grille grille, Random hasard) {
        return new Position(hasard.nextInt(grille.nombreLignes()), hasard.nextInt(grille.nombreColonnes()));
    }
}
