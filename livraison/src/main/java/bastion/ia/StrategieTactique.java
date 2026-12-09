package bastion.ia;

import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.CatalogueActions;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Stratégie tactique pour un robot : privilégie les tirs lorsqu'un ennemi est aligné sans mur,
 * puis le piégeage de proximité par bombe cachée ; sinon il se rapproche de l'ennemi le plus proche
 * sans gaspiller ses munitions, en évitant les bombes visibles.
 */
public final class StrategieTactique implements StrategieRobot {

    /** Portée utilisée quand le combattant ne précise pas la sienne. */
    private static final int PORTEE_DETECTION = 4;

    @Override
    public Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard) {
        // 1. Tirer si un ennemi vivant est aligné à portée et sans mur entre nous
        Action tirHorizontal = new Tirer(true);
        if (tirHorizontal.estPermise(plateau, moi) && ennemiAligne(plateau, moi, true)) {
            return tirHorizontal;
        }
        Action tirVertical = new Tirer(false);
        if (tirVertical.estPermise(plateau, moi) && ennemiAligne(plateau, moi, false)) {
            return tirVertical;
        }

        // 2. Poser une bombe cachée à côté d'un ennemi proche
        List<Action> pieges = new ArrayList<>();
        for (Position voisine : moi.position().voisines8()) {
            Action bombeCachee = new PoserEngin(voisine, true, false);
            if (bombeCachee.estPermise(plateau, moi) && ennemiProcheDe(plateau, moi, voisine)) {
                pieges.add(bombeCachee);
            }
        }
        if (!pieges.isEmpty()) {
            return pieges.get(hasard.nextInt(pieges.size()));
        }

        // 3. Se rapprocher de l'ennemi le plus proche, sans marcher sur une bombe visible
        List<Action> coups = CatalogueActions.actionsPermises(plateau, moi);
        List<Action> approches = new ArrayList<>();
        int meilleure = distanceAuPlusProche(plateau, moi, moi.position());
        for (Action coup : coups) {
            if (coup instanceof Deplacer pas) {
                Position arrivee = moi.position().avancer(pas.direction());
                int distance = distanceAuPlusProche(plateau, moi, arrivee);
                if (!bombeVisibleEn(plateau, arrivee) && distance <= meilleure) {
                    if (distance < meilleure) {
                        approches.clear();
                        meilleure = distance;
                    }
                    approches.add(coup);
                }
            }
        }
        if (!approches.isEmpty()) {
            return approches.get(hasard.nextInt(approches.size()));
        }

        // 4. Sinon, un coup actif hors "Passer" (en évitant de poser sur une bombe visible)
        List<Action> actifs = new ArrayList<>();
        for (Action coup : coups) {
            // le bouclier coûte de l'énergie : on ne l'active pas au hasard
            if (!(coup instanceof Passer) && !(coup instanceof ActiverBouclier)
                    && !estPoseSurBombeVisible(plateau, coup)) {
                actifs.add(coup);
            }
        }
        if (!actifs.isEmpty()) {
            return actifs.get(hasard.nextInt(actifs.size()));
        }

        return coups.get(hasard.nextInt(coups.size()));
    }

    /** Distance (en pas, murs ignorés) entre une case et l'ennemi vivant le plus proche. */
    private static int distanceAuPlusProche(Plateau plateau, EtatCombattant moi, Position depuis) {
        int plusPetite = Integer.MAX_VALUE;
        for (EtatCombattant autre : plateau.combattants()) {
            if (autre.estVivant() && autre.energie() > 0 && autre.identifiant() != moi.identifiant()) {
                plusPetite = Math.min(plusPetite, AnalysePlateau.distance(autre.position(), depuis));
            }
        }
        return plusPetite;
    }

    private static boolean bombeVisibleEn(Plateau plateau, Position position) {
        for (EtatEngin engin : plateau.engins()) {
            if (engin.estBombe() && engin.position().equals(position)) {
                return true;
            }
        }
        return false;
    }

    private boolean ennemiAligne(Plateau plateau, EtatCombattant moi, boolean horizontal) {
        Direction[] sens = horizontal
                ? new Direction[] {Direction.GAUCHE, Direction.DROITE}
                : new Direction[] {Direction.HAUT, Direction.BAS};
        for (Direction dir : sens) {
            Position courante = moi.position();
            int portee = moi.portee() > 0 ? moi.portee() : PORTEE_DETECTION;
            for (int dist = 1; dist < portee; dist++) {
                courante = courante.avancer(dir);
                if (plateau.estMur(courante)) {
                    break;
                }
                if (aEnnemiVivant(plateau, moi, courante)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean aEnnemiVivant(Plateau plateau, EtatCombattant moi, Position cible) {
        return plateau.combattantEn(cible)
                .filter(c -> c.estVivant() && c.identifiant() != moi.identifiant())
                .isPresent();
    }

    private boolean ennemiProcheDe(Plateau plateau, EtatCombattant moi, Position caseBombe) {
        for (EtatCombattant autre : plateau.combattants()) {
            if (autre.estVivant() && autre.identifiant() != moi.identifiant()) {
                int dl = Math.abs(autre.position().ligne() - caseBombe.ligne());
                int dc = Math.abs(autre.position().colonne() - caseBombe.colonne());
                if (dl <= 1 && dc <= 1) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean estPoseSurBombeVisible(Plateau plateau, Action coup) {
        if (!(coup instanceof PoserEngin)) {
            return false;
        }
        String description = coup.decrire();
        if (!description.startsWith("pose une bombe")) {
            return false;
        }
        for (EtatEngin engin : plateau.engins()) {
            if (engin.estBombe() && description.endsWith(engin.position().libelle())) {
                return true;
            }
        }
        return false;
    }
}