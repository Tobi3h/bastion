package bastion.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * US03 : Lit le fichier bastion.properties et produit une instance de ConfigurationJeu.
 *
 * <p>On peut changer les réglages sans recompiler : un fichier {@code bastion.properties} posé dans
 * le dossier courant, ou à côté de {@code bastion.jar}, est lu à la place de celui du jar.
 */
public final class ChargeurConfiguration {

    private static final String NOM_FICHIER = "bastion.properties";
    private static final String FICHIER_PROPERTIES = "/" + NOM_FICHIER;

    private ChargeurConfiguration() {
        // Classe utilitaire : pas d'instanciation
    }

    /**
     * Lit la configuration depuis le fichier par défaut bastion.properties.
     *
     * @return configuration prête pour le moteur de jeu
     */
    public static ConfigurationJeu charger() {
        return chargerDepuis(dossiersExternes());
    }

    /**
     * Lit le premier {@code bastion.properties} trouvé dans ces dossiers, sinon celui du jar.
     *
     * @param dossiers les dossiers à examiner, dans l'ordre
     * @return configuration prête pour le moteur de jeu
     */
    static ConfigurationJeu chargerDepuis(List<Path> dossiers) {
        for (Path dossier : dossiers) {
            Path fichier = dossier.resolve(NOM_FICHIER);
            if (Files.isRegularFile(fichier)) {
                try (InputStream flux = Files.newInputStream(fichier)) {
                    System.err.println("[Configuration] réglages lus dans " + fichier.toAbsolutePath());
                    return charger(flux);
                } catch (IOException e) {
                    System.err.println("[AVERTISSEMENT] Impossible de lire " + fichier + " : " + e.getMessage());
                }
            }
        }
        return chargerDepuisLeJar();
    }

    /** Le dossier courant, puis le dossier qui contient le jar (ou les classes compilées). */
    private static List<Path> dossiersExternes() {
        List<Path> dossiers = new ArrayList<>();
        dossiers.add(Path.of("").toAbsolutePath());
        try {
            Path emplacement = Path.of(ChargeurConfiguration.class.getProtectionDomain().getCodeSource()
                    .getLocation().toURI());
            if (Files.isRegularFile(emplacement)) {          // lancé depuis bastion.jar
                dossiers.add(emplacement.toAbsolutePath().getParent());
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            // emplacement inconnu : on se contente du dossier courant
        }
        return dossiers;
    }

    private static ConfigurationJeu chargerDepuisLeJar() {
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
            props.load(new InputStreamReader(flux, StandardCharsets.UTF_8));   // accents du fichier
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
        int maxPourLaGrille = Math.max(ConfigurationJeu.JOUEURS_MIN, largeur * hauteur / 2);
        if (joueurs > maxPourLaGrille) {
            System.err.println("[AVERTISSEMENT] Configuration : une grille " + largeur + " x " + hauteur
                    + " accueille au plus " + maxPourLaGrille + " joueurs ('joueurs.nombre' = " + joueurs
                    + "). Utilisation de " + maxPourLaGrille + " joueurs.");
            joueurs = maxPourLaGrille;
        }

        return new ConfigurationJeu(largeur, hauteur, toursMax, coutDepl, coutBouclier,
                                    degatsTir, porteeTir, degatsBombe, delaiBombe,
                                    degatsMine, energie, mines, bombes, tirs).avecNombreJoueurs(joueurs)
                .avecOrdreAleatoire(lireOrdreAleatoire(props));
    }

    /** US19 : « partie.ordre » vaut « fixe » (par défaut) ou « aleatoire ». */
    private static boolean lireOrdreAleatoire(Properties props) {
        String texte = props.getProperty("partie.ordre");
        if (texte == null) {
            return false;
        }
        String valeur = Normalizer.normalize(texte.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (!valeur.equals("aleatoire") && !valeur.equals("fixe")) {
            System.err.println("[AVERTISSEMENT] Configuration : 'partie.ordre' vaut « fixe » ou « aleatoire » ('"
                    + texte + "'). Utilisation de l'ordre fixe.");
        }
        return valeur.equals("aleatoire");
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
