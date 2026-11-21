package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.Evenement;
import bastion.vue.animation.Effet;
import bastion.vue.animation.SuiviPartie;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Une carte par combattant : nom, barre d'énergie, munitions, bouclier. Le combattant qui a la main
 * est entouré ; un combattant éliminé est grisé.
 */
public final class TableauCombattants extends JPanel implements SuiviPartie.Observateur {

    private static final long serialVersionUID = 1L;
    private static final int LARGEUR = 270;
    private static final int HAUTEUR_CARTE = 74;
    /** Nombre de cartes visibles sans faire défiler. */
    private static final int CARTES_VISIBLES = 6;
    private static final int ECART = 8;

    private final transient SuiviPartie suivi;

    /**
     * Crée le tableau.
     *
     * @param suivi le suivi de la partie
     * @throws NullPointerException si le suivi est nul
     */
    public TableauCombattants(SuiviPartie suivi) {
        this.suivi = Objects.requireNonNull(suivi, "suivi");
        suivi.abonner(this);
        setOpaque(false);
        int n = suivi.plateau().combattants().size();
        setPreferredSize(new Dimension(LARGEUR, n * (HAUTEUR_CARTE + ECART)));
    }

    /**
     * Les cartes dans une zone qui défile : au-delà de quelques joueurs, la fenêtre garde une
     * hauteur raisonnable.
     *
     * @param suivi le suivi de la partie
     * @return le composant à placer dans la fenêtre
     */
    public static JComponent defilant(SuiviPartie suivi) {
        TableauCombattants cartes = new TableauCombattants(suivi);
        JScrollPane defilement = new JScrollPane(cartes, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        defilement.getVerticalScrollBar().setUnitIncrement(HAUTEUR_CARTE / 3);
        int visibles = Math.min(CARTES_VISIBLES, suivi.plateau().combattants().size());
        defilement.setPreferredSize(new Dimension(LARGEUR + defilement.getVerticalScrollBar().getPreferredSize().width,
                visibles * (HAUTEUR_CARTE + ECART)));
        return defilement;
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
            int courant = suivi.plateau().combattantCourant().map(c -> c.identifiant()).orElse(Integer.MIN_VALUE);
            int y = 0;
            for (EtatCombattant c : suivi.plateau().combattants()) {
                dessinerCarte(g2, c, y, c.identifiant() == courant);
                y += HAUTEUR_CARTE + ECART;
            }
        } finally {
            g2.dispose();
        }
    }

    private void dessinerCarte(Graphics2D g2, EtatCombattant c, int y, boolean aLaMain) {
        int largeur = getWidth() - 2;
        Color couleur = c.estVivant() ? Theme.couleurJoueur(c.identifiant()) : Theme.TEXTE_DISCRET;
        g2.setColor(Theme.CARTE);
        g2.fillRoundRect(1, y, largeur, HAUTEUR_CARTE, 16, 16);
        g2.setColor(aLaMain ? couleur : Theme.BORDURE);
        g2.setStroke(new java.awt.BasicStroke(aLaMain ? 2.5f : 1f));
        g2.drawRoundRect(1, y, largeur, HAUTEUR_CARTE, 16, 16);
        g2.setColor(couleur);
        g2.fillRoundRect(10, y + 12, 6, HAUTEUR_CARTE - 24, 6, 6);

        g2.setFont(Theme.police(Font.BOLD, 15f));
        g2.setColor(c.estVivant() ? Theme.TEXTE : Theme.TEXTE_DISCRET);
        g2.drawString(c.nom(), 26, y + 24);
        g2.setFont(Theme.police(Font.PLAIN, 12f));
        g2.setColor(Theme.TEXTE_DISCRET);
        String droite = c.estVivant() ? c.energie() + " / " + suivi.energieMax() : "éliminé";
        g2.drawString(droite, largeur - 8 - g2.getFontMetrics().stringWidth(droite), y + 24);

        int xBarre = 26;
        int largeurBarre = largeur - xBarre - 14;
        double ratio = c.estVivant() ? Math.max(0, Math.min(1, (double) c.energie() / suivi.energieMax())) : 0;
        g2.setColor(Theme.avecAlpha(Color.BLACK, 0.45));
        g2.fillRoundRect(xBarre, y + 33, largeurBarre, 9, 9, 9);
        g2.setColor(ratio > 0.5 ? Theme.VERT : ratio > 0.25 ? Theme.PASTILLE : Theme.DANGER);
        g2.fillRoundRect(xBarre, y + 33, (int) (largeurBarre * ratio), 9, 9, 9);

        String munitions = "Mines " + c.mines() + "   Bombes " + c.bombes() + "   Tirs " + c.tirs();
        g2.setColor(Theme.TEXTE_DISCRET);
        g2.drawString(munitions, xBarre, y + 62);
        if (c.estVivant() && c.aBouclier()) {
            g2.setColor(Theme.BOUCLIER);
            g2.drawString("Bouclier", largeur - 8 - g2.getFontMetrics().stringWidth("Bouclier"), y + 62);
        }
    }
}
