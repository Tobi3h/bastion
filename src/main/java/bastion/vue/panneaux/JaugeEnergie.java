package bastion.vue.panneaux;

import bastion.vue.Theme;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Dessin d'une jauge d'énergie horizontale, verte, orange puis rouge. */
public final class JaugeEnergie {

    private JaugeEnergie() {
    }

    /**
     * Dessine la jauge.
     *
     * @param g        le contexte
     * @param x        bord gauche
     * @param y        bord haut
     * @param largeur  largeur totale
     * @param hauteur  épaisseur
     * @param energie  énergie courante
     * @param initiale énergie de référence
     */
    public static void dessiner(Graphics2D g, double x, double y, double largeur, double hauteur, int energie,
                                int initiale) {
        double ratio = Math.clamp(energie / (double) Math.max(1, initiale), 0, 1);
        g.setColor(Theme.alpha(Color.BLACK, 0.45));
        g.fill(new RoundRectangle2D.Double(x, y, largeur, hauteur, hauteur, hauteur));
        if (ratio <= 0) {
            return;
        }
        Color c = Theme.couleurEnergie(ratio);
        g.setPaint(new GradientPaint((float) x, 0, Theme.melange(c, Color.WHITE, 0.15), (float) (x + largeur), 0, c));
        g.fill(new RoundRectangle2D.Double(x, y, Math.max(hauteur, largeur * ratio), hauteur, hauteur, hauteur));
    }
}
