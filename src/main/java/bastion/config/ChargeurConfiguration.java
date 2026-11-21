package bastion.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * US03 : Lit le fichier bastion.properties et produit une instance de ConfigurationJeu.
 */
public final class ChargeurConfiguration {

    private static final String FICHIER_PROPERTIES = "/bastion.properties";

    private ChargeurConfiguration() {
        // Classe utilitaire : pas d'instanciation
    }

    /**
     * Lit la configuration depuis le fichier par défaut bastion.properties.
     *
     * @return configuration prête pour le moteur de jeu
     */
    public static ConfigurationJeu charger() {
        try (InputStream flux = ChargeurConfiguration.class.getResourceAsStream(FICHIER_PROPERTIES)) {
            return charger(flux);
        } catch (IOException e) {
            System.err.println("[AVERTISSEMENT] Impossible de lire " + FICHIER_PROPERTIES
                    + ", utilisation des réglages par défaut.");
            return ConfigurationJeu.creerParDefaut();
        }
    }

    /**
     * Lit la configuration depuis un flux de propriétés fourni ou applique les valeurs par défaut.
     *
     * @param flux flux d'entrée contenant les propriétés au format clé=valeur
     * @return configuration prête pour le moteur de jeu
     */
    public static ConfigurationJeu charger(InputStream flux) {
        if (flux == null) {
            return ConfigurationJeu.creerParDefaut();
        }

        Properties props = new Properties();
        try {
            props.load(flux);
        } catch (IOException e) {
            System.err.println("[AVERTISSEMENT] Erreur lors de la lecture du flux de configuration : "
                    + e.getMessage());
            return ConfigurationJeu.creerParDefaut();
        }

        int largeur = lireEntier(props, "grille.largeur", ConfigurationJeu.LARGEUR_DEFAUT, 2);
        int hauteur = lireEntier(props, "grille.hauteur", ConfigurationJeu.HAUTEUR_DEFAUT, 2);
        int toursMax = lireEntier(props, "tours.max", ConfigurationJeu.TOURS_MAX_DEFAUT, 1);
        int coutDepl = lireEntier(props, "cout.deplacement", ConfigurationJeu.COUT_DEPLACEMENT_DEFAUT, 0);
        int coutBouclier = lireEntier(props, "cout.bouclier", ConfigurationJeu.COUT_BOUCLIER_DEFAUT, 0);
        int degatsTir = lireEntier(props, "tir.degats", ConfigurationJeu.DEGATS_TIR_DEFAUT, 0);
        int porteeTir = lireEntier(props, "tir.portee", ConfigurationJeu.PORTEE_TIR_DEFAUT, 1);
        int degatsBombe = lireEntier(props, "bombe.degats", ConfigurationJeu.DEGATS_BOMBE_DEFAUT, 0);
        int delaiBombe = lireEntier(props, "bombe.delai", ConfigurationJeu.DELAI_BOMBE_DEFAUT, 1);
        int degatsMine = lireEntier(props, "mine.degats", ConfigurationJeu.DEGATS_MINE_DEFAUT, 0);
        int energie = lireEntier(props, "combattant.energie_initiale", ConfigurationJeu.ENERGIE_DEFAUT, 1);
        int mines = lireEntier(props, "combattant.mines_initiales",
                               ConfigurationJeu.MINES_INITIALES_DEFAUT, 0);
        int bombes = lireEntier(props, "combattant.bombes_initiales",
                                ConfigurationJeu.BOMBES_INITIALES_DEFAUT, 0);
        int tirs = lireEntier(props, "combattant.tirs_initiaux", ConfigurationJeu.TIRS_INITIAUX_DEFAUT, 0);

        int joueurs = lireEntier(props, "joueurs.nombre", ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT,
                                 ConfigurationJeu.JOUEURS_MIN);
        if (joueurs > ConfigurationJeu.JOUEURS_MAX) {
            System.err.println("[AVERTISSEMENT] Configuration : au plus " + ConfigurationJeu.JOUEURS_MAX
                    + " joueurs ('joueurs.nombre' = " + joueurs + "). Utilisation de la valeur par défaut ("
                    + ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT + ").");
            joueurs = ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT;
        }

        return new ConfigurationJeu(largeur, hauteur, toursMax, coutDepl, coutBouclier,
                                    degatsTir, porteeTir, degatsBombe, delaiBombe,
                                    degatsMine, energie, mines, bombes, tirs).avecNombreJoueurs(joueurs);
    }

    private static int lireEntier(Properties props, String cle, int valeurSecours, int minimum) {
        String texte = props.getProperty(cle);
        if (texte == null) {
            return valeurSecours;
        }
        try {
            int valeur = Integer.parseInt(texte.trim());
            if (valeur < minimum) {
                System.err.println("[AVERTISSEMENT] Configuration : la valeur pour '" + cle
                        + "' (" + valeur + ") est inférieure au minimum autorisé (" + minimum
                        + "). Utilisation de la valeur par défaut (" + valeurSecours + ").");
                return valeurSecours;
            }
            return valeur;
        } catch (NumberFormatException e) {
            System.err.println("[AVERTISSEMENT] Configuration : valeur invalide pour '" + cle
                    + "' ('" + texte + "'). Utilisation de la valeur par défaut (" + valeurSecours + ").");
            return valeurSecours;
        }
    }
}
