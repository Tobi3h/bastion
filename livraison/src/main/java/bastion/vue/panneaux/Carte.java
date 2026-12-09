package bastion.vue.panneaux;

import bastion.vue.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Panneau aux coins arrondis, avec un titre : il regroupe les éléments de la barre latérale. */
public class Carte extends JPanel {

    /**
     * Crée la carte.
     *
     * @param titre   le titre, affiché en petites capitales
     * @param contenu le contenu
     */
    public Carte(String titre, JComponent contenu) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel etiquette = new JLabel(titre.toUpperCase(Locale.ROOT));
        etiquette.setFont(Theme.ui(Font.BOLD, 11f));
        etiquette.setForeground(Theme.TEXTE_DISCRET);
        add(etiquette, BorderLayout.NORTH);
        add(contenu, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.lisser(g);
        RoundRectangle2D fond = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16);
        g.setColor(Theme.PANNEAU);
        g.fill(fond);
        g.setColor(Theme.BORDURE);
        g.draw(fond);
        g.dispose();
    }
}
