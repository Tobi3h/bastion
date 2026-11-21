package bastion.vue.animation;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Le relais entre la partie et les composants de la vue (plateau, cartes, journal, bandeau).
 *
 * <p>Il s'abonne une seule fois au plateau (Observer). À chaque événement, il le traduit en
 * effets animés ({@link #effetsDe(Evenement)}) puis prévient les composants. Il est branché sur
 * la partie complète (arbitre) ou sur le proxy d'un joueur : dans ce cas, les événements cachés
 * n'arrivent jamais jusqu'ici.
 */
public final class SuiviPartie implements EcouteurPartie {

    /** Ce que reçoit un composant de la vue à chaque événement. */
    @FunctionalInterface
    public interface Observateur {
        /**
         * Un événement vient d'arriver.
         *
         * @param evenement l'événement
         * @param effets    les effets à animer pour le montrer (souvent un seul, parfois aucun)
         */
        void changement(Evenement evenement, List<Effet> effets);
    }

    private final Plateau plateau;
    /** Pour chaque combattant, la plus haute énergie connue (départ, ou plus après une pastille). */
    private final Map<Integer, Integer> energiesMax = new HashMap<>();
    private final List<Observateur> observateurs = new ArrayList<>();
    private boolean connecte;

    /**
     * Crée un suivi (il faut ensuite appeler {@link #connecter()}).
     *
     * @param plateau le plateau à suivre (la partie ou le proxy d'un joueur)
     */
    public SuiviPartie(Plateau plateau) {
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
    }

    /**
     * Traduit un événement en effets animés : c'est toute la « logique » de l'animation.
     *
     * @param e l'événement
     * @return les effets qui le montrent, ou une liste vide
     */
    public static List<Effet> effetsDe(Evenement e) {
        return switch (e) {
            case CombattantDeplace d -> List.of(new Effet.Deplacement(d.combattant().identifiant(),
                    d.combattant().nom(), d.depart(), d.arrivee()));
            case TirEffectue t -> List.of(new Effet.Tir(t.tireur().nom(), t.tireur().position(), t.trajectoire(),
                    t.touches().stream().map(EtatCombattant::position).toList()));
            case CombattantTouche t -> List.of(new Effet.Variation(t.combattant().nom(),
                    t.combattant().position(), -t.degats()));
            case EnginPose p -> List.of(new Effet.Pose(p.engin().position(), p.engin().estBombe()));
            case Explosion x -> List.of(new Effet.Explosion(x.engin().position(), x.engin().estBombe()));
            case PastilleRamassee p -> List.of(new Effet.Ramassage(p.position()),
                    new Effet.Variation(p.combattant().nom(), p.position(), p.energie()));
            case CombattantElimine el -> List.of(new Effet.Elimination(el.combattant().nom(),
                    el.combattant().position()));
            default -> List.of();
        };
    }

    /**
     * La plus haute énergie de ce combattant : son énergie de départ, ou davantage s'il a ramassé
     * des pastilles. Sa barre de vie montre la part de ce maximum qui lui reste.
     *
     * @param combattant le combattant
     * @return le maximum, au moins 1
     */
    public int energieMax(EtatCombattant combattant) {
        int connu = Math.max(combattant.energieInitiale(), combattant.energie());
        return energiesMax.merge(combattant.identifiant(), Math.max(1, connu), Math::max);
    }

    /**
     * Le plateau suivi.
     *
     * @return le plateau
     */
    public Plateau plateau() {
        return plateau;
    }


    /**
     * Ajoute un composant à prévenir.
     *
     * @param observateur le composant
     */
    public void abonner(Observateur observateur) {
        observateurs.add(Objects.requireNonNull(observateur, "observateur"));
    }

    /** S'abonne au plateau (sans effet si c'est déjà fait). */
    public void connecter() {
        if (!connecte) {
            plateau.ajouterEcouteur(this);
            connecte = true;
        }
    }

    /** Se désabonne du plateau (sans effet si ce n'est pas connecté). */
    public void deconnecter() {
        if (connecte) {
            plateau.retirerEcouteur(this);
            connecte = false;
        }
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        List<Effet> effets = effetsDe(evenement);
        for (Observateur o : List.copyOf(observateurs)) {
            o.changement(evenement, effets);
        }
    }

}
