package bastion.modele.grille;

/**
 * Pastille d'énergie posée sur la grille ; elle est consommée par le premier combattant
 * qui se place dessus.
 *
 * @param position case occupée
 * @param energie   énergie rendue
 */
public record Pastille(Position position, int energie) {
}

