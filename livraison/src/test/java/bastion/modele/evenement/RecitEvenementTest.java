package bastion.modele.evenement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.combattant.CombattantBase;
import bastion.modele.engin.Engin;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests du récit des événements, partagé par la console et le journal de l'interface. */
class RecitEvenementTest {

    private static final CombattantBase ADA = new CombattantBase(3, "Ada", new Position(1, 2), 50, 1, 1, 1);

    @Test
    void chaqueEvenementMarquantEstRaconte() {
        assertEquals(Optional.of("Ada se déplace en C2"),
                RecitEvenement.decrire(new CombattantDeplace(ADA, new Position(0, 2), new Position(1, 2))));
        assertEquals(Optional.of("— Tour 4 —"), RecitEvenement.decrire(new TourCommence(4)));
        assertEquals(Optional.of("Ada pose une mine cachée en D2"), RecitEvenement.decrire(
                new EnginPose(ADA, new Engin(new Position(1, 3), 3, false, false, 3))));
        assertEquals(Optional.of("Le bouclier de Ada encaisse le coup"),
                RecitEvenement.decrire(new AttaqueBloquee(ADA)));
        assertTrue(RecitEvenement.decrire(new PartieTerminee(ADA, 12)).orElseThrow().contains("victoire de Ada"));
        assertTrue(RecitEvenement.decrire(new TirEffectue(ADA, true, List.of(), List.of())).orElseThrow()
                .endsWith("dans le vide"));
    }

    @Test
    void leTourDUnCombattantNEstPasRaconteMaisDesigneSonActeur() {
        assertTrue(RecitEvenement.decrire(new TourDuCombattant(ADA, 1)).isEmpty());
        assertEquals(3, RecitEvenement.acteur(new TourDuCombattant(ADA, 1)).orElseThrow().identifiant());
        assertTrue(RecitEvenement.acteur(new TourCommence(1)).isEmpty());
    }
}
