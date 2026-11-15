package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;

/**
 * L'action « attendre » : le combattant ne fait rien ce tour-ci.
 *
 * <p>Elle est toujours permise et ne coûte aucune énergie. C'est aussi l'action qu'un
 * combattant peut choisir quand aucune autre n'est possible.
 */
public final class Passer implements Action {

    @Override
    public boolean estPermise(Plateau plateau, EtatCombattant acteur) {
        return true;
    }

    @Override
    public void executer(ContexteAction contexte, EtatCombattant acteur) {
        contexte.passer(acteur);
    }

    @Override
    public String decrire() {
        return "attend";
    }
}
