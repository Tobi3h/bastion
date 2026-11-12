package bastion.modele.partie;

import bastion.modele.combattant.EtatCombattant;
import java.util.List;

/**
 * Décide dans quel ordre les combattants jouent pendant un tour.
 *
 * <p>Au début de chaque tour, la partie donne la liste des combattants vivants à sa stratégie,
 * qui la renvoie rangée dans l'ordre de passage. Changer de stratégie change la règle
 * sans toucher au moteur.
 */
public interface StrategieOrdre {

    /**
     * Range les combattants dans leur ordre de passage pour ce tour.
     *
     * <p>Le type {@code C} permet de récupérer une liste du même type que celle reçue :
     * si la partie donne des {@code Combattant}, elle récupère des {@code Combattant}.
     *
     * @param <C>     type des combattants
     * @param vivants combattants encore en jeu (cette liste n'est pas modifiée)
     * @return une nouvelle liste contenant les mêmes combattants, dans l'ordre de passage
     */
    <C extends EtatCombattant> List<C> ordonner(List<C> vivants);
}
