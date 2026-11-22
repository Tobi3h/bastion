package bastion.config;

/**
 * US03 : Stocke les paramètres immuables d'une partie de Bastion.
 */
public class ConfigurationJeu {

    public static final int LARGEUR_DEFAUT = 10;
    public static final int HAUTEUR_DEFAUT = 10;
    public static final int TOURS_MAX_DEFAUT = 100;
    public static final int COUT_DEPLACEMENT_DEFAUT = 1;
    public static final int COUT_BOUCLIER_DEFAUT = 2;
    public static final int DEGATS_TIR_DEFAUT = 3;
    public static final int PORTEE_TIR_DEFAUT = 4;
    public static final int DEGATS_BOMBE_DEFAUT = 5;
    public static final int DELAI_BOMBE_DEFAUT = 3;
    public static final int DEGATS_MINE_DEFAUT = 4;
    public static final int ENERGIE_DEFAUT = 20;
    public static final int MINES_INITIALES_DEFAUT = 2;
    public static final int BOMBES_INITIALES_DEFAUT = 2;
    public static final int TIRS_INITIAUX_DEFAUT = 5;
    /** Nombre de joueurs par défaut. */
    public static final int NOMBRE_JOUEURS_DEFAUT = 4;
    /** Nombre minimal de joueurs (le sujet : « entre 2 et n joueurs »). */
    public static final int JOUEURS_MIN = 2;

    private final int largeurGrille;
    private final int hauteurGrille;
    private final int nombreToursMax;
    private final int coutDeplacement;
    private final int coutBouclier;
    private final int degatsTir;
    private final int porteeTir;
    private final int degatsBombe;
    private final int delaiBombe;
    private final int degatsMine;
    private final int energieInitiale;
    private final int minesInitiales;
    private final int bombesInitiales;
    private final int tirsInitiaux;
    /** Fixé à la création (voir {@link #avecNombreJoueurs(int)}), jamais modifié ensuite. */
    private int nombreJoueurs = NOMBRE_JOUEURS_DEFAUT;
    /** US19 : vrai si l'ordre de passage est tiré au hasard à chaque tour (fixé à la création). */
    private boolean ordreAleatoire;

    /**
     * Initialise une configuration avec les armes et les tours par défaut.
     *
     * @param largeurGrille   nombre de colonnes du plateau
     * @param hauteurGrille   nombre de lignes du plateau
     * @param coutDeplacement énergie dépensée pour un déplacement
     * @param coutBouclier    énergie dépensée pour lever le bouclier
     * @param degatsTir       points retirés lors d'un tir
     * @param porteeTir       portée maximale du tir en ligne droite
     * @param degatsBombe     dégâts de l'explosion d'une bombe
     * @param delaiBombe      délai en nombre de tours avant explosion
     * @param degatsMine      dégâts déclenchés par une mine
     * @param energieInitiale points de départ d'un combattant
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
     * @param porteeTir        portée maximale du tir en ligne droite
     * @param degatsBombe      dégâts de l'explosion d'une bombe
     * @param delaiBombe       délai en nombre de tours avant explosion
     * @param degatsMine       dégâts déclenchés par une mine
     * @param energieInitiale  points d'énergie de départ d'un combattant
     * @param minesInitiales   nombre de mines initiales par combattant
     * @param bombesInitiales  nombre de bombes initiales par combattant
     * @param tirsInitiaux     nombre de tirs initiaux par combattant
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
     * La même configuration avec un autre nombre de joueurs.
     *
     * @param nombre le nombre de joueurs, au moins {@link #JOUEURS_MIN} (le sujet : « entre 2 et n »)
     * @return une nouvelle configuration
     * @throws IllegalArgumentException s'il y a moins de deux joueurs
     */
    public ConfigurationJeu avecNombreJoueurs(int nombre) {
        if (nombre < JOUEURS_MIN) {
            throw new IllegalArgumentException("au moins " + JOUEURS_MIN + " joueurs attendus : " + nombre);
        }
        ConfigurationJeu copie = copie();
        copie.nombreJoueurs = nombre;
        return copie;
    }

    /**
     * La même configuration, avec un ordre de passage fixe ou tiré au hasard à chaque tour (US19).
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
     * Indique si l'ordre de passage est tiré au hasard à chaque tour.
     *
     * @return vrai pour l'ordre aléatoire, faux pour l'ordre fixe
     */
    public boolean isOrdreAleatoire() {
        return ordreAleatoire;
    }

    private ConfigurationJeu copie() {
        ConfigurationJeu copie = new ConfigurationJeu(largeurGrille, hauteurGrille, nombreToursMax, coutDeplacement,
                coutBouclier, degatsTir, porteeTir, degatsBombe, delaiBombe, degatsMine, energieInitiale,
                minesInitiales, bombesInitiales, tirsInitiaux);
        copie.nombreJoueurs = nombreJoueurs;
        copie.ordreAleatoire = ordreAleatoire;
        return copie;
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
     * Crée une configuration contenant les constantes par défaut du sujet.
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
}
