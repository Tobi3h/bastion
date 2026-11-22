package bastion.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.match.ParticipantTournoi;
import java.util.List;
import org.junit.jupiter.api.Test;

class LanceurTournoiTest {

    private static final ConfigurationJeu CONFIG = ConfigurationJeu.creerParDefaut();

    private static List<String> noms(List<ParticipantTournoi> participants) {
        return participants.stream().map(ParticipantTournoi::nom).toList();
    }

    @Test
    void sansListeLesQuatreStrategiesParticipent() {
        assertEquals(List.of("Aleatoire", "Tactique", "Chasseur", "Tacticien"),
                noms(LanceurTournoi.participants(null, CONFIG)));
    }

    @Test
    void laListeChoisitLesStrategiesSansTenirCompteDesMajusculesNiDesAccents() {
        assertEquals(List.of("Tacticien", "Aleatoire"),
                noms(LanceurTournoi.participants("TACTICIEN, aléatoire", CONFIG)));
    }

    @Test
    void uneStrategieInconnueEstRefuseeAvecLaListeDesNomsPossibles() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> LanceurTournoi.participants("chasseur,ninja", CONFIG));
        assertTrue(e.getMessage().contains("ninja"));
        assertTrue(e.getMessage().contains("tacticien"));
    }

    @Test
    void ilFautAuMoinsDeuxStrategies() {
        assertThrows(IllegalArgumentException.class, () -> LanceurTournoi.participants("chasseur", CONFIG));
    }
}
