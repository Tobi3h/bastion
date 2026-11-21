package bastion.console;

import bastion.config.ChargeurConfiguration;
import bastion.ia.StrategieAleatoire;
import bastion.ia.StrategieTactique;
import bastion.match.ParticipantTournoi;
import bastion.match.ResultatTournoi;
import bastion.match.Tournoi;
import java.util.List;

/**
 * Programme en ligne de commande permettant de comparer les stratégies de robots sur un grand
 * nombre de parties.
 *
 * <p>Usage : {@code java -cp bastion.jar bastion.console.LanceurTournoi [nbParties] [graine]}
 */
public final class LanceurTournoi {

    private static final int PARTIES_DEFAUT = 200;
    private static final long GRAINE_DEFAUT = 2026L;

    private LanceurTournoi() {
    }

    /**
     * Exécute un tournoi comparant {@link StrategieTactique} et {@link StrategieAleatoire}.
     *
     * @param args paramètres facultatifs : nombre de parties puis graine aléatoire
     */
    public static void main(String[] args) {
        int nbParties = args.length > 0 ? Integer.parseInt(args[0]) : PARTIES_DEFAUT;
        long graine = args.length > 1 ? Long.parseLong(args[1]) : GRAINE_DEFAUT;

        List<ParticipantTournoi> participants = List.of(
                new ParticipantTournoi("Tactique", StrategieTactique::new),
                new ParticipantTournoi("Aleatoire", StrategieAleatoire::new));

        Tournoi tournoi = new Tournoi(ChargeurConfiguration.charger());
        ResultatTournoi resultat = tournoi.jouer(participants, nbParties, graine);
        System.out.println(resultat.resume());
    }
}