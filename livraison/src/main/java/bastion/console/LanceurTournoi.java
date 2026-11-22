package bastion.console;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.ia.StrategieAleatoire;
import bastion.ia.StrategieChasseur;
import bastion.ia.StrategieTacticien;
import bastion.ia.StrategieTactique;
import bastion.match.ParticipantTournoi;
import bastion.match.ResultatTournoi;
import bastion.match.Tournoi;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Programme en ligne de commande permettant de comparer les stratégies de robots sur un grand
 * nombre de parties (US21).
 *
 * <p>Usage : {@code java -jar bastion.jar --tournoi [nbParties] [strategies] [graine]}, par exemple
 * {@code --tournoi 300 chasseur,tacticien}. Sans liste, les quatre stratégies s'affrontent.
 */
public final class LanceurTournoi {

    /** Nombre de parties quand l'utilisateur ne le précise pas. */
    public static final int PARTIES_DEFAUT = 200;
    private static final long GRAINE_DEFAUT = 2026L;

    private LanceurTournoi() {
    }

    /**
     * Les participants désignés par une liste de noms séparés par des virgules.
     *
     * @param liste  par exemple {@code "chasseur,tacticien"} ; {@code null} ou vide : les quatre
     * @param config les règles du jeu, dont certains robots ont besoin
     * @return les participants, dans l'ordre de la liste
     * @throws IllegalArgumentException si un nom est inconnu ou s'il y a moins de deux stratégies
     */
    public static List<ParticipantTournoi> participants(String liste, ConfigurationJeu config) {
        // les stratégies connues, sous le nom (sans accent ni majuscule) qu'on tape en ligne de commande
        Map<String, ParticipantTournoi> strategies = new LinkedHashMap<>();
        strategies.put("aleatoire", new ParticipantTournoi("Aleatoire", StrategieAleatoire::new));
        strategies.put("tactique", new ParticipantTournoi("Tactique", StrategieTactique::new));
        strategies.put("chasseur", new ParticipantTournoi("Chasseur", () -> new StrategieChasseur(config)));
        strategies.put("tacticien", new ParticipantTournoi("Tacticien", () -> new StrategieTacticien(config)));
        if (liste == null || liste.isBlank()) {
            return List.copyOf(strategies.values());
        }
        List<ParticipantTournoi> choisis = new ArrayList<>();
        for (String nom : liste.split(",")) {
            ParticipantTournoi participant = strategies.get(normaliser(nom));
            if (participant == null) {
                throw new IllegalArgumentException("stratégie inconnue : " + nom.strip()
                        + " (possibles : " + String.join(", ", strategies.keySet()) + ")");
            }
            choisis.add(participant);
        }
        if (choisis.size() < 2) {
            throw new IllegalArgumentException("il faut au moins deux stratégies pour un tournoi");
        }
        return choisis;
    }

    /**
     * Joue un tournoi et en renvoie le bilan.
     *
     * @param config    les règles du jeu (taille de la grille, armes…)
     * @param nbParties nombre de parties
     * @param liste     les stratégies (voir {@link #participants(String, ConfigurationJeu)})
     * @param graine    graine du tournoi : la même graine rejoue les mêmes parties
     * @return le bilan : victoires de chaque stratégie et matchs nuls
     */
    public static ResultatTournoi jouer(ConfigurationJeu config, int nbParties, String liste, long graine) {
        return new Tournoi(config).jouer(participants(liste, config), nbParties, graine);
    }

    /**
     * Exécute un tournoi entre les quatre stratégies.
     *
     * @param args paramètres facultatifs : nombre de parties puis graine aléatoire
     */
    public static void main(String[] args) {
        int nbParties = args.length > 0 ? Integer.parseInt(args[0]) : PARTIES_DEFAUT;
        long graine = args.length > 1 ? Long.parseLong(args[1]) : GRAINE_DEFAUT;
        System.out.println(jouer(ChargeurConfiguration.charger(), nbParties, null, graine).resume());
    }

    private static String normaliser(String nom) {
        return Normalizer.normalize(nom.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
