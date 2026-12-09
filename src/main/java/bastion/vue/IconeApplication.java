package bastion.vue;

import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/** Icône de l'application (hexagone dégradé marqué d'une croix), dessinée à plusieurs tailles. */
public final class IconeApplication {

    private IconeApplication() {
    }

    /**
     * L'icône aux tailles usuelles des barres de titre et des barres des tâches.
     *
     * @return l'icône en 16, 32, 64 et 128 pixels
     */
    public static List<Image> images() {
        return List.of(dessiner(16), dessiner(32), dessiner(64), dessiner(128));
    }

    /**
     * Le logo hexagonal, pour l'en-tête des fenêtres.
     *
     * @param g     le contexte
     * @param x     bord gauche
     * @param cy    centre vertical
     * @param rayon rayon de l'hexagone
     */
    public static void logo(Graphics2D g, double x, double cy, double rayon) {
        double cx = x + rayon;
        Path2D hexagone = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i - Math.PI / 2;
            double px = cx + Math.cos(a) * rayon;
            double py = cy + Math.sin(a) * rayon;
            if (i == 0) {
                hexagone.moveTo(px, py);
            } else {
                hexagone.lineTo(px, py);
            }
        }
        hexagone.closePath();
        g.setPaint(new GradientPaint((float) x, (float) (cy - rayon), Theme.CYAN,
                (float) (x + 2 * rayon), (float) (cy + rayon), Theme.ACCENT));
        g.fill(hexagone);
        g.setColor(Theme.FOND_PROFOND);
        double u = rayon / 16;
        g.fill(new RoundRectangle2D.Double(cx - 3 * u, cy - 9 * u, 6 * u, 18 * u, 2 * u, 2 * u));
        g.fill(new RoundRectangle2D.Double(cx - 9 * u, cy - 3 * u, 18 * u, 6 * u, 2 * u, 2 * u));
    }

    private static Image dessiner(int taille) {
        BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Theme.lisser(g);
        logo(g, 0.5, taille / 2.0, taille / 2.0 - 0.5);
        g.dispose();
        return image;
    }
}
