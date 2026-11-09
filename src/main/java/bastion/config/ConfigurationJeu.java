package bastion.config;

/**
 * US03 : Stocke les paramètres immuables d'une partie de Bastion.
 */
public class ConfigurationJeu {

    public static final int LARGEUR_DEFAUT = 10;
    public static final int HAUTEUR_DEFAUT = 10;
    public static final int COUT_DEPLACEMENT_DEFAUT = 1;
    public static final int COUT_BOUCLIER_DEFAUT = 2;
    public static final int DEGATS_TIR_DEFAUT = 3;
    public static final int PORTEE_TIR_DEFAUT = 4;
    public static final int DEGATS_BOMBE_DEFAUT = 5;
    public static final int DELAI_BOMBE_DEFAUT = 3;
    public static final int DEGATS_MINE_DEFAUT = 4;
    public static final int ENERGIE_DEFAUT = 20;

    private final int largeurGrille;
    private final int hauteurGrille;
    private final int coutDeplacement;
    private final int coutBouclier;
    private final int degatsTir;
    private final int porteeTir;
    private final int degatsBombe;
    private final int delaiBombe;
    private final int degatsMine;
    private final int energieInitiale;

    /**
     * Initialise une configuration complète.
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
        this.largeurGrille = largeurGrille;
        this.hauteurGrille = hauteurGrille;
        this.coutDeplacement = coutDeplacement;
        this.coutBouclier = coutBouclier;
        this.degatsTir = degatsTir;
        this.porteeTir = porteeTir;
        this.degatsBombe = degatsBombe;
        this.delaiBombe = delaiBombe;
        this.degatsMine = degatsMine;
        this.energieInitiale = energieInitiale;
    }

    /**
     * Crée une configuration contenant les constantes par défaut du sujet.
     *
     * @return configuration de base
     */
    public static ConfigurationJeu creerParDefaut() {
        return new ConfigurationJeu(
            LARGEUR_DEFAUT, HAUTEUR_DEFAUT,
            COUT_DEPLACEMENT_DEFAUT, COUT_BOUCLIER_DEFAUT,
            DEGATS_TIR_DEFAUT, PORTEE_TIR_DEFAUT,
            DEGATS_BOMBE_DEFAUT, DELAI_BOMBE_DEFAUT,
            DEGATS_MINE_DEFAUT, ENERGIE_DEFAUT
        );
    }

    public int getLargeurGrille() {
        return this.largeurGrille;
    }

    public int getHauteurGrille() {
        return this.hauteurGrille;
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
}