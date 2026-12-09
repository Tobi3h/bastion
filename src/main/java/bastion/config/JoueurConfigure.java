package bastion.config;

import java.util.Locale;
import java.util.Objects;

/**
 * Un joueur tel que le décrit le paramétrage : son nom, le type de son combattant et son pilote.
 *
 * <p>Dans le fichier {@code bastion.properties}, un joueur s'écrit {@code nom:type:pilote}, par exemple
 * {@code Atlas:colosse:chasseur}.
 *
 * @param nom    nom affiché du combattant
 * @param type   identifiant du type : {@code colosse}, {@code soldat}, {@code tireur} ou {@code sapeur}
 * @param pilote identifiant du pilote : {@code humain}, {@code aleatoire}, {@code chasseur}, {@code tactique}
 *               ou {@code tacticien}
 */
public record JoueurConfigure(String nom, String type, String pilote) {

    /** Identifiant du pilote humain. */
    public static final String HUMAIN = "humain";

    /**
     * Valide et normalise la description (identifiants en minuscules, nom sans espaces autour).
     *
     * @param nom    nom affiché
     * @param type   identifiant du type
     * @param pilote identifiant du pilote
     */
    public JoueurConfigure {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(pilote, "pilote");
        nom = nom.trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("le nom du joueur ne peut pas être vide");
        }
        type = type.trim().toLowerCase(Locale.ROOT);
        pilote = pilote.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Indique si ce joueur est piloté par un humain.
     *
     * @return vrai pour un pilote humain
     */
    public boolean estHumain() {
        return HUMAIN.equals(pilote);
    }

    /**
     * Le même joueur avec un autre pilote.
     *
     * @param autrePilote identifiant du nouveau pilote
     * @return une nouvelle description
     */
    public JoueurConfigure avecPilote(String autrePilote) {
        return new JoueurConfigure(nom, type, autrePilote);
    }

    /**
     * La description au format du fichier de paramétrage.
     *
     * @return {@code nom:type:pilote}
     */
    public String enTexte() {
        return nom + ":" + type + ":" + pilote;
    }
}
