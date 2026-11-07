package bastion.modele.evenement;

/**
 * Un écouteur de la partie (pattern Observer).
 *
 * <p>Les vues l'implémentent pour se mettre à jour. Grâce à lui, le modèle
 * prévient l'interface sans jamais la connaître.
 */
public interface EcouteurPartie {

    /**
     * Appelée par la partie après chaque changement.
     *
     * @param evenement ce qui vient de se passer
     */
    void evenementSurvenu(Evenement evenement);
}
