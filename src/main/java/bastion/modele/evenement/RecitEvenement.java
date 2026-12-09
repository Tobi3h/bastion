package bastion.modele.evenement;

import bastion.modele.combattant.EtatCombattant;
import java.util.Optional;

/**
 * Raconte les événements de la partie en phrases. Utilisé par la console et par le journal de
 * l'interface graphique, il ne dépend d'aucune des deux.
 */
public final class RecitEvenement {

    private RecitEvenement() {
    }

    /**
     * La phrase qui raconte un événement.
     *
     * @param e l'événement
     * @return la phrase, ou vide pour un événement qui ne mérite pas d'être raconté
     */
    public static Optional<String> decrire(Evenement e) {
        return Optional.ofNullable(switch (e) {
            case PartieCommencee p -> "Que le combat commence !";
            case TourCommence t -> "— Tour " + t.numero() + " —";
            case CombattantDeplace d -> d.combattant().nom() + " se déplace en " + d.arrivee().libelle();
            case PastilleRamassee p -> p.combattant().nom() + " ramasse une pastille (+" + p.energie() + " PE)";
            case TirEffectue t -> t.tireur().nom() + " tire " + (t.horizontal() ? "à l'horizontale" : "à la verticale")
                    + (t.touches().isEmpty() ? " dans le vide" : "");
            case CombattantTouche t -> t.combattant().nom() + " perd " + t.degats() + " PE";
            case AttaqueBloquee b -> "Le bouclier de " + b.combattant().nom() + " encaisse le coup";
            case EnginPose p -> p.poseur().nom() + " pose " + (p.engin().estBombe() ? "une bombe" : "une mine")
                    + (p.engin().estCache() ? " cachée" : "") + " en " + p.engin().position().libelle();
            case Explosion x -> "BOUM ! " + (x.engin().estBombe() ? "Une bombe" : "Une mine") + " explose en "
                    + x.engin().position().libelle();
            case BouclierActive b -> b.combattant().nom() + " active son bouclier";
            case BouclierExpire b -> "Le bouclier de " + b.combattant().nom() + " expire";
            case CombattantAPasse p -> p.combattant().nom() + " attend";
            case CombattantElimine el -> el.combattant().nom() + " est éliminé !";
            case ActionImpossible a -> a.raison();
            case MunitionsEpuisees m -> m.combattant().nom() + " n'a plus de " + m.arme();
            case PartieTerminee f -> "Fin de partie au tour " + f.nombreTours() + " : "
                    + f.vainqueur().map(v -> "victoire de " + v.nom() + " !").orElse("match nul.");
            default -> null;
        });
    }

    /**
     * Le combattant dont parle un événement.
     *
     * @param e l'événement
     * @return le combattant principalement concerné, s'il y en a un
     */
    public static Optional<EtatCombattant> acteur(Evenement e) {
        return Optional.ofNullable(switch (e) {
            case TourDuCombattant t -> t.combattant();
            case CombattantDeplace d -> d.combattant();
            case PastilleRamassee p -> p.combattant();
            case TirEffectue t -> t.tireur();
            case CombattantTouche t -> t.combattant();
            case AttaqueBloquee b -> b.combattant();
            case EnginPose p -> p.poseur();
            case BouclierActive b -> b.combattant();
            case BouclierExpire b -> b.combattant();
            case CombattantAPasse p -> p.combattant();
            case CombattantElimine el -> el.combattant();
            case ActionImpossible a -> a.combattant();
            case MunitionsEpuisees m -> m.combattant();
            case PartieTerminee f -> f.vainqueurOuNull();
            default -> null;
        });
    }
}
