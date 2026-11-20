package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;

/**
 * L'action « activer le bouclier » protégeant des tirs et des bombes pendant un tour complet (pattern Command).
 *
 * <p>Permise si le combattant est encore en jeu et que son bouclier n'est pas déjà actif.
 * Le coût en énergie est prélevé à l'exécution et le bouclier expirera au début de son prochain tour.
 */
public final class ActiverBouclier implements Action {

    @Override
    public boolean estPermise(Plateau plateau, EtatCombattant acteur) {
        return acteur.estVivant() && !acteur.aBouclier();
    }

    @Override
    public void executer(ContexteAction contexte, EtatCombattant acteur) {
        contexte.activerBouclier(acteur);
    }

    @Override
    public String decrire() {
        return "active son bouclier";
    }
}
