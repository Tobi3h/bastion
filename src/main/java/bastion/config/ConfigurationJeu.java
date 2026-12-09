package bastion.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stocke les paramètres immuables d'une partie de Bastion.
 *
 * <p>Les réglages de base passent par le constructeur ; les autres se changent avec les méthodes
 * {@code avec...}, qui renvoient chacune une copie modifiée : une configuration n'est jamais
 * modifiée après sa création.
 */
public class ConfigurationJeu implements Cloneable {

    public static final int LARGEUR_DEFAUT = 15;
    public static final int HAUTEUR_DEFAUT = 11;
    public static final int TOURS_MAX_DEFAUT = 150;
    public static final int COUT_DEPLACEMENT_DEFAUT = 1;
    public static final int COUT_BOUCLIER_DEFAUT = 4;
    /** Énergie dépensée par un tir. */
    public static final int COUT_TIR_DEFAUT = 2;
    /** Énergie dépensée pour poser une mine ou une bombe. */
    public static final int COUT_POSE_DEFAUT = 2;
    public static final int DEGATS_TIR_DEFAUT = 18;
    public static final int PORTEE_TIR_DEFAUT = 5;
    public static final int DEGATS_BOMBE_DEFAUT = 35;
    public static final int DELAI_BOMBE_DEFAUT = 3;
    public static final int DEGATS_MINE_DEFAUT = 30;
    public static final int ENERGIE_DEFAUT = 110;
    public static final int MINES_INITIALES_DEFAUT = 3;
    public static final int BOMBES_INITIALES_DEFAUT = 2;
    public static final int TIRS_INITIAUX_DEFAUT = 9;
    /** Nombre de joueurs par défaut. */
    public static final int NOMBRE_JOUEURS_DEFAUT = 4;
    /** Nombre minimal de joueurs. */
    public static final int JOUEURS_MIN = 2;
    /** Énergie rendue par une pastille. */
    public static final int ENERGIE_PASTILLE_DEFAUT = 25;
    /** Nombre de pastilles posées au début de la partie. */
    public static final int NOMBRE_PASTILLES_DEFAUT = 8;
    /** Proportion des cases occupées par des murs. */
    public static final double DENSITE_MURS_DEFAUT = 0.16;
    /** Densité de murs maximale : au-delà, l'arène serait trop fermée. */
    public static final double DENSITE_MURS_MAX = 0.5;

    /** Générateur d'arène : murs et pastilles placés par groupes symétriques. */
    public static final String GENERATEUR_SYMETRIQUE = "symetrique";
    /** Générateur d'arène : murs éparpillés au hasard. */
    public static final String GENERATEUR_ALEATOIRE = "aleatoire";
    /** Générateur d'arène : caverne aux galeries naturelles. */
    public static final String GENERATEUR_CAVERNE = "caverne";
    /** Les générateurs connus, dans l'ordre où l'interface les propose. */
    public static final List<String> GENERATEURS = List.of(GENERATEUR_SYMETRIQUE, GENERATEUR_ALEATOIRE,
            GENERATEUR_CAVERNE);

    /** Identifiant du type Colosse. */
    public static final String COLOSSE = "colosse";
    /** Identifiant du type Soldat. */
    public static final String SOLDAT = "soldat";
    /** Identifiant du type Tireur d'élite. */
    public static final String TIREUR = "tireur";
    /** Identifiant du type Sapeur. */
    public static final String SAPEUR = "sapeur";

    /** Caractéristiques par défaut de chaque type de combattant. */
    private static final Map<String, CaracteristiquesType> TYPES_DEFAUT = typesParDefaut();

    /** Noms proposés aux combattants, dans l'ordre des identifiants. */
    private static final String[] NOMS = {"Atlas", "Nova", "Orion", "Lyra", "Vega", "Rigel", "Sirius", "Altair",
        "Draco", "Electra", "Hydra", "Kepler", "Maia", "Pollux", "Rhea", "Titan"};
    /** Types attribués à tour de rôle quand les joueurs ne sont pas décrits un par un. */
    private static final String[] TYPES_ROTATION = {COLOSSE, TIREUR, SAPEUR, SOLDAT};
    /** Pilotes attribués à tour de rôle quand les joueurs ne sont pas décrits un par un. */
    private static final String[] PILOTES_ROTATION = {"chasseur", "tacticien", "tactique", "aleatoire"};

    private int largeurGrille;
    private int hauteurGrille;
    private int nombreToursMax;
    private final int coutDeplacement;
    private final int coutBouclier;
    private final int degatsTir;
    private final int porteeTir;
    private final int degatsBombe;
    private int delaiBombe;
    private final int degatsMine;
    private final int energieInitiale;
    private final int minesInitiales;
    private final int bombesInitiales;
    private final int tirsInitiaux;

    // Réglages modifiables par les méthodes « avec... » (sur une copie, jamais sur l'original)
    private int nombreJoueurs = NOMBRE_JOUEURS_DEFAUT;
    private boolean ordreAleatoire;
    private int coutTir = COUT_TIR_DEFAUT;
    private int coutPose = COUT_POSE_DEFAUT;
    private int energiePastille = ENERGIE_PASTILLE_DEFAUT;
    private int nombrePastilles = NOMBRE_PASTILLES_DEFAUT;
    private double densiteMurs = DENSITE_MURS_DEFAUT;
    private String generateur = GENERATEUR_SYMETRIQUE;
    private boolean reactionEnChaine = true;
    private boolean bouclierContreMines;
    private Long graine;
    private Map<String, CaracteristiquesType> types = TYPES_DEFAUT;
    private List<JoueurConfigure> joueurs = joueursParRotation(NOMBRE_JOUEURS_DEFAUT);

    /**
     * Initialise une configuration avec les armes et les tours par défaut.
     *
     * @param largeurGrille   nombre de colonnes du plateau
     * @param hauteurGrille   nombre de lignes du plateau
     * @param coutDeplacement énergie dépensée pour un déplacement
     * @param coutBouclier    énergie dépensée pour lever le bouclier
     * @param degatsTir       points retirés lors d'un tir
     * @param porteeTir       portée du tir d'un combattant sans type
     * @param degatsBombe     dégâts de l'explosion d'une bombe
     * @param delaiBombe      délai en nombre de tours avant explosion
     * @param degatsMine      dégâts déclenchés par une mine
     * @param energieInitiale points de départ d'un combattant sans type
     */
    public ConfigurationJeu(int largeurGrille, int hauteurGrille, int coutDeplacement,
                            int coutBouclier, int degatsTir, int porteeTir,
                            int degatsBombe, int delaiBombe, int degatsMine,
                            int energieInitiale) {
        this(largeurGrille, hauteurGrille, TOURS_MAX_DEFAUT, coutDeplacement,
             coutBouclier, degatsTir, porteeTir, degatsBombe, delaiBombe,
             degatsMine, energieInitiale, MINES_INITIALES_DEFAUT,
             BOMBES_INITIALES_DEFAUT, TIRS_INITIAUX_DEFAUT);
    }

    /**
     * Initialise une configuration complète.
     *
     * @param largeurGrille    nombre de colonnes du plateau
     * @param hauteurGrille    nombre de lignes du plateau
     * @param nombreToursMax   nombre maximal de tours autorisés
     * @param coutDeplacement  énergie dépensée pour un déplacement
     * @param coutBouclier     énergie dépensée pour lever le bouclier
     * @param degatsTir        points retirés lors d'un tir
     * @param porteeTir        portée du tir d'un combattant sans type
     * @param degatsBombe      dégâts de l'explosion d'une bombe
     * @param delaiBombe       délai en nombre de tours avant explosion
     * @param degatsMine       dégâts déclenchés par une mine
     * @param energieInitiale  énergie de départ d'un combattant sans type
     * @param minesInitiales   mines de départ d'un combattant sans type
     * @param bombesInitiales  bombes de départ d'un combattant sans type
     * @param tirsInitiaux     tirs de départ d'un combattant sans type
     */
    public ConfigurationJeu(int largeurGrille, int hauteurGrille, int nombreToursMax,
                            int coutDeplacement, int coutBouclier, int degatsTir,
                            int porteeTir, int degatsBombe, int delaiBombe,
                            int degatsMine, int energieInitiale, int minesInitiales,
                            int bombesInitiales, int tirsInitiaux) {
        this.largeurGrille = largeurGrille;
        this.hauteurGrille = hauteurGrille;
        this.nombreToursMax = nombreToursMax;
        this.coutDeplacement = coutDeplacement;
        this.coutBouclier = coutBouclier;
        this.degatsTir = degatsTir;
        this.porteeTir = porteeTir;
        this.degatsBombe = degatsBombe;
        this.delaiBombe = delaiBombe;
        this.degatsMine = degatsMine;
        this.energieInitiale = energieInitiale;
        this.minesInitiales = minesInitiales;
        this.bombesInitiales = bombesInitiales;
        this.tirsInitiaux = tirsInitiaux;
    }

    /**
     * Crée une configuration contenant les valeurs par défaut.
     *
     * @return configuration de base
     */
    public static ConfigurationJeu creerParDefaut() {
        return new ConfigurationJeu(
            LARGEUR_DEFAUT, HAUTEUR_DEFAUT, TOURS_MAX_DEFAUT,
            COUT_DEPLACEMENT_DEFAUT, COUT_BOUCLIER_DEFAUT,
            DEGATS_TIR_DEFAUT, PORTEE_TIR_DEFAUT,
            DEGATS_BOMBE_DEFAUT, DELAI_BOMBE_DEFAUT,
            DEGATS_MINE_DEFAUT, ENERGIE_DEFAUT,
            MINES_INITIALES_DEFAUT, BOMBES_INITIALES_DEFAUT,
            TIRS_INITIAUX_DEFAUT
        );
    }

    // ===================================================================== copies modifiées

    private ConfigurationJeu copie() {
        try {
            return (ConfigurationJeu) clone();
        } catch (CloneNotSupportedException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /**
     * La même configuration avec un autre nombre de joueurs. Les joueurs déjà décrits sont gardés ;
     * il en est ajouté ou retiré à la fin, avec les noms, types et pilotes de la rotation habituelle.
     *
     * @param nombre le nombre de joueurs, au moins {@link #JOUEURS_MIN}
     * @return une nouvelle configuration
     * @throws IllegalArgumentException s'il y a moins de deux joueurs
     */
    public ConfigurationJeu avecNombreJoueurs(int nombre) {
        if (nombre < JOUEURS_MIN) {
            throw new IllegalArgumentException("au moins " + JOUEURS_MIN + " joueurs attendus : " + nombre);
        }
        List<JoueurConfigure> liste = new ArrayList<>(joueurs.subList(0, Math.min(nombre, joueurs.size())));
        List<JoueurConfigure> rotation = joueursParRotation(nombre);
        for (int i = liste.size(); i < nombre; i++) {
            liste.add(rotation.get(i));
        }
        ConfigurationJeu copie = copie();
        copie.joueurs = List.copyOf(liste);
        copie.nombreJoueurs = nombre;
        return copie;
    }

    /**
     * La même configuration avec des joueurs décrits un par un.
     *
     * @param liste les joueurs, au moins {@link #JOUEURS_MIN}
     * @return une nouvelle configuration
     * @throws IllegalArgumentException s'il y a moins de deux joueurs
     */
    public ConfigurationJeu avecJoueurs(List<JoueurConfigure> liste) {
        if (liste.size() < JOUEURS_MIN) {
            throw new IllegalArgumentException("au moins " + JOUEURS_MIN + " joueurs attendus : " + liste.size());
        }
        ConfigurationJeu copie = copie();
        copie.joueurs = List.copyOf(liste);
        copie.nombreJoueurs = liste.size();
        return copie;
    }

    /**
     * La même configuration, avec un ordre de passage fixe ou tiré au hasard à chaque tour.
     *
     * @param aleatoire vrai pour un ordre tiré au hasard à chaque tour
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecOrdreAleatoire(boolean aleatoire) {
        ConfigurationJeu copie = copie();
        copie.ordreAleatoire = aleatoire;
        return copie;
    }

    /**
     * La même configuration avec d'autres coûts pour le tir et la pose d'un engin.
     *
     * @param tir  énergie dépensée par un tir (positive ou nulle)
     * @param pose énergie dépensée pour poser une mine ou une bombe (positive ou nulle)
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecCoutsArmes(int tir, int pose) {
        if (tir < 0 || pose < 0) {
            throw new IllegalArgumentException("un coût ne peut pas être négatif");
        }
        ConfigurationJeu copie = copie();
        copie.coutTir = tir;
        copie.coutPose = pose;
        return copie;
    }

    /**
     * La même configuration avec une autre arène.
     *
     * @param nomGenerateur   l'un des {@link #GENERATEURS}
     * @param densite         proportion de murs, ramenée entre 0 et {@link #DENSITE_MURS_MAX}
     * @param pastilles       nombre de pastilles (positif ou nul)
     * @param energieParPastille énergie rendue par une pastille (au moins 1)
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecArene(String nomGenerateur, double densite, int pastilles, int energieParPastille) {
        if (!GENERATEURS.contains(nomGenerateur)) {
            throw new IllegalArgumentException("générateur inconnu : " + nomGenerateur);
        }
        if (pastilles < 0 || energieParPastille < 1) {
            throw new IllegalArgumentException("pastilles invalides");
        }
        ConfigurationJeu copie = copie();
        copie.generateur = nomGenerateur;
        copie.densiteMurs = Math.clamp(densite, 0, DENSITE_MURS_MAX);
        copie.nombrePastilles = pastilles;
        copie.energiePastille = energieParPastille;
        return copie;
    }

    /**
     * La même configuration avec d'autres règles pour les explosions.
     *
     * @param enChaine        vrai si une explosion fait sauter les engins pris dans son souffle
     * @param bouclierMines   vrai si le bouclier protège aussi des mines
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecExplosions(boolean enChaine, boolean bouclierMines) {
        ConfigurationJeu copie = copie();
        copie.reactionEnChaine = enChaine;
        copie.bouclierContreMines = bouclierMines;
        return copie;
    }

    /**
     * La même configuration avec d'autres caractéristiques pour un type de combattant.
     *
     * @param type            identifiant du type ({@link #COLOSSE}, {@link #SOLDAT}...)
     * @param caracteristiques ses nouvelles caractéristiques
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecType(String type, CaracteristiquesType caracteristiques) {
        Objects.requireNonNull(caracteristiques, "caracteristiques");
        Map<String, CaracteristiquesType> nouveaux = new LinkedHashMap<>(types);
        nouveaux.put(type, caracteristiques);
        ConfigurationJeu copie = copie();
        copie.types = Map.copyOf(nouveaux);
        return copie;
    }

    /**
     * La même configuration avec une autre taille d'arène.
     *
     * @param largeur nombre de colonnes (au moins 2)
     * @param hauteur nombre de lignes (au moins 2)
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecGrille(int largeur, int hauteur) {
        if (largeur < 2 || hauteur < 2) {
            throw new IllegalArgumentException("grille trop petite : " + largeur + " x " + hauteur);
        }
        ConfigurationJeu copie = copie();
        copie.largeurGrille = largeur;
        copie.hauteurGrille = hauteur;
        return copie;
    }

    /**
     * La même configuration avec une autre durée de partie et un autre délai des bombes.
     *
     * @param toursMax nombre maximal de tours (au moins 1)
     * @param delai    nombre de tours avant l'explosion d'une bombe (au moins 1)
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecDurees(int toursMax, int delai) {
        if (toursMax < 1 || delai < 1) {
            throw new IllegalArgumentException("durées invalides : " + toursMax + ", " + delai);
        }
        ConfigurationJeu copie = copie();
        copie.nombreToursMax = toursMax;
        copie.delaiBombe = delai;
        return copie;
    }

    /**
     * La même configuration avec une graine imposée : la même graine rejoue la même partie.
     *
     * @param nouvelleGraine la graine, ou {@code null} pour une partie différente à chaque fois
     * @return une nouvelle configuration
     */
    public ConfigurationJeu avecGraine(Long nouvelleGraine) {
        ConfigurationJeu copie = copie();
        copie.graine = nouvelleGraine;
        return copie;
    }

    // ===================================================================== valeurs par défaut

    private static Map<String, CaracteristiquesType> typesParDefaut() {
        Map<String, CaracteristiquesType> types = new LinkedHashMap<>();
        types.put(COLOSSE, new CaracteristiquesType(150, 1, 1, 5, 4, 25));
        types.put(SOLDAT, new CaracteristiquesType(110, 3, 2, 9, 5, 0));
        types.put(TIREUR, new CaracteristiquesType(85, 1, 1, 16, 8, 0));
        types.put(SAPEUR, new CaracteristiquesType(95, 6, 5, 3, 4, 10));
        return Map.copyOf(types);
    }

    /**
     * Des joueurs aux noms, types et pilotes attribués à tour de rôle.
     *
     * @param nombre le nombre de joueurs
     * @return la liste des joueurs
     */
    public static List<JoueurConfigure> joueursParRotation(int nombre) {
        List<JoueurConfigure> liste = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            String nom = i < NOMS.length ? NOMS[i] : "Joueur " + (i + 1);
            liste.add(new JoueurConfigure(nom, TYPES_ROTATION[i % TYPES_ROTATION.length],
                    PILOTES_ROTATION[i % PILOTES_ROTATION.length]));
        }
        return List.copyOf(liste);
    }

    // ===================================================================== lecture

    /**
     * Indique si l'ordre de passage est tiré au hasard à chaque tour.
     *
     * @return vrai pour l'ordre aléatoire, faux pour l'ordre fixe
     */
    public boolean isOrdreAleatoire() {
        return ordreAleatoire;
    }

    /**
     * Le nombre de joueurs de la partie.
     *
     * @return au moins {@link #JOUEURS_MIN}
     */
    public int getNombreJoueurs() {
        return nombreJoueurs;
    }

    /**
     * Les joueurs de la partie, un par combattant, dans l'ordre des identifiants.
     *
     * @return exactement {@link #getNombreJoueurs()} joueurs
     */
    public List<JoueurConfigure> getJoueurs() {
        return joueurs;
    }

    /**
     * Les caractéristiques d'un type de combattant.
     *
     * @param type identifiant du type
     * @return ses caractéristiques, ou celles du combattant de base si le type est inconnu
     */
    public CaracteristiquesType caracteristiques(String type) {
        CaracteristiquesType connues = types.get(type);
        if (connues != null) {
            return connues;
        }
        return new CaracteristiquesType(energieInitiale, minesInitiales, bombesInitiales, tirsInitiaux,
                Math.max(CaracteristiquesType.PORTEE_MIN, porteeTir), 0);
    }

    /**
     * La graine imposée par le paramétrage.
     *
     * @return la graine, ou vide pour une partie différente à chaque fois
     */
    public Optional<Long> getGraine() {
        return Optional.ofNullable(graine);
    }

    public int getLargeurGrille() {
        return this.largeurGrille;
    }

    public int getHauteurGrille() {
        return this.hauteurGrille;
    }

    public int getNombreToursMax() {
        return this.nombreToursMax;
    }

    public int getCoutDeplacement() {
        return this.coutDeplacement;
    }

    public int getCoutBouclier() {
        return this.coutBouclier;
    }

    public int getCoutTir() {
        return this.coutTir;
    }

    public int getCoutPose() {
        return this.coutPose;
    }

    public int getDegatsTir() {
        return this.degatsTir;
    }

    public int getPorteeTir() {
        return this.porteeTir;
    }

    public int getDegatsBombe() {
        return this.degatsBombe;
    }

    public int getDelaiBombe() {
        return this.delaiBombe;
    }

    public int getDegatsMine() {
        return this.degatsMine;
    }

    public int getEnergieInitiale() {
        return this.energieInitiale;
    }

    public int getMinesInitiales() {
        return this.minesInitiales;
    }

    public int getBombesInitiales() {
        return this.bombesInitiales;
    }

    public int getTirsInitiaux() {
        return this.tirsInitiaux;
    }

    public int getEnergiePastille() {
        return this.energiePastille;
    }

    public int getNombrePastilles() {
        return this.nombrePastilles;
    }

    public double getDensiteMurs() {
        return this.densiteMurs;
    }

    public String getGenerateur() {
        return this.generateur;
    }

    public boolean isReactionEnChaine() {
        return this.reactionEnChaine;
    }

    public boolean isBouclierContreMines() {
        return this.bouclierContreMines;
    }
}
