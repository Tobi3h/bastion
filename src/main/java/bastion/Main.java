package bastion;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.config.JoueurConfigure;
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
import bastion.modele.generation.Generateurs;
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
import java.nio.file.Path;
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
 * <p>Avec {@code --console}, la partie se joue dans le terminal, sans Swing.
 *
 * <p>Avec {@code --tournoi [parties] [strategies]}, les robots s'affrontent sur de nombreuses
 * parties sans affichage et le programme donne le taux de victoire de chaque stratégie,
 * par exemple {@code --tournoi 300 chasseur,tacticien}.
 */
public final class Main {

    /** Nom affiché de l'application. */
    public static final String NOM_APPLICATION = "Bastion";
    /** Identifiant du combattant que le joueur humain contrôle avec l'option {@code --humain}. */
    public static final int IDENTIFIANT_HUMAIN = 1;

    /** Longueur maximale du nom saisi par le joueur humain. */
    private static final int LONGUEUR_NOM_MAX = 16;
    /** Les quatre types de combattants (caractéristiques par défaut), dans l'ordre de la rotation. */
    private static final List<FabriqueCombattant> TYPES = types(ConfigurationJeu.creerParDefaut());
    private static final int DISTANCE_DEPARTS = 4;
    private static final int DELAI_AUTO_MS = 500;
    private static final int DELAI_ROBOTS_MS = 650;
    private static final int DECALAGE_FENETRES = 40;

    /** Le fichier de paramétrage donné par {@code --config}, ou {@code null} pour la recherche habituelle. */
    private static Path fichierConfiguration;

    private Main() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * La configuration de la partie : le fichier donné par {@code --config}, sinon le
     * {@code bastion.properties} habituel.
     *
     * @return la configuration
     */
    static ConfigurationJeu chargerConfiguration() {
        return fichierConfiguration == null ? ChargeurConfiguration.charger()
                : ChargeurConfiguration.chargerFichier(fichierConfiguration);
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
     * Prépare une partie démarrée où un humain peut prendre la place du premier combattant.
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
                departs = Generateurs.pour(config, distance).generer(grille, config.getNombreJoueurs(), hasard);
            } catch (IllegalStateException grilleTropPetite) {
                if (distance == 1) {
                    throw new IllegalArgumentException("grille trop petite pour " + config.getNombreJoueurs()
                            + " joueurs", grilleTropPetite);
                }
            }
        }

        // Factory Method : chaque combattant est recruté par la fabrique de son type
        List<JoueurConfigure> joueurs = config.getJoueurs();
        List<Combattant> combattants = new ArrayList<>();
        for (int i = 0; i < config.getNombreJoueurs(); i++) {
            JoueurConfigure joueur = joueurs.get(i);
            boolean humainImpose = humain != null && i + 1 == IDENTIFIANT_HUMAIN;
            String nom = humainImpose && nomHumain != null ? nomDuJoueur(nomHumain) : joueur.nom();
            String type = humainImpose && typeHumain != null ? typeHumain.identifiantType() : joueur.type();
            FabriqueCombattant fabrique = fabriqueNommee(type, config).orElse(fabriquePour(i + 1, config));
            combattants.add(fabrique.recruter(i + 1, nom, departs.get(i)));
        }
        Partie partie = new Partie(grille, combattants, ordrePour(config, hasard), config.getNombreToursMax(),
                config);
        partie.demarrer();

        Map<Integer, Pilote> pilotes = new HashMap<>();
        for (Combattant combattant : combattants) {
            int identifiant = combattant.identifiant();
            Random hasardDuRobot = new Random(hasard.nextLong());
            String nomPilote = joueurs.get(identifiant - 1).pilote();
            Pilote pilote = new PiloteRobot(strategieNommee(nomPilote, config)
                    .orElse(strategiePour(identifiant, config)), hasardDuRobot);
            if (humain != null && identifiant == IDENTIFIANT_HUMAIN) {
                pilote = humain;
            } else if (JoueurConfigure.HUMAIN.equals(nomPilote)) {
                pilote = new HumanPilot();
            }
            pilotes.put(identifiant, pilote);
        }
        return new Match(partie, pilotes);
    }

    /**
     * La fabrique de chaque combattant (Factory Method) : Soldat, Sapeur, Tireur d'élite
     * puis Colosse, à tour de rôle.
     *
     * @param identifiant l'identifiant du combattant
     * @return la fabrique de son type
     */
    /**
     * L'ordre de passage : fixe, ou tiré au hasard à chaque tour selon {@code partie.ordre}.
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
        return fabriquePour(identifiant, ConfigurationJeu.creerParDefaut());
    }

    /**
     * La fabrique d'un combattant dans la rotation, avec les caractéristiques de la configuration.
     *
     * @param identifiant l'identifiant du combattant
     * @param config      les paramètres du jeu
     * @return la fabrique de son type
     */
    static FabriqueCombattant fabriquePour(int identifiant, ConfigurationJeu config) {
        List<FabriqueCombattant> types = types(config);
        return types.get((identifiant - 1) % types.size());       // à tour de rôle, comme les stratégies
    }

    /**
     * Les quatre types de combattants, dans l'ordre de la rotation : Colosse, Tireur d'élite, Sapeur, Soldat.
     *
     * @param config les paramètres du jeu, d'où viennent les caractéristiques de chaque type
     * @return une fabrique par type
     */
    public static List<FabriqueCombattant> types(ConfigurationJeu config) {
        return List.of(new FabriqueColosse(config), new FabriqueTireurElite(config), new FabriqueSapeur(config),
                new FabriqueSoldat(config));
    }

    /**
     * Retrouve un type de combattant d'après son nom (option {@code --type} de la ligne de commande).
     *
     * @param nom « soldat », « sapeur », « tireur » ou « colosse » (majuscules et accents ignorés)
     * @return la fabrique de ce type, ou vide si le nom est inconnu
     */
    static Optional<FabriqueCombattant> fabriqueNommee(String nom) {
        return fabriqueNommee(nom, ConfigurationJeu.creerParDefaut());
    }

    /**
     * Retrouve un type de combattant d'après son nom ou son identifiant, avec les caractéristiques de la
     * configuration.
     *
     * @param nom    « colosse », « soldat », « tireur », « sapeur »... (majuscules et accents ignorés)
     * @param config les paramètres du jeu
     * @return la fabrique de ce type, ou vide si le nom est inconnu
     */
    static Optional<FabriqueCombattant> fabriqueNommee(String nom, ConfigurationJeu config) {
        String cherche = sansAccents(nom.trim());
        if (cherche.isEmpty()) {
            return Optional.empty();
        }
        return types(config).stream().filter(f -> f.identifiantType().equals(cherche)
                || sansAccents(f.nomType()).startsWith(cherche)).findFirst();
    }

    /**
     * La stratégie d'un robot d'après son nom.
     *
     * @param nom    « aleatoire », « chasseur », « tactique » ou « tacticien »
     * @param config les paramètres du jeu
     * @return la stratégie, ou vide si le nom est inconnu (ou désigne un humain)
     */
    static Optional<StrategieRobot> strategieNommee(String nom, ConfigurationJeu config) {
        return switch (sansAccents(nom)) {
            case "aleatoire" -> Optional.of(new StrategieAleatoire());
            case "chasseur" -> Optional.of(new StrategieChasseur(config));
            case "tactique" -> Optional.of(new StrategieTactique());
            case "tacticien" -> Optional.of(new StrategieTacticien(config));
            default -> Optional.empty();
        };
    }

    /**
     * La même configuration où chaque joueur humain est remplacé par un robot tacticien. Utile là où
     * l'interface ne permet pas de faire jouer ces humains (console, tournoi).
     *
     * @param config les paramètres du jeu
     * @return la configuration sans humain
     */
    static ConfigurationJeu sansHumains(ConfigurationJeu config) {
        return config.avecJoueurs(config.getJoueurs().stream()
                .map(j -> j.estHumain() ? j.avecPilote("tacticien") : j).toList());
    }

    /**
     * Le nom sous lequel joue l'humain : celui qu'il a saisi, nettoyé. Vide, il devient « Atlas » ;
     * trop long, il est coupé ; s'il est déjà pris par un robot, on y ajoute « (toi) ».
     *
     * @param saisi le nom tapé par le joueur (peut être {@code null})
     * @return un nom utilisable
     */
    static String nomDuJoueur(String saisi) {
        List<JoueurConfigure> rotation = ConfigurationJeu.joueursParRotation(ConfigurationJeu.JOUEURS_MIN * 8);
        if (saisi == null || saisi.isBlank()) {
            return rotation.get(IDENTIFIANT_HUMAIN - 1).nom();
        }
        String nom = saisi.trim();
        if (nom.length() > LONGUEUR_NOM_MAX) {
            nom = nom.substring(0, LONGUEUR_NOM_MAX).trim();
        }
        for (int i = 0; i < rotation.size(); i++) {
            if (i != IDENTIFIANT_HUMAIN - 1 && rotation.get(i).nom().equalsIgnoreCase(nom)) {
                return nom + " (toi)";
            }
        }
        return nom;
    }

    private static String sansAccents(String texte) {
        return Normalizer.normalize(texte.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /**
     * La stratégie de chaque robot, à tour de rôle.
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
     * affronte les robots.
     *
     * @param args une graine facultative pour rejouer une partie, et les options {@code --humain}
     *             ou {@code --console}
     */
    public static void main(String[] args) {
        fichierConfiguration = null;
        boolean modeHumain = false;
        boolean modeConsole = false;
        FabriqueCombattant typeHumain = null;
        String nomHumain = null;
        Integer partiesTournoi = null;
        String strategiesTournoi = null;
        Long graineImposee = null;
        for (int i = 0; i < args.length; i++) {
            String argument = args[i];
            if ("--config".equals(argument) && i + 1 < args.length) {
                fichierConfiguration = Path.of(args[++i]);
            } else if ("--ecrire-config".equals(argument) && i + 1 < args.length) {
                Path cible = Path.of(args[++i]);
                ChargeurConfiguration.ecrireModele(cible);
                System.out.println("Modèle de paramétrage écrit dans " + cible.toAbsolutePath());
                return;
            } else if ("--humain".equals(argument)) {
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
                graineImposee = Long.parseLong(argument);
            }
        }
        ConfigurationJeu config = chargerConfiguration();
        long graine = graineImposee != null ? graineImposee
                : config.getGraine().orElse(System.currentTimeMillis());
        if (partiesTournoi != null) {
            // des parties entre robots sans aucun affichage, pour comparer les stratégies
            System.out.println("Tournoi de " + partiesTournoi + " parties. Graine : " + graine);
            System.out.println(LanceurTournoi.jouer(config, partiesTournoi,
                    strategiesTournoi, graine).resume());
            return;
        }
        if (modeConsole) {
            // la même partie et les mêmes robots, affichés dans le terminal (aucun Swing)
            System.out.println(messageAccueil(modeHumain) + " Graine : " + graine);
            HumanPilot humain = modeHumain ? new HumanPilot() : null;
            Match match = creerMatch(sansHumains(config), graine, humain, typeHumain, nomHumain);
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
        Match match = creerMatch(sansHumains(chargerConfiguration()), graine, humain, type, nom);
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
