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
     * Lit la configuration depuis bastion.properties ou bascule sur les valeurs par défaut.
     *
     * @return configuration prête pour le moteur de jeu
     */
    public static ConfigurationJeu charger() {
        Properties props = new Properties();

        try (InputStream flux = ChargeurConfiguration.class.getResourceAsStream(FICHIER_PROPERTIES)) {
            if (flux != null) {
                props.load(flux);
            }
        } catch (IOException e) {
            return ConfigurationJeu.creerParDefaut();
        }

        int largeur = lireEntier(props, "grille.largeur", ConfigurationJeu.LARGEUR_DEFAUT);
        int hauteur = lireEntier(props, "grille.hauteur", ConfigurationJeu.HAUTEUR_DEFAUT);
        int coutDepl = lireEntier(props, "cout.deplacement", ConfigurationJeu.COUT_DEPLACEMENT_DEFAUT);
        int coutBouclier = lireEntier(props, "cout.bouclier", ConfigurationJeu.COUT_BOUCLIER_DEFAUT);
        int degatsTir = lireEntier(props, "tir.degats", ConfigurationJeu.DEGATS_TIR_DEFAUT);
        int porteeTir = lireEntier(props, "tir.portee", ConfigurationJeu.PORTEE_TIR_DEFAUT);
        int degatsBombe = lireEntier(props, "bombe.degats", ConfigurationJeu.DEGATS_BOMBE_DEFAUT);
        int delaiBombe = lireEntier(props, "bombe.delai", ConfigurationJeu.DELAI_BOMBE_DEFAUT);
        int degatsMine = lireEntier(props, "mine.degats", ConfigurationJeu.DEGATS_MINE_DEFAUT);
        int energie = lireEntier(props, "combattant.energie_initiale", ConfigurationJeu.ENERGIE_DEFAUT);

        return new ConfigurationJeu(largeur, hauteur, coutDepl, coutBouclier,
                                    degatsTir, porteeTir, degatsBombe, delaiBombe,
                                    degatsMine, energie);
    }

    private static int lireEntier(Properties props, String cle, int valeurSecours) {
        String texte = props.getProperty(cle);
        if (texte == null) {
            return valeurSecours;
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            return valeurSecours;
        }
    }
}