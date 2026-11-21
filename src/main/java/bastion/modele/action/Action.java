package bastion.modele.action;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;

/**
 * Un coup joué par un combattant (pattern Command).
 *
 * <p>Un robot ou un joueur humain crée une action ; la partie vérifie qu'elle est
 * permise puis l'exécute. Il y aura une classe par coup du sujet :
 * déplacement, pose d'engin, tir, bouclier, attente.
 */
public interface Action {

    /**
     * Vérifie que le coup est permis (case libre, munitions restantes...).
     *
     * @param plateau la partie, en lecture
     * @param acteur  le combattant qui joue
     * @return vrai si le coup peut être exécuté
     */
    boolean estPermise(Plateau plateau, EtatCombattant acteur);

    /**
     * Exécute le coup en appelant les opérations du moteur.
     *
     * @param contexte le moteur
     * @param acteur   le combattant qui joue
     */
    void executer(ContexteAction contexte, EtatCombattant acteur);

    /**
     * Décrit le coup pour le journal, par exemple « se déplace vers le haut ».
     *
     * @return la description
     */
    String decrire();

    /**
     * Pourquoi l'action n'est pas permise, en une phrase lisible par le joueur.
     *
     * @param plateau l'état de la partie
     * @param acteur  le combattant qui voulait agir
     * @return la raison du refus
     */
    default String raisonRefus(Plateau plateau, EtatCombattant acteur) {
        return "action impossible : " + decrire();
    }
}
