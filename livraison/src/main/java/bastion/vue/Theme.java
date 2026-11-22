package bastion.vue;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import javax.swing.UIManager;

/**
 * Thème graphique unique de l'application : toutes les couleurs et polices sont ici, pour que
 * toutes les fenêtres aient le même style (US27).
 */
public final class Theme {

    /** La police de toute l'interface (une seule famille, en normal et en gras). */
    private static final Font POLICE = chargerPolice();
    /** La version grasse, dans son propre fichier : Java ne sait pas lire la graisse d'une police variable. */
    private static final Font POLICE_GRASSE = chargerPolice("/bastion/polices/Ubuntu-Bold.ttf");

    /** Fond des fenêtres. */
    public static final Color FOND = new Color(0x0E1320);
    /** Fond de la zone de jeu. */
    public static final Color FOND_PLATEAU = new Color(0x121A2B);
    /** Fond des cartes et panneaux. */
    public static final Color CARTE = new Color(0x1A2338);
    /** Bordure discrète. */
    public static final Color BORDURE = new Color(0x2A3550);
    /** Case de la grille, teinte claire. */
    public static final Color CASE_A = new Color(0x1A2338);
    /** Case de la grille, teinte sombre. */
    public static final Color CASE_B = new Color(0x1D273F);
    /** Mur. */
    public static final Color MUR = new Color(0x3B4668);
    /** Reflet du dessus d'un mur. */
    public static final Color MUR_CLAIR = new Color(0x56628C);
    /** Pastille d'énergie. */
    public static final Color PASTILLE = new Color(0xFFC857);
    /** Texte principal. */
    public static final Color TEXTE = new Color(0xE8ECF5);
    /** Texte secondaire. */
    public static final Color TEXTE_DISCRET = new Color(0x8B95AD);
    /** Couleur d'accent (tirs, boutons). */
    public static final Color ACCENT = new Color(0x4CC9F0);
    /** Danger : dégâts, élimination. */
    public static final Color DANGER = new Color(0xFF4D6D);
    /** Succès : gain d'énergie. */
    public static final Color VERT = new Color(0x80ED99);
    /** Mine. */
    public static final Color MINE = new Color(0xB388FF);
    /** Bombe. */
    public static final Color BOMBE = new Color(0xFF8A3D);
    /** Bouclier. */
    public static final Color BOUCLIER = new Color(0x4CC9F0);
    /** Fond du bouton principal (« Suivant »). */
    public static final Color PRINCIPAL = new Color(0x5B8CFF);
    /** Fond des autres boutons. */
    public static final Color BOUTON = new Color(0x1B2130);
    /** Fond d'un bouton survolé. */
    public static final Color BOUTON_SURVOL = new Color(0x232A3D);
    /** Bordure des boutons. */
    public static final Color BOUTON_BORDURE = new Color(0x2A3248);

    private static final Color[] JOUEURS = {
        new Color(0x4CC9F0), new Color(0x80ED99), new Color(0xFFB703),
        new Color(0xFF5D8F), new Color(0xB388FF), new Color(0x2EC4B6),
        // joueurs 6 à 12 : teintes choisies pour rester distinctes des premières sur le fond sombre
        new Color(0xF8F9FA), new Color(0x3A6FF7), new Color(0xD9ED4C), new Color(0xC1121F),
        new Color(0xA47148), new Color(0x9D4EDD), new Color(0x00B4D8),
    };

    private Theme() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * Couleur d'un combattant, toujours la même pour un identifiant donné.
     *
     * @param identifiant identifiant du combattant
     * @return sa couleur
     */
    public static Color couleurJoueur(int identifiant) {
        if (identifiant >= 0 && identifiant < JOUEURS.length) {
            return JOUEURS[identifiant];
        }
        // au-delà de la palette : une teinte nouvelle par joueur ; on avance sur le cercle des couleurs d'un
        // pas égal au nombre d'or, ce qui écarte au mieux les teintes successives
        float teinte = (float) ((identifiant * 0.618_033_988_75) % 1.0);
        return Color.getHSBColor(teinte, 0.55f, 0.95f);
    }

    /**
     * Même couleur avec une transparence.
     *
     * @param couleur la couleur de base
     * @param alpha   opacité de 0 (invisible) à 1 (opaque)
     * @return la couleur transparente
     */
    public static Color avecAlpha(Color couleur, double alpha) {
        int a = (int) Math.round(255 * Math.max(0, Math.min(1, alpha)));
        return new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), a);
    }

    /**
     * Police du thème.
     *
     * @param style style AWT ({@link Font#BOLD}...)
     * @param taille taille en points
     * @return la police
     */
    public static Font police(int style, float taille) {
        // le gras vient d'un vrai fichier de police grasse : un gras simulé par Java est flou aux petites tailles
        Font base = (style & Font.BOLD) != 0 ? POLICE_GRASSE : POLICE;
        return base.deriveFont(style, taille);
    }

    /**
     * Charge la police Ubuntu embarquée dans le .jar (licence dans le même dossier), pour qu'elle
     * soit la même sur toutes les machines ; sans elle, on retombe sur la police système.
     */
    private static Font chargerPolice() {
        return chargerPolice("/bastion/polices/Ubuntu.ttf");
    }

    private static Font chargerPolice(String chemin) {
        try (InputStream flux = Theme.class.getResourceAsStream(chemin)) {
            if (flux != null) {
                return Font.createFont(Font.TRUETYPE_FONT, flux);
            }
        } catch (IOException | FontFormatException e) {
            // police illisible : on garde la police système
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    }

    /** Applique les couleurs du thème aux composants Swing standards (à appeler au lancement). */
    public static void installer() {
        // FlatLaf (thème sombre moderne) avec nos couleurs : fond, texte et couleur d'accent
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@background", hexa(FOND), "@foreground", hexa(TEXTE), "@accentColor", hexa(PRINCIPAL)));
        FlatDarkLaf.setup();
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Button.background", BOUTON);
        UIManager.put("Button.borderColor", BOUTON_BORDURE);
        UIManager.put("Button.hoverBackground", BOUTON_SURVOL);
        UIManager.put("Button.default.background", PRINCIPAL);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("TextField.background", BOUTON);
        UIManager.put("Table.background", CARTE);
        UIManager.put("TableHeader.background", FOND_PLATEAU);
        for (String cle : new String[] {"Label.font", "Button.font", "ToggleButton.font", "List.font",
            "Table.font", "TableHeader.font", "TextArea.font", "TextField.font", "ComboBox.font", "ToolTip.font"}) {
            UIManager.put(cle, police(Font.PLAIN, 13f));
        }
        UIManager.put("Panel.background", FOND);
        UIManager.put("Label.foreground", TEXTE);
        UIManager.put("OptionPane.background", FOND);
        UIManager.put("OptionPane.messageForeground", TEXTE);
        UIManager.put("ToolTip.background", CARTE);
        UIManager.put("ToolTip.foreground", TEXTE);
    }

    /**
     * Dessine une jauge d'énergie en forme de pilule (bouts arrondis), verte, orange puis rouge.
     *
     * @param g2      où dessiner
     * @param x       bord gauche
     * @param y       bord haut
     * @param largeur largeur totale
     * @param hauteur épaisseur
     * @param ratio   part remplie, de 0 à 1
     */
    public static void dessinerJauge(java.awt.Graphics2D g2, double x, double y, double largeur, double hauteur,
                                     double ratio) {
        double r = Math.max(0, Math.min(1, ratio));
        g2.setColor(avecAlpha(Color.BLACK, 0.5));
        g2.fill(new java.awt.geom.RoundRectangle2D.Double(x, y, largeur, hauteur, hauteur, hauteur));
        if (r > 0) {
            g2.setColor(r > 0.5 ? VERT : r > 0.25 ? PASTILLE : DANGER);
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(x, y, Math.max(hauteur, largeur * r), hauteur,
                    hauteur, hauteur));
        }
    }

    /** Une couleur au format « #RRGGBB » attendu par FlatLaf. */
    private static String hexa(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }
}
