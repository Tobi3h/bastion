package bastion.modele.partie;

import bastion.modele.combattant.EtatCombattant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Ordre de passage aléatoire (US19, pattern Strategy).
 *
 * <p>À chaque tour, l'ordre des combattants vivants est tiré au sort grâce à une permutation
 * pseudo-aléatoire ({@link Collections#shuffle}). Une graine peut être fournie pour rendre
 * la partie exactement reproductible.
 */
public final class OrdreAleatoire implements StrategieOrdre {

    private final Random generateur;

    /**
     * Crée une stratégie d'ordre aléatoire avec un générateur par défaut.
     */
    public OrdreAleatoire() {
        this(new Random());
    }

    /**
     * Crée une stratégie d'ordre aléatoire avec une graine fixe (utile pour les tests et le débogage).
     *
     * @param graine la graine du générateur aléatoire
     */
    public OrdreAleatoire(long graine) {
        this(new Random(graine));
    }

    /**
     * Crée une stratégie d'ordre aléatoire en injectant le générateur.
     *
     * @param generateur le générateur pseudo-aléatoire
     */
    public OrdreAleatoire(Random generateur) {
        this.generateur = Objects.requireNonNull(generateur, "generateur");
    }

    @Override
    public <C extends EtatCombattant> List<C> ordonner(List<C> vivants) {
        Objects.requireNonNull(vivants, "vivants");
        List<C> ordre = new ArrayList<>(vivants);
        Collections.shuffle(ordre, generateur);
        return ordre;
    }
}
