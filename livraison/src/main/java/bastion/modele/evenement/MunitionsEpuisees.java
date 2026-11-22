package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;

/**
 * Un combattant vient d'utiliser sa dernière munition d'une arme (tirs, mines ou bombes).
 *
 * <p>Seul ce combattant (et l'arbitre) l'apprend : « Bravo n'a plus de mines », annoncé à tous,
 * révélerait qu'il vient de poser une mine, même cachée.
 *
 * @param combattant le combattant
 * @param arme       « tirs », « mines » ou « bombes »
 */
public record MunitionsEpuisees(EtatCombattant combattant, String arme) implements Evenement {

    @Override
    public boolean estVisiblePar(int identifiantJoueur) {
        return identifiantJoueur == combattant.identifiant();
    }
}
