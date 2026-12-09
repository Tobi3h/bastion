package bastion.modele.partie;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.DiffuseurEvenements;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * La vue d'un seul joueur sur la partie (pattern Proxy).
 *
 * <p>Elle implémente {@link Plateau} comme la partie réelle, donc une vue ou un robot ne voit pas
 * la différence. Mais elle ne copie rien : elle interroge le plateau réel à chaque appel et
 * cache seulement ce que ce joueur n'a pas le droit de voir :
 * <ul>
 *   <li>{@link #engins()} ne renvoie que les engins visibles par ce joueur ;</li>
 *   <li>les écouteurs de ce proxy ne reçoivent que les événements que ce joueur peut connaître
 *       (voir {@link Evenement#estVisiblePar(int)}), sinon une notification révélerait la mine cachée.</li>
 * </ul>
 * Tout le reste (murs, combattants, tour, vainqueur...) est public et simplement délégué.
 */
public final class ProxyPlateauJoueur implements Plateau {

    private final Plateau plateauReel;
    private final int identifiantJoueur;
    private final DiffuseurEvenements abonnes = new DiffuseurEvenements();
    private final EcouteurPartie relais = this::relayer;

    /**
     * Crée la vue d'un joueur sur une partie.
     *
     * @param plateauReel       la partie à observer (réelle, ou même un autre proxy)
     * @param identifiantJoueur le combattant dont on adopte le point de vue
     * @throws NullPointerException si le plateau est nul
     */
    public ProxyPlateauJoueur(Plateau plateauReel, int identifiantJoueur) {
        this.plateauReel = Objects.requireNonNull(plateauReel, "Le plateau réel ne peut pas être nul");
        this.identifiantJoueur = identifiantJoueur;
    }

    /**
     * Identifiant du joueur dont ce proxy donne le point de vue.
     *
     * @return l'identifiant du combattant
     */
    public int identifiantJoueur() {
        return identifiantJoueur;
    }

    @Override
    public int nombreLignes() {
        return plateauReel.nombreLignes();
    }

    @Override
    public int nombreColonnes() {
        return plateauReel.nombreColonnes();
    }

    @Override
    public boolean estMur(Position position) {
        return plateauReel.estMur(position);
    }

    @Override
    public boolean aPastille(Position position) {
        return plateauReel.aPastille(position);
    }

    @Override
    public List<EtatCombattant> combattants() {
        return plateauReel.combattants();
    }

    @Override
    public Optional<EtatCombattant> combattantEn(Position position) {
        return plateauReel.combattantEn(position);
    }

    /**
     * Les engins que ce joueur a le droit de voir.
     *
     * <p>On construit une nouvelle liste non modifiable : l'appelant ne peut ni changer la liste
     * réelle, ni retrouver par ce biais un engin caché.
     *
     * @return les engins publics et ceux que ce joueur a posés lui-même
     */
    @Override
    public List<EtatEngin> engins() {
        return plateauReel.engins().stream()
            .filter(engin -> engin.estVisiblePar(identifiantJoueur))
            .toList();
    }

    @Override
    public int numeroTour() {
        return plateauReel.numeroTour();
    }

    @Override
    public Optional<EtatCombattant> combattantCourant() {
        return plateauReel.combattantCourant();
    }

    @Override
    public List<EtatCombattant> ordreDuTour() {
        return plateauReel.ordreDuTour();
    }

    @Override
    public boolean estTerminee() {
        return plateauReel.estTerminee();
    }

    @Override
    public Optional<EtatCombattant> vainqueur() {
        return plateauReel.vainqueur();
    }

    /**
     * Abonne un écouteur aux événements que ce joueur peut connaître.
     *
     * <p>L'écouteur n'est jamais abonné directement à la partie réelle : il passerait alors
     * à travers le filtre. C'est le proxy lui-même qui s'abonne (une seule fois, au premier
     * écouteur) et qui redistribue les événements autorisés.
     *
     * @param ecouteur l'écouteur
     * @throws NullPointerException si l'écouteur est nul
     */
    @Override
    public void ajouterEcouteur(EcouteurPartie ecouteur) {
        boolean premier = abonnes.nombreEcouteurs() == 0;
        abonnes.ajouter(ecouteur);
        if (premier) {
            plateauReel.ajouterEcouteur(relais);
        }
    }

    /**
     * Désabonne un écouteur. Quand le dernier part, le proxy se désabonne de la partie réelle,
     * pour que celle-ci ne garde pas inutilement une référence vers lui.
     *
     * @param ecouteur l'écouteur
     * @throws NullPointerException si l'écouteur est nul
     */
    @Override
    public void retirerEcouteur(EcouteurPartie ecouteur) {
        int avant = abonnes.nombreEcouteurs();
        abonnes.retirer(ecouteur);
        if (avant > 0 && abonnes.nombreEcouteurs() == 0) {
            plateauReel.retirerEcouteur(relais);
        }
    }

    /**
     * Reçoit chaque événement de la partie réelle et ne le transmet que s'il est visible par ce joueur.
     */
    private void relayer(Evenement evenement) {
        if (evenement.estVisiblePar(identifiantJoueur)) {
            abonnes.notifier(evenement);
        }
    }
}
