package bastion.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.ia.StrategieAleatoire;
import bastion.ia.StrategieTactique;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests du moteur de {@link Tournoi} entre intelligences artificielles.
 */
class TournoiTest {

    @Test
    void leNombreTotalDeResultatsEgaleLeNombreDeParties() {
        Tournoi tournoi = new Tournoi(ConfigurationJeu.creerParDefaut());
        List<ParticipantTournoi> participants = List.of(
                new ParticipantTournoi("BotA", StrategieAleatoire::new),
                new ParticipantTournoi("BotB", StrategieAleatoire::new));

        ResultatTournoi resultat = tournoi.jouer(participants, 20, 123L);

        int total = resultat.victoiresDe("BotA") + resultat.victoiresDe("BotB") + resultat.matchsNuls();
        assertEquals(20, total);
        assertTrue(resultat.resume().contains("20 parties"));
    }

    @Test
    void avecLaMemeGraineLeTournoiDonneExactementLesMemesResultats() {
        Tournoi tournoi = new Tournoi(ConfigurationJeu.creerParDefaut());
        List<ParticipantTournoi> participants = List.of(
                new ParticipantTournoi("Tactique", StrategieTactique::new),
                new ParticipantTournoi("Aleatoire", StrategieAleatoire::new));

        ResultatTournoi r1 = tournoi.jouer(participants, 15, 999L);
        ResultatTournoi r2 = tournoi.jouer(participants, 15, 999L);

        assertEquals(r1, r2);
    }

    @Test
    void laStrategieTactiqueDomineLaStrategieAleatoireSurUnGrandNombreDeParties() {
        Tournoi tournoi = new Tournoi(ConfigurationJeu.creerParDefaut());
        List<ParticipantTournoi> participants = List.of(
                new ParticipantTournoi("Tactique", StrategieTactique::new),
                new ParticipantTournoi("Aleatoire", StrategieAleatoire::new));

        ResultatTournoi resultat = tournoi.jouer(participants, 100, 42L);

        assertTrue(resultat.victoiresDe("Tactique") > resultat.victoiresDe("Aleatoire"),
                "La stratégie tactique devrait gagner plus souvent : " + resultat.resume());
    }

    @Test
    void refuseMoinsDeDeuxParticipantsOuDesNomsIdentiques() {
        Tournoi tournoi = new Tournoi(ConfigurationJeu.creerParDefaut());
        ParticipantTournoi p1 = new ParticipantTournoi("Solo", StrategieAleatoire::new);
        ParticipantTournoi p2 = new ParticipantTournoi("Solo", StrategieTactique::new);

        assertThrows(IllegalArgumentException.class, () -> tournoi.jouer(List.of(p1), 5, 1L));
        assertThrows(IllegalArgumentException.class, () -> tournoi.jouer(List.of(p1, p2), 5, 1L));
        assertThrows(IllegalArgumentException.class, () -> tournoi.jouer(List.of(p1,
                new ParticipantTournoi("Autre", StrategieAleatoire::new)), 0, 1L));
    }
}