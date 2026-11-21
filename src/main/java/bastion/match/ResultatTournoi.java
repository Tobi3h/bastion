package bastion.match;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Bilan statistique d'un tournoi entre intelligences artificielles.
 *
 * @param nombreParties nombre total de parties disputées
 * @param victoires     nombre de victoires associées au nom de chaque participant
 * @param matchsNuls    nombre de parties terminées sans vainqueur (limite de tours ou double KO)
 */
public record ResultatTournoi(int nombreParties, Map<String, Integer> victoires, int matchsNuls) {

    /**
     * Copie défensive des victoires.
     */
    public ResultatTournoi {
        Objects.requireNonNull(victoires, "victoires");
        victoires = Map.copyOf(new LinkedHashMap<>(victoires));
    }

    /**
     * Retourne le nombre de victoires d'un participant donné.
     *
     * @param nomParticipant nom du participant
     * @return nombre de victoires (0 si inconnu)
     */
    public int victoiresDe(String nomParticipant) {
        return victoires.getOrDefault(nomParticipant, 0);
    }

    /**
     * Calcule le taux de victoire (en pourcentage entre 0 et 100) d'un participant.
     *
     * @param nomParticipant nom du participant
     * @return taux de victoire en pourcentage
     */
    public double tauxVictoire(String nomParticipant) {
        if (nombreParties <= 0) {
            return 0.0;
        }
        return (100.0 * victoiresDe(nomParticipant)) / nombreParties;
    }

    /**
     * Formate un résumé textuel lisible des résultats du tournoi.
     *
     * @return bilan prêt à afficher dans la console
     */
    public String resume() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Résultats du tournoi (").append(nombreParties).append(" parties) ===\n");
        for (Map.Entry<String, Integer> entree : victoires.entrySet()) {
            sb.append(String.format("- %-15s : %d victoires (%.1f %%)%n",
                    entree.getKey(), entree.getValue(), tauxVictoire(entree.getKey())));
        }
        sb.append(String.format("- Matchs nuls     : %d (%.1f %%)%n",
                matchsNuls, nombreParties > 0 ? (100.0 * matchsNuls) / nombreParties : 0.0));
        return sb.toString();
    }
}