package bastion;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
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
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.BarreAutomatique;
import bastion.vue.FenetreJoueur;
import bastion.vue.FenetrePrincipale;
import bastion.vue.PanneauActions;
import bastion.vue.Theme;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
 */
public final class Main {

    /** Nom affiché de l'application. */
    public static final String NOM_APPLICATION = "Bastion";
    /** Identifiant du combattant que le joueur humain contrôle avec l'option {@code --humain}. */
    public static final int IDENTIFIANT_HUMAIN = 1;

    /** Les noms des combattants (alphabet radio : chaque initiale est différente). */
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
            combattants.add(fabriquePour(i + 1).recruter(i + 1, nom, departs.get(i)));
        }
        Partie partie = new Partie(grille, combattants, new OrdreFixe(), TOURS_MAX, config);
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
    static FabriqueCombattant fabriquePour(int identifiant) {
        return switch ((identifiant - 1) % 4) {       // à tour de rôle, comme les stratégies
            case 0 -> new FabriqueSoldat();
            case 1 -> new FabriqueSapeur();
            case 2 -> new FabriqueTireurElite();
            default -> new FabriqueColosse();
        };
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
        long graine = System.currentTimeMillis();
        for (String argument : args) {
            if ("--humain".equals(argument)) {
                modeHumain = true;
            } else if ("--console".equalsIgnoreCase(argument)) {
                modeConsole = true;
            } else {
                graine = Long.parseLong(argument);
            }
        }
        System.out.println(messageAccueil() + " Graine : " + graine);
        HumanPilot humain = modeHumain ? new HumanPilot() : null;
        Match match = creerMatch(ChargeurConfiguration.charger(), graine, humain);
        if (modeConsole) {
            // US23 : la même partie et les mêmes robots, affichés dans le terminal (aucun Swing)
            new PartieConsole(match, humain, System.in, System.out).lancer();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            if (humain == null) {
                ouvrirFenetres(match);
            } else {
                ouvrirFenetreHumain(match, humain);
            }
        });
    }

    private static void ouvrirFenetreHumain(Match match, HumanPilot humain) {
        ControleurPartie controleur = ControleurPartie.pour(match);
        ProxyPlateauJoueur vue = match.vueDe(IDENTIFIANT_HUMAIN);
        ControleurHumain controleurHumain = new ControleurHumain(match.plateau(), vue, controleur, humain,
                IDENTIFIANT_HUMAIN, DELAI_ROBOTS_MS);
        FenetreJoueur fenetre = new FenetreJoueur(vue, NOMS[IDENTIFIANT_HUMAIN - 1], true);
        fenetre.ajouterEnBas(new PanneauActions(controleurHumain, fenetre.panneau(), fenetre.suivi()));
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLocationByPlatform(true);
        fenetre.setVisible(true);
        controleurHumain.demarrer();
    }

    private static void ouvrirFenetres(Match match) {
        ControleurPartie controleur = ControleurPartie.pour(match);
        FenetrePrincipale principale = new FenetrePrincipale(match.plateau(), controleur);
        principale.ajouterEnBas(new BarreAutomatique(new ControleurAuto(controleur, DELAI_AUTO_MS)));
        principale.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        principale.setLocationByPlatform(true);
        principale.setVisible(true);

        int decalage = 0;
        for (EtatCombattant combattant : match.plateau().combattants()) {
            decalage += DECALAGE_FENETRES;
            FenetreJoueur fenetre = new FenetreJoueur(match.vueDe(combattant.identifiant()), combattant.nom());
            fenetre.setLocation(principale.getX() + principale.getWidth() + decalage, principale.getY() + decalage);
            fenetre.setVisible(true);
        }
    }
}
