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
 * Lit le fichier bastion.properties et produit une instance de ConfigurationJeu.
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

    /**
     * Lit un fichier de paramétrage précis (option {@code --config}).
     *
     * @param fichier le fichier {@code .properties}
     * @return configuration prête pour le moteur de jeu ; celle par défaut si le fichier est illisible
     */
    public static ConfigurationJeu chargerFichier(Path fichier) {
        try (InputStream flux = Files.newInputStream(fichier)) {
            System.err.println("[Configuration] réglages lus dans " + fichier.toAbsolutePath());
            return charger(flux);
        } catch (IOException e) {
            System.err.println("[AVERTISSEMENT] Impossible de lire " + fichier + " : " + e.getMessage()
                    + ". Utilisation des réglages par défaut.");
            return ConfigurationJeu.creerParDefaut();
        }
    }

    /**
     * Écrit le fichier de paramétrage commenté livré avec le jeu, comme modèle à modifier
     * (option {@code --ecrire-config}).
     *
     * @param cible le fichier à créer (remplacé s'il existe)
     * @throws IllegalStateException si l'écriture échoue
     */
    public static void ecrireModele(Path cible) {
        try (InputStream flux = ChargeurConfiguration.class.getResourceAsStream(FICHIER_PROPERTIES)) {
            if (flux == null) {
                throw new IllegalStateException("modèle de paramétrage absent du jar");
            }
            Files.copy(flux, cible, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("impossible d'écrire " + cible + " : " + e.getMessage(), e);
        }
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
        List<JoueurConfigure> liste = lireJoueurs(props);
        if (liste.size() >= ConfigurationJeu.JOUEURS_MIN) {
            joueurs = liste.size();
        }
        int maxPourLaGrille = Math.max(ConfigurationJeu.JOUEURS_MIN, largeur * hauteur / 2);
        if (joueurs > maxPourLaGrille) {
            System.err.println("[AVERTISSEMENT] Configuration : une grille " + largeur + " x " + hauteur
                    + " accueille au plus " + maxPourLaGrille + " joueurs ('joueurs.nombre' = " + joueurs
                    + "). Utilisation de " + maxPourLaGrille + " joueurs.");
            joueurs = maxPourLaGrille;
        }

        ConfigurationJeu config = new ConfigurationJeu(largeur, hauteur, toursMax, coutDepl, coutBouclier,
                                    degatsTir, porteeTir, degatsBombe, delaiBombe,
                                    degatsMine, energie, mines, bombes, tirs)
                .avecOrdreAleatoire(lireOrdreAleatoire(props))
                .avecCoutsArmes(lireEntier(props, "cout.tir", ConfigurationJeu.COUT_TIR_DEFAUT, 0),
                        lireEntier(props, "cout.pose", ConfigurationJeu.COUT_POSE_DEFAUT, 0))
                .avecArene(lireGenerateur(props),
                        lireDecimal(props, "arene.densite_murs", ConfigurationJeu.DENSITE_MURS_DEFAUT),
                        lireEntier(props, "pastilles.nombre", ConfigurationJeu.NOMBRE_PASTILLES_DEFAUT, 0),
                        lireEntier(props, "pastille.energie", ConfigurationJeu.ENERGIE_PASTILLE_DEFAUT, 1))
                .avecExplosions(lireBooleen(props, "explosion.chaine", true),
                        lireBooleen(props, "bouclier.contre_mines", false))
                .avecGraine(lireGraine(props));
        for (String type : TYPES) {
            config = config.avecType(type, lireType(props, type, config.caracteristiques(type)));
        }
        if (liste.size() > joueurs) {
            liste = liste.subList(0, joueurs);           // la grille est trop petite pour tous
        }
        return liste.size() >= ConfigurationJeu.JOUEURS_MIN ? config.avecJoueurs(liste)
                : config.avecNombreJoueurs(joueurs);
    }

    /** Les types de combattants réglables dans le fichier ({@code type.<id>.energie}, etc.). */
    private static final List<String> TYPES = List.of(ConfigurationJeu.COLOSSE, ConfigurationJeu.SOLDAT,
            ConfigurationJeu.TIREUR, ConfigurationJeu.SAPEUR);
    /** Les pilotes possibles d'un joueur. */
    private static final List<String> PILOTES = List.of(JoueurConfigure.HUMAIN, "aleatoire", "chasseur",
            "tactique", "tacticien");

    /**
     * « joueurs » : une liste {@code nom:type:pilote} séparée par des virgules. Une entrée mal écrite
     * est ignorée avec un avertissement.
     */
    private static List<JoueurConfigure> lireJoueurs(Properties props) {
        String texte = props.getProperty("joueurs");
        List<JoueurConfigure> liste = new ArrayList<>();
        if (texte == null || texte.isBlank()) {
            return liste;
        }
        for (String entree : texte.split(",")) {
            String[] morceaux = entree.split(":");
            String type = morceaux.length > 1 ? sansAccents(morceaux[1]) : "";
            String pilote = morceaux.length > 2 ? sansAccents(morceaux[2]) : "";
            if (morceaux.length != 3 || morceaux[0].isBlank() || !TYPES.contains(type) || !PILOTES.contains(pilote)) {
                System.err.println("[AVERTISSEMENT] Configuration : joueur ignoré ('" + entree.trim()
                        + "'). Format attendu nom:type:pilote, types " + TYPES + ", pilotes " + PILOTES + ".");
            } else {
                liste.add(new JoueurConfigure(morceaux[0], type, pilote));
            }
        }
        if (liste.size() == 1) {
            System.err.println("[AVERTISSEMENT] Configuration : 'joueurs' doit décrire au moins "
                    + ConfigurationJeu.JOUEURS_MIN + " joueurs. La liste est ignorée.");
        }
        return liste;
    }

    private static String lireGenerateur(Properties props) {
        String texte = props.getProperty("arene.generateur");
        if (texte == null) {
            return ConfigurationJeu.GENERATEUR_SYMETRIQUE;
        }
        String valeur = sansAccents(texte);
        if (!ConfigurationJeu.GENERATEURS.contains(valeur)) {
            System.err.println("[AVERTISSEMENT] Configuration : 'arene.generateur' vaut "
                    + ConfigurationJeu.GENERATEURS + " ('" + texte + "'). Utilisation de l'arène symétrique.");
            return ConfigurationJeu.GENERATEUR_SYMETRIQUE;
        }
        return valeur;
    }

    private static CaracteristiquesType lireType(Properties props, String type, CaracteristiquesType defaut) {
        String prefixe = "type." + type + ".";
        try {
            return new CaracteristiquesType(
                    lireEntier(props, prefixe + "energie", defaut.energie(), 1),
                    lireEntier(props, prefixe + "mines", defaut.mines(), 0),
                    lireEntier(props, prefixe + "bombes", defaut.bombes(), 0),
                    lireEntier(props, prefixe + "tirs", defaut.tirs(), 0),
                    lireEntier(props, prefixe + "portee", defaut.portee(), CaracteristiquesType.PORTEE_MIN),
                    lireEntier(props, prefixe + "armure", defaut.armure(), 0));
        } catch (IllegalArgumentException horsLimites) {
            System.err.println("[AVERTISSEMENT] Configuration : type '" + type + "' : " + horsLimites.getMessage()
                    + ". Utilisation des valeurs par défaut.");
            return defaut;
        }
    }

    private static Long lireGraine(Properties props) {
        String texte = props.getProperty("partie.graine");
        if (texte == null || texte.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(texte.trim());
        } catch (NumberFormatException e) {
            System.err.println("[AVERTISSEMENT] Configuration : graine invalide ('" + texte
                    + "'). Une nouvelle partie sera tirée au hasard.");
            return null;
        }
    }

    private static boolean lireBooleen(Properties props, String cle, boolean valeurSecours) {
        String texte = props.getProperty(cle);
        if (texte == null) {
            return valeurSecours;
        }
        String valeur = sansAccents(texte);
        if (List.of("true", "vrai", "oui").contains(valeur)) {
            return true;
        }
        if (List.of("false", "faux", "non").contains(valeur)) {
            return false;
        }
        System.err.println("[AVERTISSEMENT] Configuration : '" + cle + "' vaut oui ou non ('" + texte
                + "'). Utilisation de la valeur par défaut (" + (valeurSecours ? "oui" : "non") + ").");
        return valeurSecours;
    }

    private static double lireDecimal(Properties props, String cle, double valeurSecours) {
        String texte = props.getProperty(cle);
        if (texte == null) {
            return valeurSecours;
        }
        try {
            double valeur = Double.parseDouble(texte.trim().replace(',', '.'));
            if (valeur < 0 || valeur > ConfigurationJeu.DENSITE_MURS_MAX) {
                System.err.println("[AVERTISSEMENT] Configuration : '" + cle + "' doit être entre 0 et "
                        + ConfigurationJeu.DENSITE_MURS_MAX + " (" + valeur + "). Valeur ramenée dans ces limites.");
            }
            return Math.clamp(valeur, 0, ConfigurationJeu.DENSITE_MURS_MAX);
        } catch (NumberFormatException e) {
            System.err.println("[AVERTISSEMENT] Configuration : valeur invalide pour '" + cle
                    + "' ('" + texte + "'). Utilisation de la valeur par défaut (" + valeurSecours + ").");
            return valeurSecours;
        }
    }

    private static String sansAccents(String texte) {
        return Normalizer.normalize(texte.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    /** « partie.ordre » vaut « fixe » (par défaut) ou « aleatoire ». */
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
