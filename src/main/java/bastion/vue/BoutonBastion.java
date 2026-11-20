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
    private static final int ARRONDI = 14;

    private final Color couleur;

    /**
     * Crée un bouton.
     *
     * @param texte   le libellé
     * @param couleur la couleur de fond quand il est actif
     */
    public BoutonBastion(String texte, Color couleur) {
        super(texte);
        this.couleur = couleur;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setForeground(Theme.FOND);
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
            Color fond = couleur;
            if (!isEnabled()) {
                fond = Theme.avecAlpha(Theme.TEXTE_DISCRET, 0.25);
            } else if (getModel().isPressed()) {
                fond = couleur.darker();
            } else if (getModel().isRollover()) {
                fond = couleur.brighter();
            }
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARRONDI, ARRONDI);
            setForeground(isEnabled() ? Theme.FOND : Theme.TEXTE_DISCRET);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
