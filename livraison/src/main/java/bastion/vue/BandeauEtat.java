package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import bastion.vue.animation.Effet;
import bastion.vue.animation.SuiviPartie;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.swing.JPanel;

/**
 * Bandeau du haut : titre du jeu, texte d'état (tour, joueur courant, résultat) et pastille de
 * la couleur du joueur qui a la main.
 */
public final class BandeauEtat extends JPanel implements SuiviPartie.Observateur {

    private static final long serialVersionUID = 1L;
    private static final int HAUTEUR = 58;

    private final transient Plateau plateau;
    private final String sousTitre;

    /**
     * Crée le bandeau.
     *
     * @param plateau   le plateau dont on affiche l'état
     * @param suivi     le suivi qui prévient des changements
     * @param sousTitre texte discret sous le titre (par exemple « Vue de Alpha »), peut être vide
     * @throws NullPointerException si un argument est nul
     */
    public BandeauEtat(Plateau plateau, SuiviPartie suivi, String sousTitre) {
        this.plateau = Objects.requireNonNull(plateau, "plateau");
        this.sousTitre = Objects.requireNonNull(sousTitre, "sousTitre");
        Objects.requireNonNull(suivi, "suivi").abonner(this);
        setPreferredSize(new Dimension(400, HAUTEUR));
        setOpaque(true);
    }

    @Override
    public void changement(Evenement evenement, List<Effet> effets) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x1B2740), getWidth(), 0, Theme.FOND));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.ACCENT);
            g2.fillRect(0, getHeight() - 3, getWidth(), 3);

            g2.setFont(Theme.police(Font.BOLD, 24f));
            g2.setColor(Theme.TEXTE);
            g2.drawString("BASTION", 18, 33);
            if (!sousTitre.isEmpty()) {
                g2.setFont(Theme.police(Font.PLAIN, 12f));
                g2.setColor(Theme.TEXTE_DISCRET);
                g2.drawString(sousTitre, 20, 49);
            }

            String etat = ResumePartie.decrire(plateau);
            g2.setFont(Theme.police(Font.BOLD, 14f));
            FontMetrics fm = g2.getFontMetrics();
            int x = getWidth() - 18 - fm.stringWidth(etat);
            g2.setColor(Theme.TEXTE);
            g2.drawString(etat, x, 34);
            Optional<EtatCombattant> courant = plateau.combattantCourant();
            if (courant.isPresent()) {
                g2.setColor(Theme.couleurJoueur(courant.get().identifiant()));
                g2.fill(new Ellipse2D.Double(x - 22, 22, 14, 14));
            }
        } finally {
            g2.dispose();
        }
    }
}
