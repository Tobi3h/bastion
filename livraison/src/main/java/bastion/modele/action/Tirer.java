package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;

/**
 * L'action « tirer » sur la ligne (tir horizontal) ou sur la colonne (tir vertical) du combattant.
 *
 * <p>Permise seulement si le combattant est vivant et qu'il lui reste au moins un tir.
 * La règle du tir (portée, murs, dégâts, munition consommée) est appliquée par le moteur.
 */
public final class Tirer implements Action {

    private final boolean horizontal;

    /**
     * Crée un tir.
     *
     * @param horizontal vrai pour un tir sur la ligne, faux pour un tir sur la colonne
     */
    public Tirer(boolean horizontal) {
        this.horizontal = horizontal;
    }

    /**
     * Indique le sens du tir.
     *
     * @return vrai pour un tir horizontal, faux pour un tir vertical
     */
    public boolean estHorizontal() {
        return horizontal;
    }

    @Override
    public boolean estPermise(Plateau plateau, EtatCombattant acteur) {
        return acteur.estVivant() && acteur.tirs() > 0;
    }

    @Override
    public void executer(ContexteAction contexte, EtatCombattant acteur) {
        contexte.tirer(acteur, horizontal);
    }

    @Override
    public String decrire() {
        return horizontal ? "tire horizontalement" : "tire verticalement";
    }

    @Override
    public String raisonRefus(Plateau plateau, EtatCombattant acteur) {
        if (acteur.tirs() == 0) {
            return acteur.nom() + " n'a plus de " + "tirs";
        }
        return Action.super.raisonRefus(plateau, acteur);
    }
}
