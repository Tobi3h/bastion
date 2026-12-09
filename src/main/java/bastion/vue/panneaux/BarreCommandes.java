package bastion.vue.panneaux;

import bastion.vue.Icone;
import bastion.vue.Icone.Dessin;
import bastion.vue.Theme;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JToggleButton;

/**
 * La barre de commandes de la fenêtre principale. Elle ne contient aucune logique : le contrôleur
 * s'abonne à ses boutons.
 */
public final class BarreCommandes extends JPanel {

    /** Style FlatLaf du bouton principal (fond bleu). */
    public static final String STYLE_PRINCIPAL = "background: #5B8CFF; foreground: #FFFFFF; borderWidth: 0; "
            + "hoverBackground: #6F9BFF; pressedBackground: #4A78E6; arc: 12; font: +1";
    /** Style FlatLaf des boutons secondaires. */
    public static final String STYLE_SECONDAIRE = "arc: 12; background: #1B2130; borderColor: #2A3248; "
            + "hoverBackground: #232A3D; selectedBackground: #2C3A5E; selectedForeground: #FFFFFF";

    private final JButton suivant = bouton("Suivant", Dessin.SUIVANT, true);
    private final JButton tour = bouton("Tour", Dessin.TOUR, false);
    private final JToggleButton auto = new JToggleButton("Auto", new Icone(Dessin.LECTURE, 14));
    private final JSlider vitesse = new JSlider(0, 100, 55);
    private final JToggleButton vuesJoueurs = new JToggleButton("Vues joueurs", new Icone(Dessin.FENETRES, 15));
    private final JButton rejouer = bouton("Rejouer", Dessin.REJOUER, false);
    private final JButton parametres = bouton("Paramètres", Dessin.REGLAGES, false);

    /** Crée la barre. */
    public BarreCommandes() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        setBackground(Theme.FOND);
        styler(auto);
        styler(vuesJoueurs);
        auto.setSelectedIcon(new Icone(Dessin.PAUSE, 14));
        auto.setToolTipText("Enchaîner automatiquement les coups (Ctrl+Espace)");
        suivant.setToolTipText("Faire jouer le combattant suivant (Espace)");
        tour.setToolTipText("Terminer le tour de jeu en cours (Entrée)");
        vuesJoueurs.setToolTipText("Afficher une fenêtre par joueur, avec ce qu'il voit");
        rejouer.setToolTipText("Nouvelle partie avec les mêmes réglages");
        parametres.setToolTipText("Nouvelle partie : arène, règles et joueurs");
        vitesse.setMaximumSize(new Dimension(110, 30));
        vitesse.setPreferredSize(new Dimension(110, 30));
        vitesse.setOpaque(false);
        vitesse.setFocusable(false);
        vitesse.setToolTipText("Vitesse de la lecture automatique");
        add(suivant);
        add(Box.createHorizontalStrut(8));
        add(tour);
        add(Box.createHorizontalStrut(8));
        add(auto);
        add(Box.createHorizontalStrut(10));
        JLabel etiquette = new JLabel("Vitesse");
        etiquette.setForeground(Theme.TEXTE_DISCRET);
        etiquette.setFont(Theme.ui(12f));
        add(etiquette);
        add(Box.createHorizontalStrut(4));
        add(vitesse);
        add(Box.createHorizontalGlue());
        add(separateur());
        add(Box.createHorizontalStrut(14));
        add(vuesJoueurs);
        add(Box.createHorizontalStrut(8));
        add(rejouer);
        add(Box.createHorizontalStrut(8));
        add(parametres);
    }

    private static JButton bouton(String texte, Dessin dessin, boolean principal) {
        JButton b = new JButton(texte, new Icone(dessin, 15));
        if (principal) {
            b.putClientProperty("FlatLaf.style", STYLE_PRINCIPAL);
        }
        styler(b);
        return b;
    }

    private static void styler(AbstractButton b) {
        b.setFocusable(false);
        b.setIconTextGap(8);
        b.setMargin(new Insets(8, 14, 8, 16));
        if (b.getClientProperty("FlatLaf.style") == null) {
            b.putClientProperty("FlatLaf.style", STYLE_SECONDAIRE);
        }
    }

    private static JPanel separateur() {
        JPanel trait = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.BORDURE);
                g.fillRect(0, 4, 1, getHeight() - 8);
            }
        };
        trait.setOpaque(false);
        Dimension d = new Dimension(1, 30);
        trait.setPreferredSize(d);
        trait.setMaximumSize(d);
        return trait;
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.FOND);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.BORDURE);
        g.drawLine(0, 0, getWidth(), 0);
    }

    /**
     * Le bouton « coup suivant ».
     *
     * @return le bouton
     */
    public JButton suivant() {
        return suivant;
    }

    /**
     * Le bouton « tour complet ».
     *
     * @return le bouton
     */
    public JButton tour() {
        return tour;
    }

    /**
     * Le bouton de lecture automatique.
     *
     * @return le bouton bascule
     */
    public JToggleButton auto() {
        return auto;
    }

    /**
     * Le réglage de vitesse de la lecture automatique.
     *
     * @return le curseur, de 0 (lent) à 100 (rapide)
     */
    public JSlider vitesse() {
        return vitesse;
    }

    /**
     * Le bouton d'affichage des fenêtres des joueurs.
     *
     * @return le bouton bascule
     */
    public JToggleButton vuesJoueurs() {
        return vuesJoueurs;
    }

    /**
     * Le bouton « rejouer ».
     *
     * @return le bouton
     */
    public JButton rejouer() {
        return rejouer;
    }

    /**
     * Le bouton des paramètres.
     *
     * @return le bouton
     */
    public JButton parametres() {
        return parametres;
    }
}
