package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;

/**
 * Un combattant vient de poser une mine ou une bombe (US11).
 *
 * <p>Si l'engin est caché, seul son poseur reçoit cet événement : le proxy de chaque joueur le
 * filtre grâce à {@link #estVisiblePar(int)}.
 *
 * @param poseur le combattant qui a posé l'engin
 * @param engin  l'engin posé
 */
public record EnginPose(EtatCombattant poseur, EtatEngin engin) implements Evenement {

    @Override
    public boolean estVisiblePar(int identifiantJoueur) {
        return engin.estVisiblePar(identifiantJoueur);
    }
}
