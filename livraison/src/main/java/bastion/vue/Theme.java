package bastion.vue;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.UIManager;

/**
 * Charte graphique de l'application : palette, polices et réglages du look and feel.
 *
 * <p>Toutes les couleurs de l'interface sont définies ici : on change l'apparence du jeu sans
 * toucher au code des vues. Les polices Inter et Orbitron sont embarquées dans le jar (licence
 * SIL Open Font License, dans le même dossier) pour que le jeu ait le même aspect partout.
 */
public final class Theme {

    // ------------------------------------------------------------------ fonds et textes
    /** Fond le plus sombre (derrière le plateau). */
    public static final Color FOND_PROFOND = new Color(0x0A0D16);
    /** Fond des fenêtres. */
    public static final Color FOND = new Color(0x0F131D);
    /** Fond des cartes et des panneaux. */
    public static final Color PANNEAU = new Color(0x151A26);
    /** Fond secondaire (survol, puces). */
    public static final Color PANNEAU_ALT = new Color(0x1B2130);
    /** Bordures discrètes. */
    public static final Color BORDURE = new Color(0x262E42);
    /** Texte principal. */
    public static final Color TEXTE = new Color(0xE7EAF3);
    /** Texte secondaire. */
    public static final Color TEXTE_DISCRET = new Color(0x8790A6);
    /** Texte très discret. */
    public static final Color TEXTE_PALE = new Color(0x566078);

    // ------------------------------------------------------------------ accents
    /** Accent principal (boutons, sélection). */
    public static final Color ACCENT = new Color(0x5B8CFF);
    /** Bouclier. */
    public static final Color CYAN = new Color(0x2FD8F0);
    /** Danger, dégâts. */
    public static final Color DANGER = new Color(0xFF4D6A);
    /** Avertissement, explosions. */
    public static final Color ALERTE = new Color(0xFFB13B);
    /** Succès, énergie regagnée. */
    public static final Color SUCCES = new Color(0x3DDC97);

    // ------------------------------------------------------------------ plateau
    /** Sol, case claire du damier. */
    public static final Color SOL_A = new Color(0x1A2132);
    /** Sol, case sombre du damier. */
    public static final Color SOL_B = new Color(0x171D2C);
    /** Joints entre les cases. */
    public static final Color JOINT = new Color(0x0C1019);
    /** Face supérieure des murs. */
    public static final Color MUR_DESSUS = new Color(0x3C4766);
    /** Arête éclairée des murs. */
    public static final Color MUR_CLAIR = new Color(0x56638A);
    /** Flanc des murs. */
    public static final Color MUR_FLANC = new Color(0x232A3E);

    /** Couleurs des joueurs, une par joueur dans l'ordre des identifiants. */
    private static final Color[] JOUEURS = {
        new Color(0xFF6B6B), new Color(0x4DABF7), new Color(0xFFD43B), new Color(0x69DB7C),
        new Color(0xDA77F2), new Color(0xFF922B), new Color(0x3BC9DB), new Color(0xF783AC)
    };

    // ------------------------------------------------------------------ polices
    private static final Map<String, Font> POLICES = new HashMap<>();
    private static final String DOSSIER_POLICES = "/bastion/polices/";
    private static final String NORMALE = "Inter-Regular.ttf";
    private static final String DEMI_GRASSE = "Inter-SemiBold.ttf";
    private static final String GRASSE = "Inter-Bold.ttf";
    private static final String TITRES = "Orbitron.ttf";

    static {
        for (String fichier : new String[] {NORMALE, DEMI_GRASSE, GRASSE, TITRES}) {
            chargerPolice(fichier);
        }
    }

    private Theme() {
    }

    /**
     * La couleur d'un joueur.
     *
     * @param identifiant identifiant du combattant (à partir de 1)
     * @return sa couleur
     */
    public static Color couleurJoueur(int identifiant) {
        return JOUEURS[Math.floorMod(identifiant - 1, JOUEURS.length)];
    }

    /**
     * Installe le look and feel sombre et les polices. À appeler une fois, avant de créer la
     * moindre fenêtre.
     */
    public static void installer() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", hexa(ACCENT), "@background", hexa(FOND),
                "@foreground", hexa(TEXTE)));
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", ui(13f));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.track", PANNEAU);
        UIManager.put("ScrollPane.background", PANNEAU);
        UIManager.put("Panel.background", FOND);
        UIManager.put("Table.background", PANNEAU);
        UIManager.put("Table.selectionBackground", new Color(0x24304D));
        UIManager.put("Table.selectionForeground", TEXTE);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("TableHeader.background", PANNEAU);
        UIManager.put("TableHeader.foreground", TEXTE_DISCRET);
        UIManager.put("TableHeader.separatorColor", PANNEAU);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDURE);
        UIManager.put("TableHeader.font", ui(Font.BOLD, 11f));
        UIManager.put("List.background", PANNEAU);
        UIManager.put("ToolTip.background", PANNEAU_ALT);
        UIManager.put("ToolTip.foreground", TEXTE);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("Slider.thumbColor", ACCENT);
        UIManager.put("Slider.trackValueColor", ACCENT);
        UIManager.put("Slider.trackColor", BORDURE);
        UIManager.put("OptionPane.background", FOND);
    }

    private static void chargerPolice(String fichier) {
        try (InputStream flux = Theme.class.getResourceAsStream(DOSSIER_POLICES + fichier)) {
            if (flux != null) {
                Font police = Font.createFont(Font.TRUETYPE_FONT, flux);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(police);
                POLICES.put(fichier, police);
            }
        } catch (IOException | FontFormatException e) {
            // police absente ou illisible : on se rabat sur les polices du système
        }
    }

    private static Font police(String fichier, int styleSecours, float taille) {
        Font base = POLICES.get(fichier);
        return base != null ? base.deriveFont(Font.PLAIN, taille)
                : new Font(Font.SANS_SERIF, styleSecours, Math.round(taille));
    }

    /**
     * La police d'interface, graisse normale.
     *
     * @param taille taille en points
     * @return la police
     */
    public static Font ui(float taille) {
        return ui(Font.PLAIN, taille);
    }

    /**
     * La police d'interface.
     *
     * @param style  {@link Font#PLAIN} ou {@link Font#BOLD} (graisse demi-grasse)
     * @param taille taille en points
     * @return la police
     */
    public static Font ui(int style, float taille) {
        return police(style == Font.BOLD ? DEMI_GRASSE : NORMALE, style, taille);
    }

    /**
     * La police d'interface en gras.
     *
     * @param taille taille en points
     * @return la police
     */
    public static Font uiGras(float taille) {
        return police(GRASSE, Font.BOLD, taille);
    }

    /**
     * La police des titres et des chiffres (style futuriste).
     *
     * @param taille taille en points
     * @return la police
     */
    public static Font titre(float taille) {
        return police(TITRES, Font.BOLD, taille);
    }

    /**
     * Règle un contexte graphique pour un rendu lissé de qualité.
     *
     * @param g le contexte
     */
    public static void lisser(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /**
     * Une couleur avec une autre opacité.
     *
     * @param couleur la couleur
     * @param alpha   opacité entre 0 et 1
     * @return la couleur avec cette opacité
     */
    public static Color alpha(Color couleur, double alpha) {
        return new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(),
                (int) Math.round(Math.clamp(alpha, 0, 1) * 255));
    }

    /**
     * Le mélange de deux couleurs.
     *
     * @param a première couleur
     * @param b seconde couleur
     * @param t part de {@code b}, de 0 à 1
     * @return le mélange
     */
    public static Color melange(Color a, Color b, double t) {
        double u = Math.clamp(t, 0, 1);
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * u),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * u),
                (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * u));
    }

    /**
     * La couleur d'une jauge d'énergie : verte, orange puis rouge.
     *
     * @param ratio énergie / énergie initiale
     * @return la couleur
     */
    public static Color couleurEnergie(double ratio) {
        if (ratio > 0.6) {
            return SUCCES;
        }
        return ratio > 0.3 ? ALERTE : DANGER;
    }

    /**
     * Une couleur au format « #RRGGBB » (styles FlatLaf, infobulles HTML).
     *
     * @param c la couleur
     * @return son code hexadécimal
     */
    public static String hexa(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }
}
