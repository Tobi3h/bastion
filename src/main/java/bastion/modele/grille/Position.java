package bastion.modele.grille;

/**
 * Une case de la grille, repérée par sa ligne et sa colonne.
 *
 * <p>Immuable : pour « bouger », on crée une nouvelle position.
 * La story US02 ajoutera les calculs (case voisine, distance...).
 *
 * @param ligne   ligne, 0 en haut
 * @param colonne colonne, 0 à gauche
 */
public record Position(int ligne, int colonne) {
}
