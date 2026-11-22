package bastion.match;

import bastion.ia.StrategieRobot;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Définit un concurrent inscrit à un tournoi entre intelligences artificielles.
 *
 * @param nom                nom affiché du concurrent (par exemple {@code "Tactique"})
 * @param fabriqueStrategie  fournisseur créant une instance neuve de stratégie à chaque partie
 */
public record ParticipantTournoi(String nom, Supplier<StrategieRobot> fabriqueStrategie) {

    /**
     * Valide les paramètres du participant.
     */
    public ParticipantTournoi {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(fabriqueStrategie, "fabriqueStrategie");
        if (nom.isBlank()) {
            throw new IllegalArgumentException("le nom d'un participant ne peut pas être vide");
        }
    }
}