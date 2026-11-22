package bastion.modele.evenement;

/**
 * Un nouveau tour de jeu commence.
 *
 * @param numero numéro du tour (à partir de 1)
 */
public record TourCommence(int numero) implements Evenement {
}
