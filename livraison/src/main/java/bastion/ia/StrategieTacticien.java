package bastion.ia;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.CatalogueActions;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Le Tacticien : un robot qui donne une note à chaque coup permis et joue le meilleur.
 *
 * <pre>
 *   note = dégâts infligés + bonus d'élimination + énergie gagnée
 *        - dégâts risqués - coût en énergie + progrès vers l'objectif
 * </pre>
 *
 * <p>L'objectif dépend de l'énergie : affaibli, il va vers les pastilles ; en forme, vers une
 * position de tir. Une « impatience » croissante l'empêche d'attendre sans fin.
 */
public final class StrategieTacticien implements StrategieRobot {

    private static final double BONUS_ELIMINATION = 40;
    private static final double POIDS_PROGRES = 3.0;
    private static final double IMPATIENCE = 0.7;
    /** Valeur estimée d'une pastille (le plateau ne dit pas combien elle rend). */
    private static final double VALEUR_PASTILLE = 10;

    private final ConfigurationJeu config;
    private final Soupcons soupcons = new Soupcons();
    private int attentes;
    private int energieDeDepart = -1;

    /** Ce dont la notation a besoin, calculé une fois par décision. */
    private record Contexte(Plateau plateau, EtatCombattant moi, List<EtatCombattant> adversaires,
                            CarteMenaces menaces, int[][] objectif) {
    }

    /**
     * Crée un Tacticien.
     *
     * @param config les paramètres du jeu (dégâts, portée, coûts)
     */
    public StrategieTacticien(ConfigurationJeu config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    @Override
    public Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard) {
        if (energieDeDepart < 0) {
            energieDeDepart = moi.energie();
        }
        soupcons.mettreAJour(moi);
        List<EtatCombattant> adversaires = AnalysePlateau.adversaires(plateau, moi);
        if (adversaires.isEmpty()) {
            return new Passer();
        }
        CarteMenaces menaces = AnalysePlateau.menaces(plateau, moi, soupcons.suspectes(), config);
        Contexte ctx = new Contexte(plateau, moi, adversaires, menaces, objectif(plateau, moi, adversaires, menaces));
        Action meilleur = new Passer();
        double meilleureNote = Double.NEGATIVE_INFINITY;
        for (Action coup : CatalogueActions.actionsPermises(plateau, moi)) {
            double note = noter(coup, ctx) + hasard.nextDouble() * 0.5;   // un peu de bruit départage les égalités
            if (note > meilleureNote) {
                meilleur = coup;
                meilleureNote = note;
            }
        }
        attentes = meilleur instanceof Passer || meilleur instanceof ActiverBouclier ? attentes + 1 : 0;
        return soupcons.retenir(meilleur, moi);
    }

    private int[][] objectif(Plateau plateau, EtatCombattant moi, List<EtatCombattant> adversaires,
                             CarteMenaces menaces) {
        List<Position> cibles = new ArrayList<>();
        if (moi.energie() < energieDeDepart * 0.6) {
            cibles.addAll(AnalysePlateau.pastilles(plateau));
        }
        if (cibles.isEmpty() && moi.tirs() > 0) {
            for (EtatCombattant a : adversaires) {
                cibles.addAll(AnalysePlateau.positionsDeTir(plateau, a.position(), AnalysePlateau.portee(moi, config)));
            }
        }
        if (cibles.isEmpty()) {
            adversaires.forEach(a -> cibles.addAll(a.position().voisines8()));
        }
        return Navigation.distancesVers(plateau, moi, cibles, menaces);
    }

    /** Le coût en énergie d'un coup, tel que le moteur le débite. */
    private int cout(Action coup) {
        if (coup instanceof Deplacer) {
            return config.getCoutDeplacement();
        }
        return coup instanceof ActiverBouclier ? config.getCoutBouclier() : 0;
    }

    private double noter(Action coup, Contexte ctx) {
        double cout = cout(coup);
        if (coup instanceof Deplacer pas) {
            return noterDeplacement(pas, ctx) - cout;
        }
        if (coup instanceof Tirer tir) {
            return noterTir(tir, ctx) - cout - dangerSurPlace(ctx, false);
        }
        if (coup instanceof PoserEngin pose) {
            return noterPose(pose, ctx) - cout - dangerSurPlace(ctx, false);
        }
        if (coup instanceof ActiverBouclier) {
            return -dangerSurPlace(ctx, true) - cout - (ctx.moi().aBouclier() ? 2 : 0) - attentes * IMPATIENCE;
        }
        return -dangerSurPlace(ctx, false) + (ctx.moi().energie() < 15 ? 1 : 0) - attentes * IMPATIENCE;
    }

    private static double dangerSurPlace(Contexte ctx, boolean bouclier) {
        return ctx.menaces().danger(ctx.moi().position(), bouclier);
    }

    private double noterDeplacement(Deplacer pas, Contexte ctx) {
        Position depart = ctx.moi().position();
        Position arrivee = depart.avancer(pas.direction());
        double note = -ctx.menaces().danger(arrivee, false);
        if (ctx.menaces().estPiege(arrivee)) {
            note -= 100;
        }
        if (ctx.plateau().aPastille(arrivee)) {
            note += VALEUR_PASTILLE * (ctx.moi().energie() < energieDeDepart ? 1.0 : 0.4);
        }
        int avant = AnalysePlateau.a(ctx.objectif(), depart);
        int apres = AnalysePlateau.a(ctx.objectif(), arrivee);
        if (avant < AnalysePlateau.INACCESSIBLE && apres < AnalysePlateau.INACCESSIBLE) {
            note += (avant - apres) * POIDS_PROGRES;
        }
        return note;
    }

    private double noterTir(Tirer tir, Contexte ctx) {
        double note = 0;
        for (EtatCombattant cible : AnalysePlateau.adversairesTouches(ctx.plateau(), ctx.moi(), tir.estHorizontal(),
                AnalysePlateau.portee(ctx.moi(), config))) {
            if (!cible.aBouclier()) {
                double degats = config.getDegatsTir();
                note += degats + (degats >= cible.energie() ? BONUS_ELIMINATION : 0);
            }
        }
        return note == 0 ? -20 : note;
    }

    private double noterPose(PoserEngin pose, Contexte ctx) {
        Plateau plateau = ctx.plateau();
        Position cible = pose.cible();
        if (ctx.menaces().estPiege(cible)) {
            return -50;
        }
        double note = 0;
        if (pose.estBombe()) {
            for (EtatCombattant a : ctx.adversaires()) {
                int ecart = AnalysePlateau.distanceDiagonale(a.position(), cible);
                // l'adversaire peut s'éloigner avant l'explosion : on n'en espère qu'une partie
                if (ecart <= 1) {
                    note += config.getDegatsBombe() * (a.aBouclier() ? 0.15 : 0.45);
                } else if (ecart == 2) {
                    note += config.getDegatsBombe() * 0.1;
                }
            }
            // garder une issue pour sortir de son propre souffle
            boolean issue = ctx.moi().position().voisines4().stream()
                    .anyMatch(v -> AnalysePlateau.estPraticable(plateau, v)
                            && AnalysePlateau.distanceDiagonale(v, cible) > 1);
            if (!issue) {
                note -= 30;
            }
        } else {
            // une mine vaut surtout dans un couloir, sur le passage d'un adversaire proche
            int plusProche = ctx.adversaires().stream()
                    .mapToInt(a -> AnalysePlateau.distance(a.position(), cible)).min().orElse(99);
            if (plusProche <= 4) {
                note += config.getDegatsMine() * (0.3 - plusProche * 0.05);
            }
            if (AnalysePlateau.ouverture(plateau, cible) <= 2) {
                note += 4;
            }
            // ne jamais miner ses propres issues
            if (AnalysePlateau.distance(cible, ctx.moi().position()) == 1) {
                note -= 25;
            }
        }
        if (pose.estVisiblePourTous()) {
            note -= 3;                    // un engin visible se contourne : on préfère le cacher
        }
        return note == 0 ? -10 : note;
    }
}
