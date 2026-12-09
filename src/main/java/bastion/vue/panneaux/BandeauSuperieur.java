package bastion.vue.panneaux;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import bastion.vue.IconeApplication;
import bastion.vue.Theme;
import bastion.vue.plateau.Dessins;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bandeau supérieur de la fenêtre principale : logo, numéro du tour, ordre de passage (le combattant
 * qui joue est mis en avant) et choix du point de vue.
 */
public final class BandeauSuperieur extends JPanel implements EcouteurPartie {

    private final JComboBox<String> pointDeVue = new JComboBox<>();
    private Plateau plateau;

    /** Crée le bandeau. */
    public BandeauSuperieur() {
        super(new BorderLayout());
        setPreferredSize(new Dimension(100, 68));
        setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 16));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 18));
        droite.setOpaque(false);
        JLabel etiquette = new JLabel("Point de vue");
        etiquette.setForeground(Theme.TEXTE_DISCRET);
        etiquette.setFont(Theme.ui(12f));
        pointDeVue.setPreferredSize(new Dimension(220, 32));
        pointDeVue.setFocusable(false);
        droite.add(etiquette);
        droite.add(pointDeVue);
        add(droite, BorderLayout.EAST);
    }

    /**
     * La liste du choix du point de vue (le contrôleur la remplit et l'écoute).
     *
     * @return la liste déroulante
     */
    public JComboBox<String> pointDeVue() {
        return pointDeVue;
    }

    /**
     * Observe une nouvelle partie.
     *
     * @param nouveau la partie, en vue complète
     */
    public void observer(Plateau nouveau) {
        if (plateau != null) {
            plateau.retirerEcouteur(this);
        }
        plateau = nouveau;
        plateau.ajouterEcouteur(this);
        repaint();
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.lisser(g);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(0x121726), 0, h, Theme.FOND));
        g.fillRect(0, 0, w, h);
        g.setColor(Theme.BORDURE);
        g.drawLine(0, h - 1, w, h - 1);
        dessinerLogo(g, 20, h / 2.0);
        if (plateau != null) {
            dessinerTour(g, 250, h / 2.0);
            dessinerOrdre(g, 380, h / 2.0);
        }
        g.dispose();
    }

    private static void dessinerLogo(Graphics2D g, double x, double cy) {
        double r = 17;
        IconeApplication.logo(g, x, cy, r);
        g.setFont(Theme.titre(21f));
        g.setColor(Theme.TEXTE);
        g.drawString("BASTION", (float) (x + 2 * r + 12), (float) cy + 3);
        g.setFont(Theme.ui(Font.BOLD, 9.5f));
        g.setColor(Theme.TEXTE_DISCRET);
        g.drawString("ARÈNE TACTIQUE AU TOUR PAR TOUR", (float) (x + 2 * r + 13), (float) cy + 18);
    }

    private void dessinerTour(Graphics2D g, double x, double cy) {
        RoundRectangle2D puce = new RoundRectangle2D.Double(x, cy - 17, 110, 34, 34, 34);
        g.setColor(Theme.PANNEAU_ALT);
        g.fill(puce);
        g.setColor(Theme.BORDURE);
        g.draw(puce);
        g.setFont(Theme.ui(Font.BOLD, 10f));
        g.setColor(Theme.TEXTE_DISCRET);
        g.drawString("TOUR", (float) x + 16, (float) cy + 4);
        g.setFont(Theme.titre(17f));
        g.setColor(Theme.TEXTE);
        g.drawString(String.valueOf(plateau.numeroTour()), (float) x + 54, (float) cy + 7);
    }

    /** La frise de l'ordre de passage : petits jetons, le combattant qui joue agrandi avec son nom. */
    private void dessinerOrdre(Graphics2D g, double x, double cy) {
        Optional<EtatCombattant> courant = plateau.combattantCourant();
        double px = x;
        g.setFont(Theme.ui(Font.BOLD, 10f));
        g.setColor(Theme.TEXTE_DISCRET);
        g.drawString("ORDRE", (float) px, (float) cy + 4);
        px += 52;
        for (EtatCombattant c : plateau.ordreDuTour()) {
            Color couleur = Theme.couleurJoueur(c.identifiant());
            boolean actif = courant.map(a -> a.identifiant() == c.identifiant()).orElse(false);
            if (!c.estVivant() || c.energie() <= 0) {
                g.setColor(Theme.alpha(couleur, 0.25));
                g.fill(new Ellipse2D.Double(px, cy - 6, 12, 12));
                px += 22;
            } else if (actif) {
                g.setFont(Theme.ui(Font.BOLD, 13f));
                double tw = g.getFontMetrics().stringWidth(c.nom());
                RoundRectangle2D puce = new RoundRectangle2D.Double(px, cy - 17, tw + 52, 34, 34, 34);
                g.setColor(Theme.alpha(couleur, 0.18));
                g.fill(puce);
                g.setColor(Theme.alpha(couleur, 0.9));
                g.draw(puce);
                Dessins.jeton(g, px + 17, cy, 12, couleur, c.type());
                g.setColor(Theme.TEXTE);
                g.drawString(c.nom(), (float) (px + 36), (float) cy + 5);
                px += tw + 62;
            } else {
                Dessins.jeton(g, px + 10, cy, 9, couleur, c.type());
                px += 26;
            }
        }
        if (plateau.estTerminee()) {
            g.setFont(Theme.ui(Font.BOLD, 12f));
            g.setColor(Theme.ALERTE);
            g.drawString(plateau.vainqueur().map(v -> "Vainqueur : " + v.nom()).orElse("Match nul"),
                    (float) px + 8, (float) cy + 4);
        }
    }
}
