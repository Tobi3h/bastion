package bastion.ia;

import bastion.modele.action.Action;
import bastion.modele.action.PoserEngin;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import java.util.HashSet;
import java.util.Set;

/**
 * La mémoire de déduction d'un robot.
 *
 * <p>Un robot ne voit pas les mines cachées des autres. Mais si sa pose sur une case qui semblait
 * libre échoue (sa munition n'a pas baissé), c'est qu'une mine invisible s'y trouve : la case
 * devient suspecte et il l'évitera. Il n'utilise que des informations légitimes.
 */
final class Soupcons {

    private PoserEngin dernierePose;
    private int munitionsAvant;
    private final Set<Position> suspectes = new HashSet<>();

    /** À appeler au début de chaque décision : tire les conclusions du coup précédent. */
    void mettreAJour(EtatCombattant moi) {
        if (dernierePose != null && munitions(moi, dernierePose) == munitionsAvant) {
            suspectes.add(dernierePose.cible());
        }
        dernierePose = null;
    }

    /** Retient le coup joué, pour vérifier au tour suivant s'il a réussi. */
    Action retenir(Action coup, EtatCombattant moi) {
        if (coup instanceof PoserEngin pose) {
            dernierePose = pose;
            munitionsAvant = munitions(moi, pose);
        }
        return coup;
    }

    Set<Position> suspectes() {
        return Set.copyOf(suspectes);
    }

    private static int munitions(EtatCombattant moi, PoserEngin pose) {
        return pose.estBombe() ? moi.bombes() : moi.mines();
    }
}
