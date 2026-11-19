package bastion;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.controleur.ControleurAuto;
import bastion.controleur.ControleurPartie;
import bastion.ia.StrategieAleatoire;
import bastion.match.Match;
import bastion.match.Pilote;
import bastion.match.PiloteRobot;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.generation.GenerateurAleatoire;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.vue.BarreAutomatique;
import bastion.vue.FenetreJoueur;
import bastion.vue.FenetrePrincipale;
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
 */
public final class Main {

    /** Nom affiché de l'application. */
    public static final String NOM_APPLICATION = "Bastion";
    /** Nombre de combattants de la partie. */
    public static final int NOMBRE_COMBATTANTS = 4;

    private static final String[] NOMS = {"Alpha", "Bravo", "Charlie", "Delta"};
    private static final int TOURS_MAX = 100;
    // Munitions de départ (US04 les fera dépendre du type de combattant)
    private static final int MINES = 2;
    private static final int BOMBES = 2;
    private static final int TIRS = 5;
    // Remplissage de la grille (US12)
    private static final int MURS = 12;
    private static final int PASTILLES = 6;
    private static final int ENERGIE_PASTILLE = 5;
    private static final int DISTANCE_DEPARTS = 4;
    private static final int DELAI_AUTO_MS = 500;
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
        Random hasard = new Random(graine);
        Grille grille = new Grille(config.getHauteurGrille(), config.getLargeurGrille());
        List<Position> departs = new GenerateurAleatoire(MURS, PASTILLES, ENERGIE_PASTILLE, DISTANCE_DEPARTS)
                .generer(grille, NOMBRE_COMBATTANTS, hasard);

        List<CombattantBase> combattants = new ArrayList<>();
        for (int i = 0; i < NOMBRE_COMBATTANTS; i++) {
            combattants.add(new CombattantBase(i + 1, NOMS[i], departs.get(i), config.getEnergieInitiale(),
                    MINES, BOMBES, TIRS));
        }
        Partie partie = new Partie(grille, combattants, new OrdreFixe(), TOURS_MAX, config);
        partie.demarrer();

        Map<Integer, Pilote> pilotes = new HashMap<>();
        for (CombattantBase combattant : combattants) {
            Random hasardDuRobot = new Random(hasard.nextLong());
            pilotes.put(combattant.identifiant(), new PiloteRobot(new StrategieAleatoire(), hasardDuRobot));
        }
        return new Match(partie, pilotes);
    }

    /**
     * Lance l'application : la fenêtre principale (bouton Suivant et mode Auto) et une fenêtre par
     * joueur.
     *
     * @param args une graine facultative, pour rejouer une partie
     */
    public static void main(String[] args) {
        long graine = args.length > 0 ? Long.parseLong(args[0]) : System.currentTimeMillis();
        System.out.println(messageAccueil() + " Graine : " + graine);
        Match match = creerMatch(ChargeurConfiguration.charger(), graine);
        SwingUtilities.invokeLater(() -> ouvrirFenetres(match));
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
