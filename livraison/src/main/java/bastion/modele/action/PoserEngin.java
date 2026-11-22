package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;

/**
 * L'action « poser une mine ou une bombe » sur l'une des 8 cases voisines.
 *
 * <p>Permise si le combattant est vivant, qu'il lui reste la munition voulue, et que la case
 * visée est voisine, n'est pas un mur, n'est occupée par personne et ne contient pas déjà un engin.
 */
public final class PoserEngin implements Action {

    private final Position cible;
    private final boolean bombe;
    private final boolean visiblePourTous;

    /**
     * Crée une pose d'engin.
     *
     * @param cible           la case visée, parmi les 8 voisines
     * @param bombe           vrai pour une bombe, faux pour une mine
     * @param visiblePourTous vrai si tous le voient, faux si seul le poseur le voit
     */
    public PoserEngin(Position cible, boolean bombe, boolean visiblePourTous) {
        this.cible = cible;
        this.bombe = bombe;
        this.visiblePourTous = visiblePourTous;
    }

    /**
     * La case visée.
     *
     * @return la case
     */
    public Position cible() {
        return cible;
    }

    /**
     * Le type d'engin.
     *
     * @return vrai pour une bombe, faux pour une mine
     */
    public boolean estBombe() {
        return bombe;
    }

    /**
     * La visibilité choisie par le poseur.
     *
     * @return vrai si tous verront l'engin
     */
    public boolean estVisiblePourTous() {
        return visiblePourTous;
    }

    @Override
    public boolean estPermise(Plateau plateau, EtatCombattant acteur) {
        boolean resteMunition = bombe ? acteur.bombes() > 0 : acteur.mines() > 0;
        return acteur.estVivant()
                && resteMunition
                && acteur.position().voisines8().contains(cible)
                && !plateau.estMur(cible)
                && plateau.combattantEn(cible).isEmpty()
                && aucunEnginEn(plateau, cible);
    }

    @Override
    public void executer(ContexteAction contexte, EtatCombattant acteur) {
        contexte.poserEngin(acteur, cible, bombe, visiblePourTous);
    }

    @Override
    public String decrire() {
        return (bombe ? "pose une bombe" : "pose une mine")
                + (visiblePourTous ? " visible" : " cachée")
                + " en " + cible.libelle();
    }

    private static boolean aucunEnginEn(Plateau plateau, Position position) {
        for (EtatEngin engin : plateau.engins()) {
            if (engin.position().equals(position)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String raisonRefus(Plateau plateau, EtatCombattant acteur) {
        if ((bombe ? acteur.bombes() : acteur.mines()) == 0) {
            return acteur.nom() + " n'a plus de " + (bombe ? "bombes" : "mines");
        }
        return Action.super.raisonRefus(plateau, acteur);
    }
}
