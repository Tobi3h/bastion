package bastion.ia;

import bastion.config.ConfigurationJeu;
import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Le Chasseur : un robot agressif à règles de priorité. La première règle qui s'applique
 * donne le coup :
 * <ol>
 *     <li>un adversaire sans bouclier est dans la ligne de mire : tirer ;</li>
 *     <li>ma case est dangereuse : fuir, sinon activer le bouclier ;</li>
 *     <li>un adversaire est au contact : poser une bombe cachée ;</li>
 *     <li>mon énergie est basse : aller vers une pastille ;</li>
 *     <li>sinon : avancer vers une position de tir sur l'adversaire le plus proche (en semant
 *     parfois une mine cachée).</li>
 * </ol>
 */
public final class StrategieChasseur implements StrategieRobot {

    private final ConfigurationJeu config;
    private final Soupcons soupcons = new Soupcons();
    private int energieDeDepart = -1;

    /**
     * Crée un Chasseur.
     *
     * @param config les paramètres du jeu (dégâts, portée, coûts)
     */
    public StrategieChasseur(ConfigurationJeu config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    @Override
    public Action choisirAction(Plateau plateau, EtatCombattant moi, Random hasard) {
        if (energieDeDepart < 0) {
            energieDeDepart = moi.energie();      // la première fois, on retient l'énergie de départ
        }
        soupcons.mettreAJour(moi);
        return soupcons.retenir(decider(plateau, moi, hasard), moi);
    }

    private Action decider(Plateau plateau, EtatCombattant moi, Random hasard) {
        List<EtatCombattant> adversaires = AnalysePlateau.adversaires(plateau, moi);
        if (adversaires.isEmpty()) {
            return new Passer();
        }
        CarteMenaces menaces = AnalysePlateau.menaces(plateau, moi, soupcons.suspectes(), config);

        // 1. tirer
        Optional<Tirer> tir = meilleurTir(plateau, moi);
        if (tir.isPresent()) {
            return tir.get();
        }
        // 2. se mettre à l'abri
        if (menaces.dangerParable(moi.position()) >= config.getDegatsTir()
                && moi.energie() > config.getCoutBouclier() * 3) {
            int[][] ici = AnalysePlateau.carteDistances(plateau, List.of(moi.position()), p -> true);
            return Navigation.pasVers(plateau, moi, ici, menaces).<Action>map(p -> p).orElse(new ActiverBouclier());
        }
        // 3. bombe au contact
        Optional<PoserEngin> bombe = bombePresDUnAdversaire(plateau, moi, adversaires, menaces, hasard);
        if (bombe.isPresent()) {
            return bombe.get();
        }
        // 4. reprendre de l'énergie
        List<Position> pastilles = AnalysePlateau.pastilles(plateau);
        if (moi.energie() < energieDeDepart * 0.4 && !pastilles.isEmpty()) {
            int[][] versPastilles = Navigation.distancesVers(plateau, moi, pastilles, menaces);
            Optional<Deplacer> pas = Navigation.pasVers(plateau, moi, versPastilles, menaces);
            if (pas.isPresent()) {
                return pas.get();
            }
        }
        // 5. traquer l'adversaire le plus proche
        EtatCombattant proie = adversaires.stream()
                .min(Comparator.comparingInt(a -> AnalysePlateau.distance(a.position(), moi.position())))
                .orElseThrow();
        int[][] versTir = Navigation.distancesVers(plateau, moi,
                AnalysePlateau.positionsDeTir(plateau, proie.position(), AnalysePlateau.portee(moi, config)), menaces);
        Optional<Deplacer> pas = Navigation.pasVers(plateau, moi, versTir, menaces);
        if (moi.mines() > 0 && hasard.nextDouble() < 0.12) {
            Optional<PoserEngin> mine = moi.position().voisines8().stream()
                    .filter(p -> AnalysePlateau.estLibre(plateau, p))
                    .filter(p -> !menaces.estPiege(p))
                    .filter(p -> pas.map(d -> !moi.position().avancer(d.direction()).equals(p)).orElse(true))
                    .findAny()
                    .map(p -> new PoserEngin(p, false, false));     // mine cachée
            if (mine.isPresent()) {
                return mine.get();
            }
        }
        return pas.<Action>map(p -> p).orElse(new Passer());
    }

    private Optional<Tirer> meilleurTir(Plateau plateau, EtatCombattant moi) {
        if (moi.tirs() == 0) {
            return Optional.empty();
        }
        Tirer meilleur = null;
        long meilleursTouches = 0;
        for (boolean horizontal : List.of(true, false)) {
            long touches = AnalysePlateau.adversairesTouches(plateau, moi, horizontal,
                            AnalysePlateau.portee(moi, config)).stream()
                    .filter(c -> !c.aBouclier()).count();
            if (touches > meilleursTouches) {
                meilleur = new Tirer(horizontal);
                meilleursTouches = touches;
            }
        }
        return Optional.ofNullable(meilleur);
    }

    private static Optional<PoserEngin> bombePresDUnAdversaire(Plateau plateau, EtatCombattant moi,
                                                               List<EtatCombattant> adversaires,
                                                               CarteMenaces menaces, Random hasard) {
        if (moi.bombes() == 0) {
            return Optional.empty();
        }
        List<Position> meilleures = new ArrayList<>();
        long meilleurNombre = 0;
        for (Position cible : moi.position().voisines8()) {
            if (AnalysePlateau.estLibre(plateau, cible) && !menaces.estPiege(cible)) {
                long nombre = adversaires.stream()
                        .filter(a -> AnalysePlateau.distanceDiagonale(a.position(), cible) <= 1).count();
                if (nombre > meilleurNombre) {
                    meilleures.clear();
                    meilleurNombre = nombre;
                }
                if (nombre == meilleurNombre && nombre > 0) {
                    meilleures.add(cible);
                }
            }
        }
        if (meilleures.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new PoserEngin(meilleures.get(hasard.nextInt(meilleures.size())), true, false));
    }
}
