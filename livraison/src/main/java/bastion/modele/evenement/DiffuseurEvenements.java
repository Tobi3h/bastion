
package bastion.modele.evenement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Diffuse les événements de la partie aux écouteurs inscrits.
 *
 * <p>Cette classe applique le patron Observer.
 * Le modèle peut notifier ses écouteurs sans connaître leur implémentation.
 */
public final class DiffuseurEvenements {

    private final List<EcouteurPartie> ecouteurs = new ArrayList<>();

    /**
     * Inscrit un nouvel écouteur.
     *
     * @param ecouteur l'écouteur à inscrire
     */
    public void ajouter(EcouteurPartie ecouteur) {
        Objects.requireNonNull(ecouteur, "L'écouteur ne peut pas être nul");

        if (!ecouteurs.contains(ecouteur)) {
            ecouteurs.add(ecouteur);
        }
    }

    /**
     * Retire un écouteur.
     *
     * @param ecouteur l'écouteur à retirer
     */
    public void retirer(EcouteurPartie ecouteur) {
        Objects.requireNonNull(ecouteur, "L'écouteur ne peut pas être nul");
        ecouteurs.remove(ecouteur);
    }

    /**
     * Notifie tous les écouteurs inscrits.
     *
     * @param evenement l'événement survenu
     */
    public void notifier(Evenement evenement) {
        Objects.requireNonNull(evenement, "L'événement ne peut pas être nul");

        for (EcouteurPartie ecouteur : List.copyOf(ecouteurs)) {
            if (ecouteurs.contains(ecouteur)) {
                ecouteur.evenementSurvenu(evenement);
            }
        }
    }
    /**
     * Nombre d'écouteurs actuellement abonnés.
     *
     * @return le nombre d'écouteurs
     */
    public int nombreEcouteurs() {
        return ecouteurs.size();
    }
}
