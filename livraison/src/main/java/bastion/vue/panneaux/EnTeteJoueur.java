package bastion.vue.panneaux;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import bastion.vue.Icone;
import bastion.vue.Theme;
import bastion.vue.plateau.Dessins;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** En-tête d'une fenêtre de joueur : identité, énergie, munitions et statut de son combattant. */
public final class EnTeteJoueur extends JComponent implements EcouteurPartie {

    private final transient Plateau vue;
    private final int identifiant;
    private final String pilote;

    /**
     * Crée l'en-tête.
     *
     * @param vue         le plateau vu par le joueur
     * @param identifiant l'identifiant de son combattant
     * @param pilote      le libellé de son pilote
     */
    public EnTeteJoueur(Plateau vue, int identifiant, String pilote) {
        this.vue = vue;
        this.identifiant = identifiant;
        this.pilote = pilote;
        setPreferredSize(new Dimension(360, 96));
        vue.ajouterEcouteur(this);
    }

    /** Cesse d'observer la partie. */
    public void detacher() {
        vue.retirerEcouteur(this);
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        repaint();
    }

    private EtatCombattant combattant() {
        return vue.combattants().stream().filter(c -> c.identifiant() == identifiant).findFirst().orElseThrow();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.lisser(g);
        int w = getWidth();
        int h = getHeight();
        EtatCombattant c = combattant();
        Color couleur = Theme.couleurJoueur(identifiant);
        boolean aMoi = vue.combattantCourant().map(a -> a.identifiant() == identifiant).orElse(false);
        boolean enJeu = c.estVivant() && c.energie() > 0;

        g.setPaint(new GradientPaint(0, 0, Theme.melange(Theme.FOND, couleur, aMoi ? 0.22 : 0.1), w, 0, Theme.FOND));
        g.fillRect(0, 0, w, h);
        g.setColor(couleur);
        g.fillRect(0, 0, w, 3);
        g.setColor(Theme.BORDURE);
        g.drawLine(0, h - 1, w, h - 1);

        Dessins.jeton(g, 34, 34, 18, couleur, c.type());
        g.setFont(Theme.uiGras(16f));
        g.setColor(Theme.TEXTE);
        g.drawString(c.nom(), 62, 32);
        int largeurNom = g.getFontMetrics().stringWidth(c.nom());
        g.setFont(Theme.ui(11.5f));
        g.setColor(Theme.TEXTE_DISCRET);
        g.drawString(c.type() + " · " + pilote, 62, 48);

        String badge = !enJeu ? "ÉLIMINÉ" : aMoi ? "À TOI DE JOUER" : c.aBouclier() ? "BOUCLIER" : null;
        if (badge != null) {
            Color cb = !enJeu ? Theme.DANGER : aMoi ? couleur : Theme.CYAN;
            g.setFont(Theme.ui(Font.BOLD, 10f));
            int tw = g.getFontMetrics().stringWidth(badge) + 16;
            RoundRectangle2D puce = new RoundRectangle2D.Double(Math.max(62 + largeurNom + 10, w - tw - 14), 18, tw,
                    18, 18, 18);
            g.setColor(Theme.alpha(cb, 0.2));
            g.fill(puce);
            g.setColor(cb);
            g.draw(puce);
            Dessins.texteCentre(g, badge, g.getFont(), puce.getCenterX(), puce.getCenterY(), cb);
        }

        int ligne = 76;
        g.setFont(Theme.titre(13f));
        g.setColor(Theme.TEXTE);
        String energie = Math.max(0, c.energie()) + " PE";
        g.drawString(energie, 16, ligne + 5);
        int xJauge = 16 + g.getFontMetrics().stringWidth(energie) + 10;
        int largeurMunitions = 3 * 44;
        JaugeEnergie.dessiner(g, xJauge, ligne - 3, Math.max(40, w - xJauge - largeurMunitions - 24), 7,
                c.energie(), c.energieInitiale());
        int[] nombres = {c.mines(), c.bombes(), c.tirs()};
        Icone.Dessin[] dessins = {Icone.Dessin.MINE, Icone.Dessin.BOMBE, Icone.Dessin.TIR_H};
        double x = w - largeurMunitions - 8;
        for (int i = 0; i < nombres.length; i++) {
            new Icone(dessins[i], 15, Theme.TEXTE_DISCRET).paintIcon(this, g, (int) x, ligne - 8);
            g.setFont(Theme.ui(Font.BOLD, 13f));
            g.setColor(Theme.TEXTE);
            g.drawString(String.valueOf(nombres[i]), (float) x + 19, ligne + 5);
            x += 44;
        }
        g.dispose();
    }
}
