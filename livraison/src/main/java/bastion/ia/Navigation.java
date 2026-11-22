package bastion.ia;

import bastion.modele.action.Deplacer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.Collection;
import java.util.Optional;

/** Aide au déplacement : choisir le pas qui rapproche d'un objectif en évitant les dangers. */
final class Navigation {

    private Navigation() {
    }

    /** Distances vers des objectifs, en contournant murs, combattants et pièges. */
    static int[][] distancesVers(Plateau plateau, EtatCombattant moi, Collection<Position> objectifs,
                                 CarteMenaces menaces) {
        return AnalysePlateau.carteDistances(plateau, objectifs, p -> !menaces.estPiege(p)
                && plateau.combattantEn(p).map(c -> c.identifiant() == moi.identifiant()).orElse(true));
    }

    /** Le pas qui réduit le plus la distance à l'objectif, en pénalisant les cases dangereuses. */
    static Optional<Deplacer> pasVers(Plateau plateau, EtatCombattant moi, int[][] distances, CarteMenaces menaces) {
        Position ici = moi.position();
        double meilleurScore = AnalysePlateau.a(distances, ici) + menaces.danger(ici, false) / 10.0;
        Deplacer meilleur = null;
        for (Direction d : Direction.values()) {
            Deplacer pas = new Deplacer(d);
            Position arrivee = ici.avancer(d);
            if (pas.estPermise(plateau, moi) && !menaces.estPiege(arrivee)) {
                double score = AnalysePlateau.a(distances, arrivee) + menaces.danger(arrivee, false) / 10.0;
                if (score < meilleurScore) {
                    meilleur = pas;
                    meilleurScore = score;
                }
            }
        }
        return Optional.ofNullable(meilleur);
    }
}
