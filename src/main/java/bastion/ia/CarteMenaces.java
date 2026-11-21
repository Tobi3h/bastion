package bastion.ia;

import bastion.modele.grille.Position;

/**
 * Les dégâts qu'un robot risque sur chaque case.
 *
 * <p>Deux couches : ce que le bouclier arrête (tirs, bombes) et ce qu'il n'arrête pas (mines).
 * Une case qui contient une mine connue ou suspecte est un « piège » : on n'y marche pas.
 */
public final class CarteMenaces {

    private final double[][] parable;
    private final double[][] imparable;

    CarteMenaces(int lignes, int colonnes) {
        parable = new double[lignes][colonnes];
        imparable = new double[lignes][colonnes];
    }

    private boolean dedans(Position p) {
        return p.ligne() >= 0 && p.ligne() < parable.length && p.colonne() >= 0 && p.colonne() < parable[0].length;
    }

    void ajouterParable(Position p, double degats) {
        if (dedans(p)) {
            parable[p.ligne()][p.colonne()] += degats;
        }
    }

    void ajouterPiege(Position p, double degats) {
        if (dedans(p)) {
            imparable[p.ligne()][p.colonne()] += degats;
        }
    }

    /**
     * Le danger total d'une case.
     *
     * @param p        la case
     * @param bouclier vrai si l'on compte sur son bouclier
     * @return les dégâts estimés
     */
    public double danger(Position p, boolean bouclier) {
        return dedans(p) ? (bouclier ? 0 : parable[p.ligne()][p.colonne()]) + imparable[p.ligne()][p.colonne()] : 0;
    }

    /**
     * Le danger que le bouclier peut arrêter.
     *
     * @param p la case
     * @return les dégâts estimés
     */
    public double dangerParable(Position p) {
        return dedans(p) ? parable[p.ligne()][p.colonne()] : 0;
    }

    /**
     * Indique si une case cache un engin connu ou suspect.
     *
     * @param p la case
     * @return vrai si c'est un piège
     */
    public boolean estPiege(Position p) {
        return dedans(p) && imparable[p.ligne()][p.colonne()] > 0;
    }
}
