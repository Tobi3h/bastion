package bastion.modele.grille;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Le terrain du jeu ayant des dimensions et contenant des murs et pastilles d'énergie.
 *
 * <p>Les murs sont fixés à la création ; les pastilles disparaissent lorsqu'elles sont
 * ramassées.
 */
public final class Grille {

    private final int nombreLignes;
    private final int nombreColonnes;
    private final boolean[][] murs;
    private final Map<Position, Pastille> pastilles = new LinkedHashMap<>();

    /**
     * Crée une grille vide (sans mur ni pastille).
     *
     * @param nombreLignes   nombre de lignes (au moins 2)
     * @param nombreColonnes nombre de colonnes (au moins 2)
     */
    public Grille(int nombreLignes, int nombreColonnes) {
        if (nombreLignes < 2 || nombreColonnes < 2) {
            throw new IllegalArgumentException("grille trop petite : " + nombreLignes + "x" + nombreColonnes);
        }
        this.nombreLignes = nombreLignes;
        this.nombreColonnes = nombreColonnes;
        this.murs = new boolean[nombreLignes][nombreColonnes];
    }

    /**
     * Nombre de lignes de la grille.
     *
     * @return nombre de lignes
     */
    public int nombreLignes() {
        return nombreLignes;
    }

    /**
     * Nombre de colonnes de la grille.
     *
     * @return nombre de colonnes
     */
    public int nombreColonnes() {
        return nombreColonnes;
    }

    /**
     * Indique si une case appartient à la grille.
     *
     * @param p case
     * @return vrai si la case est dans la grille
     */
    public boolean estDedans(Position p) {
        return p.ligne() >= 0 && p.ligne() < nombreLignes
                && p.colonne() >= 0 && p.colonne() < nombreColonnes;
    }

    /**
     * Indique si une case est un mur. Une case hors grille compte comme un mur
     * on n'a donc pas besoin de tester les bords partout ailleurs.
     *
     * @param p case
     * @return vrai si la case est un mur ou hors de la grille
     */
    public boolean estMur(Position p) {
        return !estDedans(p) || murs[p.ligne()][p.colonne()];
    }

    /**
     * Pose un mur. La pastille éventuelle de la case disparaît : une pastille n'est jamais dans un mur.
     *
     * @param p case
     */
    public void placerMur(Position p) {
        exigerDedans(p);
        murs[p.ligne()][p.colonne()] = true;
        pastilles.remove(p);
    }

    /**
     * Retire le mur d'une case, qui devient libre.
     *
     * @param p case
     */
    public void retirerMur(Position p) {
        exigerDedans(p);
        murs[p.ligne()][p.colonne()] = false;
    }

    /**
     * Pose une pastille sur une case qui n'est pas un mur.
     *
     * @param p       case
     * @param energie énergie rendue par la pastille
     */
    public void ajouterPastille(Position p, int energie) {
        exigerDedans(p);
        if (estMur(p)) {
            throw new IllegalArgumentException("pastille sur un mur : " + p);
        }
        pastilles.put(p, new Pastille(p, energie));
    }

    /**
     * Indique si une pastille se trouve sur une case.
     *
     * @param p case
     * @return vrai s'il y a une pastille sur cette case
     */
    public boolean aPastille(Position p) {
        return pastilles.containsKey(p);
    }

    /**
     * Ramasse la pastille d'une case et elle disparaît de la grille.
     *
     * @param p case
     * @return l'énergie de la pastille ramassée, 0 s'il n'y en avait pas
     */
    public int ramasserPastille(Position p) {
        Pastille pastille = pastilles.remove(p);
        return pastille == null ? 0 : pastille.energie();
    }

    /**
     * Pastilles encore présentes sur la grille.
     *
     * @return les pastilles restantes (vue non modifiable)
     */
    public Collection<Pastille> pastilles() {
        return Collections.unmodifiableCollection(pastilles.values());
    }

    /**
     * Nombre de cases qui ne sont pas des murs.
     *
     * @return le nombre de cases libres
     */
    public int nombreCasesLibres() {
        int n = 0;
        for (boolean[] ligne : murs) {
            for (boolean estUnMur : ligne) {
                if (!estUnMur) {
                    n++;
                }
            }
        }
        return n;
    }

    private void exigerDedans(Position p) {
        if (!estDedans(p)) {
            throw new IllegalArgumentException("case hors grille : " + p);
        }
    }
}
