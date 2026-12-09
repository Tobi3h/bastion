package bastion.modele.plateau;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.grille.Position;
import java.util.List;
import java.util.Optional;

/**
 * Tout ce qu'on peut lire d'une partie, sans pouvoir la modifier.
 *
 * <p>Implémentée par la partie réelle (vue complète) et par le proxy
 * d'un joueur, qui cache les engins que ce joueur ne doit pas voir.
 * Les vues et les robots ne connaissent que cette interface.
 */
public interface Plateau {

    /**
     * Nombre de lignes de la grille.
     *
     * @return le nombre de lignes
     */
    int nombreLignes();

    /**
     * Nombre de colonnes de la grille.
     *
     * @return le nombre de colonnes
     */
    int nombreColonnes();

    /**
     * Indique si une case est un mur ; une case hors de la grille compte comme un mur.
     *
     * @param position la case
     * @return vrai si on ne peut ni y aller ni tirer à travers
     */
    boolean estMur(Position position);

    /**
     * Indique si une pastille d'énergie se trouve sur une case.
     *
     * @param position la case
     * @return vrai s'il y a une pastille
     */
    boolean aPastille(Position position);

    /**
     * Tous les combattants, éliminés compris.
     *
     * @return la liste des combattants
     */
    List<EtatCombattant> combattants();

    /**
     * Le combattant vivant présent sur une case.
     *
     * @param position la case
     * @return le combattant, ou vide si la case est inoccupée
     */
    Optional<EtatCombattant> combattantEn(Position position);

    /**
     * Les engins que l'observateur a le droit de voir.
     *
     * @return tous les engins pour la partie réelle, seulement les visibles pour un proxy
     */
    List<EtatEngin> engins();

    /**
     * Numéro du tour de jeu en cours.
     *
     * @return 0 avant le début, puis 1, 2, 3...
     */
    int numeroTour();

    /**
     * Le combattant qui doit jouer maintenant.
     *
     * @return le combattant, ou vide si la partie n'a pas commencé ou est finie
     */
    Optional<EtatCombattant> combattantCourant();

    /**
     * L'ordre de passage du tour en cours, éliminés compris.
     *
     * @return les combattants dans l'ordre où ils jouent ce tour-ci (vide avant le début)
     */
    default List<EtatCombattant> ordreDuTour() {
        return List.of();
    }

    /**
     * Indique si la partie est terminée.
     *
     * @return vrai s'il reste au plus un survivant
     */
    boolean estTerminee();

    /**
     * Le vainqueur, une fois la partie terminée.
     *
     * @return le dernier survivant, ou vide (partie en cours ou aucun survivant)
     */
    Optional<EtatCombattant> vainqueur();

    /**
     * Abonne un écouteur, qui sera prévenu de chaque changement.
     *
     * @param ecouteur l'écouteur
     */
    void ajouterEcouteur(EcouteurPartie ecouteur);

    /**
     * Désabonne un écouteur.
     *
     * @param ecouteur l'écouteur
     */
    void retirerEcouteur(EcouteurPartie ecouteur);
}
