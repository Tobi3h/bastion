package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Un combattant vu de l'extérieur, en lecture seule.
 *
 * <p>Les vues et les robots ne manipulent que ce type : ils peuvent lire l'énergie
 * ou la position, mais pas les modifier. Seul le moteur modifie un combattant.
 */
public interface EtatCombattant {

    /**
     * Identifiant unique du combattant.
     *
     * @return l'identifiant
     */
    int identifiant();

    /**
     * Nom affiché.
     *
     * @return le nom
     */
    String nom();

    /**
     * Énergie restante ; le combattant est éliminé quand elle atteint 0 ou moins.
     *
     * @return l'énergie
     */
    int energie();

    /**
     * Case occupée.
     *
     * @return la position
     */
    Position position();

    /**
     * Indique si le combattant est encore en jeu.
     *
     * @return vrai tant qu'il n'est pas éliminé
     */
    boolean estVivant();

    /**
     * Indique si le bouclier est actif.
     *
     * @return vrai si le combattant est protégé jusqu'à son prochain tour
     */
    boolean aBouclier();

    /**
     * Mines restantes.
     *
     * @return le nombre de mines
     */
    int mines();

    /**
     * Bombes restantes.
     *
     * @return le nombre de bombes
     */
    int bombes();

    /**
     * Tirs restants.
     *
     * @return le nombre de tirs
     */
    int tirs();

    /**
     * Le type du combattant (Soldat, Sapeur...), choisi par la fabrique qui l'a recruté.
     *
     * @return le nom du type
     */
    default String type() {
        return "Combattant";
    }

    /**
     * L'énergie du combattant au début de la partie (celle de son type) : la vue s'en sert pour
     * afficher la part d'énergie qui lui reste.
     *
     * @return l'énergie de départ
     */
    default int energieInitiale() {
        return energie();
    }

    /**
     * Portée du tir de ce combattant : un tir touche les cases à une distance strictement inférieure.
     *
     * @return la portée, ou 0 si c'est celle de la configuration de la partie qui s'applique
     */
    default int portee() {
        return 0;
    }

    /**
     * Armure de ce combattant : la part des dégâts qu'elle absorbe.
     *
     * @return un pourcentage entre 0 et 90
     */
    default int armure() {
        return 0;
    }
}
