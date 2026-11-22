package bastion.vue;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * Bouton arrondi aux couleurs du thème : plein quand il est actif, éteint quand il est désactivé.
 */
public final class BoutonBastion extends JButton {

    private static final long serialVersionUID = 1L;
    private static final int ARRONDI = 12;

    private final Color couleur;
    /** Vrai pour le bouton principal (fond bleu), faux pour les autres (fond sombre et pastille). */
    private final boolean principal;

    /**
     * Crée un bouton.
     *
     * @param texte   le libellé
     * @param couleur la couleur de fond quand il est actif
     */
    public BoutonBastion(String texte, Color couleur) {
        this(texte, couleur, false);
    }

    /**
     * Crée le bouton principal d'une fenêtre (« Suivant ») : fond bleu, texte blanc.
     *
     * @param texte le libellé
     * @return le bouton
     */
    public static BoutonBastion principal(String texte) {
        return new BoutonBastion(texte, Theme.PRINCIPAL, true);
    }

    private BoutonBastion(String texte, Color couleur, boolean principal) {
        super(texte);
        this.couleur = couleur;
        this.principal = principal;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setFont(Theme.police(java.awt.Font.BOLD, 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 28, Math.max(d.height + 10, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean survol = isEnabled() && getModel().isRollover();
            boolean appui = isEnabled() && getModel().isPressed();
            Color fond;
            if (principal) {
                fond = !isEnabled() ? Theme.BOUTON : appui ? couleur.darker() : survol ? couleur.brighter() : couleur;
            } else {
                fond = appui ? Theme.BOUTON_BORDURE : survol ? Theme.BOUTON_SURVOL : Theme.BOUTON;
            }
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARRONDI, ARRONDI);
            if (!principal || !isEnabled()) {
                g2.setColor(Theme.BOUTON_BORDURE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARRONDI, ARRONDI);
            }
            setForeground(!isEnabled() ? Theme.TEXTE_DISCRET : principal ? Color.WHITE : Theme.TEXTE);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
