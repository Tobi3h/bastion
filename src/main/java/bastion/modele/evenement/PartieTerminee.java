package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import java.util.Optional;

/**
 * La partie est terminée.
 *
 * @param vainqueurOuNull vainqueur, ou {@code null} en cas d'égalité
 * @param nombreTours     nombre de tours joués
 */
public record PartieTerminee(EtatCombattant vainqueurOuNull, int nombreTours) implements Evenement {

    /**
     * Le vainqueur, s'il y en a un.
     *
     * @return le vainqueur, ou vide en cas d'égalité
     */
    public Optional<EtatCombattant> vainqueur() {
        return Optional.ofNullable(vainqueurOuNull);
    }
}
