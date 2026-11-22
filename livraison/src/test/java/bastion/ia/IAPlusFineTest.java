package bastion.ia;

import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.match.ParticipantTournoi;
import bastion.match.ResultatTournoi;
import bastion.match.Tournoi;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** Critère retenu : une IA plus fine bat l'aléatoire dans plus de 2 parties sur 3 (60 parties). */
class IAPlusFineTest {

    private static final ConfigurationJeu CONFIG = ConfigurationJeu.creerParDefaut();

    private static double tauxContreAleatoire(String nom, Supplier<StrategieRobot> fine) {
        ResultatTournoi r = new Tournoi(CONFIG).jouer(List.of(
                new ParticipantTournoi(nom, fine),
                new ParticipantTournoi("Aleatoire", StrategieAleatoire::new)), 60, 2026L);
        return (double) r.victoiresDe(nom) / r.nombreParties();
    }

    @Test
    void leTacticienBatLAleatoirePlusDeDeuxFoisSurTrois() {
        double taux = tauxContreAleatoire("Tacticien", () -> new StrategieTacticien(CONFIG));
        assertTrue(taux > 2.0 / 3, "taux de victoire : " + taux);
    }

    @Test
    void leChasseurBatLAleatoirePlusDeDeuxFoisSurTrois() {
        double taux = tauxContreAleatoire("Chasseur", () -> new StrategieChasseur(CONFIG));
        assertTrue(taux > 2.0 / 3, "taux de victoire : " + taux);
    }
}
