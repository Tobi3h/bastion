package bastion.modele.partie;

import bastion.modele.combattant.EtatCombattant;
import java.util.ArrayList;
import java.util.List;

/**
 * Ordre de passage fixe, les combattants jouent toujours par identifiant croissant
 * (le combattant 1, puis le 2, puis le 3…), à chaque tour.
 */
public final class OrdreFixe implements StrategieOrdre {

    @Override
    public <C extends EtatCombattant> List<C> ordonner(List<C> vivants) {
        List<C> ordre = new ArrayList<>(vivants);
        ordre.sort((a, b) -> Integer.compare(a.identifiant(), b.identifiant()));
        return ordre;
    }
}
