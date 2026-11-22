package bastion.modele.evenement;

/**
 * Quelque chose qui vient de se passer dans la partie (déplacement, tir, explosion...).
 * Par défaut un événement est public ; un événement qui révèle un engin caché redéfinit estVisiblePar.
 * <p>Chaque règle du jeu annonce ses propres événements (par exemple « combattant déplacé »).
 */
public interface Evenement {
    /**
     * Indique si cet événement est visible par un joueur.
     *
     * @param identifiantJoueur identifiant du joueur
     * @return true si l'événement est visible
     */
    default boolean estVisiblePar(int identifiantJoueur) {
        return true;
    }
}
