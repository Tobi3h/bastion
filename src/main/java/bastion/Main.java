package bastion;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.console.LanceurTournoi;
import bastion.console.PartieConsole;
import bastion.controleur.ControleurAuto;
import bastion.controleur.ControleurHumain;
import bastion.controleur.ControleurPartie;
import bastion.ia.StrategieAleatoire;
import bastion.ia.StrategieChasseur;
import bastion.ia.StrategieRobot;
import bastion.ia.StrategieTacticien;
import bastion.ia.StrategieTactique;
import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.match.Pilote;
import bastion.match.PiloteRobot;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.FabriqueColosse;
import bastion.modele.combattant.FabriqueCombattant;
import bastion.modele.combattant.FabriqueSapeur;
import bastion.modele.combattant.FabriqueSoldat;
import bastion.modele.combattant.FabriqueTireurElite;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.generation.GenerateurAleatoire;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreAleatoire;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.partie.StrategieOrdre;
import bastion.vue.BarreAutomatique;
import bastion.vue.BoutonBastion;
import bastion.vue.ChoixType;
import bastion.vue.FenetreJoueur;
import bastion.vue.FenetrePrincipale;
import bastion.vue.PanneauActions;
import bastion.vue.Theme;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée de l'application : crée une partie entre robots et ouvre les fenêtres.
 *
 * <p>C'est le seul endroit qui connaît toutes les pièces : il assemble le modèle, les robots, le
 * contrôleur et les vues. Le reste du code ne dépend que des interfaces.
 *
 * <p>Usage : {@code java -jar bastion.jar [graine]}. Avec la même graine, on rejoue la même partie.
 *
 * <p>Avec {@code --console}, la partie se joue dans le terminal (US23), sans Swing.
 *
 * <p>Avec {@code --tournoi [parties] [strategies]}, les robots s'affrontent sur de nombreuses
 * parties sans affichage et le programme donne le taux de victoire de chaque stratégie
 * (US21), par exemple {@code --tournoi 300 chasseur,tacticien}.
 */
public final class Main {

    /** Nom affiché de l'application. */
    public static final String NOM_APPLICATION = "Bastion";
    /** Identifiant du combattant que le joueur humain contrôle avec l'option {@code --humain}. */
    public static final int IDENTIFIANT_HUMAIN = 1;

    /** Les noms des combattants (alphabet radio : chaque initiale est différente). */
    /** Longueur maximale du nom saisi par le joueur humain. */
    private static final int LONGUEUR_NOM_MAX = 16;
    /** Les quatre types de combattants, dans l'ordre de la rotation. */
    private static final List<FabriqueCombattant> TYPES = List.of(new FabriqueSoldat(), new FabriqueSapeur(),
            new FabriqueTireurElite(), new FabriqueColosse());
    private static final String[] NOMS = {"Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot", "Golf", "Hotel",
        "India", "Juliett", "Kilo", "Lima", "Mike", "November", "Oscar", "Papa", "Quebec", "Romeo", "Sierra",
        "Tango", "Uniform", "Victor", "Whiskey", "X-ray", "Yankee", "Zulu"};
    private static final int TOURS_MAX = 100;
    // Remplissage de la grille (US12)
    /** Part des cases occupées par des murs (12 % : 12 murs sur la grille 10 x 10). */
    private static final int POURCENT_MURS = 12;
    /** Part des cases qui reçoivent une pastille (6 %). */
    private static final int POURCENT_PASTILLES = 6;
    private static final int ENERGIE_PASTILLE = 5;
    private static final int DISTANCE_DEPARTS = 4;
    private static final int DELAI_AUTO_MS = 500;
    private static final int DELAI_ROBOTS_MS = 650;
    private static final int DECALAGE_FENETRES = 40;

    private Main() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * Construit le message d'accueil affiché au lancement.
     *
     * @return le message d'accueil
     */
    public static String messageAccueil() {
        return NOM_APPLICATION + " : partie entre robots.";
    }

    /**
     * Le message d'accueil, selon qu'un humain joue ou non.
     *
     * @param avecHumain vrai si un joueur humain participe
     * @return le message
     */
    static String messageAccueil(boolean avecHumain) {
        return avecHumain ? NOM_APPLICATION + " : partie contre les robots." : messageAccueil();
    }

    /**
     * Prépare une partie démarrée entre robots aléatoires, sans rien afficher.
     *
     * @param config les paramètres du jeu
     * @param graine la graine du hasard : la même graine donne la même carte et les mêmes coups
     * @return le match prêt à jouer
     */
    public static Match creerMatch(ConfigurationJeu config, long graine) {
        return creerMatch(config, graine, null);
    }

    /**
     * Prépare une partie démarrée où un humain peut prendre la place du premier combattant (US24).
     *
     * @param config la configuration du jeu
     * @param graine la graine du hasard
     * @param humain le pilote humain du combattant n° 1, ou {@code null} pour n'avoir que des robots
     * @return le match prêt à jouer
     */
    public static Match creerMatch(ConfigurationJeu config, long graine, HumanPilot humain) {
        return creerMatch(config, graine, humain, null);
    }

    /**
     * Crée un match où le joueur humain a choisi son type de combattant.
     *
     * @param config     les paramètres du jeu
     * @param graine     la graine du hasard
     * @param humain     le pilote humain du combattant n° 1, ou {@code null} pour n'avoir que des robots
     * @param typeHumain la fabrique du type choisi par l'humain, ou {@code null} pour la rotation habituelle
     * @return le match prêt à jouer
     */
    public static Match creerMatch(ConfigurationJeu config, long graine, HumanPilot humain,
                                   FabriqueCombattant typeHumain) {
        return creerMatch(config, graine, humain, typeHumain, null);
    }

    /**
     * Crée un match où le joueur humain a choisi son type de combattant et son nom.
     *
     * @param config     les paramètres du jeu
     * @param graine     la graine du hasard
     * @param humain     le pilote humain du combattant n° 1, ou {@code null} pour n'avoir que des robots
     * @param typeHumain la fabrique du type choisi par l'humain, ou {@code null} pour la rotation habituelle
     * @param nomHumain  le nom saisi par l'humain, ou {@code null} pour « Alpha »
     * @return le match prêt à jouer
     */
    public static Match creerMatch(ConfigurationJeu config, long graine, HumanPilot humain,
                                   FabriqueCombattant typeHumain, String nomHumain) {
        Random hasard = new Random(graine);
        Grille grille = null;
        List<Position> departs = null;
        // sur une petite grille, on rapproche les départs jusqu'à ce que tous les joueurs tiennent
        for (int distance = DISTANCE_DEPARTS; departs == null; distance--) {
            grille = new Grille(config.getHauteurGrille(), config.getLargeurGrille());
            try {
                departs = generateur(config, distance).generer(grille, config.getNombreJoueurs(), hasard);
            } catch (IllegalStateException grilleTropPetite) {
                if (distance == 1) {
                    throw new IllegalArgumentException("grille trop petite pour " + config.getNombreJoueurs()
                            + " joueurs", grilleTropPetite);
                }
            }
        }

        // Factory Method (US04) : chaque combattant est recruté par la fabrique de son type
        List<Combattant> combattants = new ArrayList<>();
        for (int i = 0; i < config.getNombreJoueurs(); i++) {
            String nom = i < NOMS.length ? NOMS[i] : "Joueur " + (i + 1);
            if (humain != null && i + 1 == IDENTIFIANT_HUMAIN && nomHumain != null) {
                nom = nomDuJoueur(nomHumain);
            }
            boolean estHumain = humain != null && typeHumain != null && i + 1 == IDENTIFIANT_HUMAIN;
            FabriqueCombattant fabrique = estHumain ? typeHumain : fabriquePour(i + 1);
            combattants.add(fabrique.recruter(i + 1, nom, departs.get(i)));
        }
        Partie partie = new Partie(grille, combattants, ordrePour(config, hasard), TOURS_MAX, config);
        partie.demarrer();

        Map<Integer, Pilote> pilotes = new HashMap<>();
        for (Combattant combattant : combattants) {
            Random hasardDuRobot = new Random(hasard.nextLong());
            Pilote pilote = new PiloteRobot(strategiePour(combattant.identifiant(), config), hasardDuRobot);
            if (humain != null && combattant.identifiant() == IDENTIFIANT_HUMAIN) {
                pilote = humain;
            }
            pilotes.put(combattant.identifiant(), pilote);
        }
        return new Match(partie, pilotes);
    }

    /** Le remplissage de la grille, proportionné à sa taille. */
    private static GenerateurAleatoire generateur(ConfigurationJeu config, int distanceDeparts) {
        int cases = config.getLargeurGrille() * config.getHauteurGrille();
        return new GenerateurAleatoire(cases * POURCENT_MURS / 100, cases * POURCENT_PASTILLES / 100,
                ENERGIE_PASTILLE, distanceDeparts);
    }

    /**
     * La fabrique de chaque combattant (US04, Factory Method) : Soldat, Sapeur, Tireur d'élite
     * puis Colosse, à tour de rôle.
     *
     * @param identifiant l'identifiant du combattant
     * @return la fabrique de son type
     */
    /**
     * L'ordre de passage (US19) : fixe, ou tiré au hasard à chaque tour selon {@code partie.ordre}.
     * Le hasard de l'ordre vient de la graine de la partie : la même graine rejoue la même partie.
     *
     * @param config les paramètres du jeu
     * @param hasard le hasard de la partie
     * @return la stratégie d'ordre
     */
    static StrategieOrdre ordrePour(ConfigurationJeu config, Random hasard) {
        return config.isOrdreAleatoire() ? new OrdreAleatoire(new Random(hasard.nextLong())) : new OrdreFixe();
    }

    static FabriqueCombattant fabriquePour(int identifiant) {
        return TYPES.get((identifiant - 1) % TYPES.size());       // à tour de rôle, comme les stratégies
    }

    /**
     * Retrouve un type de combattant d'après son nom (option {@code --type} de la ligne de commande).
     *
     * @param nom « soldat », « sapeur », « tireur » ou « colosse » (majuscules et accents ignorés)
     * @return la fabrique de ce type, ou vide si le nom est inconnu
     */
    static Optional<FabriqueCombattant> fabriqueNommee(String nom) {
        String cherche = sansAccents(nom.trim());
        return TYPES.stream().filter(f -> sansAccents(f.profil().nomType()).startsWith(cherche)).findFirst();
    }

    /**
     * Le nom sous lequel joue l'humain : celui qu'il a saisi, nettoyé. Vide, il devient « Alpha » ;
     * trop long, il est coupé ; s'il est déjà pris par un robot, on y ajoute « (toi) ».
     *
     * @param saisi le nom tapé par le joueur (peut être {@code null})
     * @return un nom utilisable
     */
    static String nomDuJoueur(String saisi) {
        if (saisi == null || saisi.isBlank()) {
            return NOMS[IDENTIFIANT_HUMAIN - 1];
        }
        String nom = saisi.trim();
        if (nom.length() > LONGUEUR_NOM_MAX) {
            nom = nom.substring(0, LONGUEUR_NOM_MAX).trim();
        }
        for (int i = 0; i < NOMS.length; i++) {
            if (i != IDENTIFIANT_HUMAIN - 1 && NOMS[i].equalsIgnoreCase(nom)) {
                return nom + " (toi)";
            }
        }
        return nom;
    }

    private static String sansAccents(String texte) {
        return Normalizer.normalize(texte.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /**
     * La stratégie de chaque robot (US20), à tour de rôle.
     *
     * @param identifiant l'identifiant du combattant
     * @param config      les paramètres du jeu
     * @return la stratégie
     */
    static StrategieRobot strategiePour(int identifiant, ConfigurationJeu config) {
        return switch ((identifiant - 1) % 4) {       // à tour de rôle, quel que soit le nombre de joueurs
            case 0 -> new StrategieChasseur(config);
            case 1 -> new StrategieTacticien(config);
            case 2 -> new StrategieTactique();
            default -> new StrategieAleatoire();
        };
    }

    /**
     * Lance l'application. Sans option : la fenêtre principale (bouton Suivant et mode Auto) et une
     * fenêtre par joueur. Avec {@code --humain} : une seule fenêtre, celle du joueur humain, qui
     * affronte les robots (US24).
     *
     * @param args une graine facultative pour rejouer une partie, et les options {@code --humain}
     *             ou {@code --console}
     */
    public static void main(String[] args) {
        boolean modeHumain = false;
        boolean modeConsole = false;
        FabriqueCombattant typeHumain = null;
        String nomHumain = null;
        Integer partiesTournoi = null;
        String strategiesTournoi = null;
        long graine = System.currentTimeMillis();
        for (int i = 0; i < args.length; i++) {
            String argument = args[i];
            if ("--humain".equals(argument)) {
                modeHumain = true;
            } else if ("--console".equalsIgnoreCase(argument)) {
                modeConsole = true;
            } else if ("--type".equals(argument) && i + 1 < args.length) {
                String nom = args[++i];
                typeHumain = fabriqueNommee(nom).orElseThrow(() -> new IllegalArgumentException(
                        "type inconnu : " + nom + " (soldat, sapeur, tireur ou colosse)"));
            } else if ("--nom".equals(argument) && i + 1 < args.length) {
                nomHumain = args[++i];
            } else if ("--tournoi".equals(argument)) {
                partiesTournoi = LanceurTournoi.PARTIES_DEFAUT;
                if (i + 1 < args.length && args[i + 1].matches("\\d+")) {
                    partiesTournoi = Integer.parseInt(args[++i]);
                }
                if (i + 1 < args.length && args[i + 1].matches(".*[a-zA-Z].*") && !args[i + 1].startsWith("--")) {
                    strategiesTournoi = args[++i];
                }
            } else {
                graine = Long.parseLong(argument);
            }
        }
        if (partiesTournoi != null) {
            // US21 : des parties entre robots sans aucun affichage, pour comparer les stratégies
            System.out.println("Tournoi de " + partiesTournoi + " parties. Graine : " + graine);
            System.out.println(LanceurTournoi.jouer(ChargeurConfiguration.charger(), partiesTournoi,
                    strategiesTournoi, graine).resume());
            return;
        }
        if (modeConsole) {
            // US23 : la même partie et les mêmes robots, affichés dans le terminal (aucun Swing)
            System.out.println(messageAccueil(modeHumain) + " Graine : " + graine);
            HumanPilot humain = modeHumain ? new HumanPilot() : null;
            Match match = creerMatch(ChargeurConfiguration.charger(), graine, humain,
                    typeHumain == null ? TYPES.get(0) : typeHumain, nomHumain);
            new PartieConsole(match, humain, System.in, System.out).lancer();
            return;
        }
        boolean humain = modeHumain;
        long premiereGraine = graine;
        FabriqueCombattant type = typeHumain;
        String nom = nomHumain;
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            ouvrirPartie(humain, premiereGraine, type, nom);
        });
    }

    /**
     * Ouvre les fenêtres d'une partie. Le bouton « Nouvelle partie » ferme tout (minuteurs compris)
     * et rappelle cette méthode avec une nouvelle graine.
     */
    private static void ouvrirPartie(boolean modeHumain, long graine, FabriqueCombattant typeImpose,
                                     String nomPropose) {
        FabriqueCombattant type = typeImpose;
        String nom = nomPropose;
        if (modeHumain && type == null) {
            ChoixType.Choix choix = ChoixType.demander(TYPES, nomPropose == null ? "" : nomPropose)
                    .orElse(new ChoixType.Choix(nomPropose, TYPES.get(0)));
            type = choix.type();
            nom = choix.nom();
        }
        System.out.println(messageAccueil(modeHumain) + " Graine : " + graine);
        HumanPilot humain = modeHumain ? new HumanPilot() : null;
        Match match = creerMatch(ChargeurConfiguration.charger(), graine, humain, type, nom);
        String nomRetenu = nom;
        List<Runnable> aFermer = new ArrayList<>();
        BoutonBastion nouvelle = new BoutonBastion("Nouvelle partie", Theme.VERT);
        nouvelle.addActionListener(e -> {
            aFermer.forEach(Runnable::run);
            ouvrirPartie(modeHumain, System.currentTimeMillis(), null, nomRetenu);
        });
        if (humain == null) {
            ouvrirFenetres(match, nouvelle, aFermer);
        } else {
            ouvrirFenetreHumain(match, humain, nouvelle, aFermer);
        }
    }

    private static void ouvrirFenetreHumain(Match match, HumanPilot humain, BoutonBastion nouvelle,
                                            List<Runnable> aFermer) {
        ControleurPartie controleur = ControleurPartie.pour(match);
        ProxyPlateauJoueur vue = match.vueDe(IDENTIFIANT_HUMAIN);
        ControleurHumain controleurHumain = new ControleurHumain(match.plateau(), vue, controleur, humain,
                IDENTIFIANT_HUMAIN, DELAI_ROBOTS_MS);
        String nom = match.plateau().combattants().get(IDENTIFIANT_HUMAIN - 1).nom();
        FenetreJoueur fenetre = new FenetreJoueur(vue, nom, true);
        fenetre.ajouterEnBas(new PanneauActions(controleurHumain, fenetre.panneau(), fenetre.suivi()));
        fenetre.ajouterCommande(nouvelle);
        aFermer.add(controleurHumain::arreter);
        aFermer.add(fenetre::dispose);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLocationByPlatform(true);
        fenetre.setVisible(true);
        controleurHumain.demarrer();
    }

    private static void ouvrirFenetres(Match match, BoutonBastion nouvelle, List<Runnable> aFermer) {
        ControleurPartie controleur = ControleurPartie.pour(match);
        FenetrePrincipale principale = new FenetrePrincipale(match.plateau(), controleur);
        ControleurAuto auto = new ControleurAuto(controleur, DELAI_AUTO_MS);
        principale.ajouterEnBas(new BarreAutomatique(auto));
        aFermer.add(auto::arreter);
        aFermer.add(principale::dispose);
        principale.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        principale.setLocationByPlatform(true);
        principale.setVisible(true);

        // les vues des joueurs sont prêtes mais fermées : le bouton « Vues des joueurs » les ouvre
        List<FenetreJoueur> vues = new ArrayList<>();
        int decalage = 0;
        for (EtatCombattant combattant : match.plateau().combattants()) {
            decalage += DECALAGE_FENETRES;
            FenetreJoueur fenetre = new FenetreJoueur(match.vueDe(combattant.identifiant()), combattant.nom());
            fenetre.setLocation(principale.getX() + principale.getWidth() + decalage, principale.getY() + decalage);
            vues.add(fenetre);
            aFermer.add(fenetre::dispose);
        }
        principale.proposerVuesJoueurs(vues);
        principale.ajouterCommande(nouvelle);
    }
}
