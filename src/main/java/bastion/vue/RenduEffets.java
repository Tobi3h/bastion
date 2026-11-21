package bastion.vue;

import bastion.modele.grille.Position;
import bastion.vue.animation.Effet;
import bastion.vue.animation.MoteurAnimation.EnCours;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;

/**
 * Dessine les effets en cours (tirs, explosions, nombres flottants...). Uniquement du dessin :
 * aucune règle du jeu ici (US27).
 */
final class RenduEffets {

    private static final int ETINCELLES = 12;

    private RenduEffets() {
    }

    static void dessiner(Graphics2D g2, Repere repere, List<EnCours> effets) {
        for (EnCours e : effets) {
            double p = e.progression();
            switch (e.effet()) {
                case Effet.Explosion x -> explosion(g2, repere, x, p);
                case Effet.Tir t -> tir(g2, repere, t, p);
                case Effet.Variation v -> variation(g2, repere, v, p);
                case Effet.Pose x -> anneau(g2, repere, x.position(), x.bombe() ? Theme.BOMBE : Theme.MINE, 0.9,
                        1 - p);
                case Effet.Elimination x -> anneau(g2, repere, x.position(), Theme.DANGER, 1.6, p);
                case Effet.Ramassage x -> anneau(g2, repere, x.position(), Theme.PASTILLE, 0.9, p);
                case Effet.Deplacement x -> {
                    // Le déplacement est montré par le glissement du combattant lui-même.
                }
            }
        }
    }

    private static double douceur(double p) {
        double inverse = 1 - p;
        return 1 - inverse * inverse * inverse;
    }

    private static void anneau(Graphics2D g2, Repere r, Position pos, Color couleur, double rayonCases, double p) {
        double rayon = Math.max(2, r.cote() * rayonCases * 0.5 * douceur(p));
        float alpha = (float) Math.max(0, 1 - p);
        g2.setStroke(new BasicStroke(Math.max(2f, r.cote() * 0.06f)));
        g2.setColor(Theme.avecAlpha(couleur, alpha));
        g2.draw(new Ellipse2D.Double(r.centreX(pos) - rayon, r.centreY(pos) - rayon, 2 * rayon, 2 * rayon));
    }

    private static void explosion(Graphics2D g2, Repere r, Effet.Explosion x, double p) {
        double echelle = x.bombe() ? 1.7 : 0.95;
        double rayon = Math.max(2, r.cote() * echelle * douceur(p));
        double cx = r.centreX(x.position());
        double cy = r.centreY(x.position());
        float alpha = (float) Math.max(0, 1 - p);
        Color coeur = x.bombe() ? new Color(0xFFE29A) : new Color(0xE9D5FF);
        Color bord = x.bombe() ? Theme.BOMBE : Theme.MINE;
        if (x.bombe()) {
            int zone = 3 * r.cote();
            g2.setColor(Theme.avecAlpha(bord, 0.25 * alpha));
            g2.fillRect((int) (cx - zone / 2.0), (int) (cy - zone / 2.0), zone, zone);
        }
        g2.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) rayon, new float[] {0f, 0.45f, 1f},
                new Color[] {Theme.avecAlpha(coeur, alpha), Theme.avecAlpha(bord, 0.8 * alpha),
                    Theme.avecAlpha(bord, 0)}));
        g2.fill(new Ellipse2D.Double(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon));
        g2.setStroke(new BasicStroke(Math.max(2f, r.cote() * 0.07f * alpha)));
        g2.setColor(Theme.avecAlpha(coeur, alpha));
        double onde = rayon * 1.05;
        g2.draw(new Ellipse2D.Double(cx - onde, cy - onde, 2 * onde, 2 * onde));
        double graine = (x.position().ligne() * 31 + x.position().colonne() * 17) % 360;
        double taille = r.cote() * 0.09 * (1 - p);
        for (int i = 0; i < ETINCELLES; i++) {
            double angle = Math.toRadians(graine + i * 360.0 / ETINCELLES);
            double distance = rayon * (0.8 + 0.4 * (i % 3) / 2.0);
            g2.setColor(Theme.avecAlpha(coeur, alpha));
            g2.fill(new Ellipse2D.Double(cx + Math.cos(angle) * distance - taille,
                    cy + Math.sin(angle) * distance - taille, 2 * taille, 2 * taille));
        }
    }

    private static void tir(Graphics2D g2, Repere r, Effet.Tir t, double p) {
        float alpha = (float) Math.max(0, 1 - p);
        if (t.cibles().isEmpty()) {
            anneau(g2, r, t.origine(), Theme.ACCENT, 1.2, p);
            return;
        }
        double ox = r.centreX(t.origine());
        double oy = r.centreY(t.origine());
        double avance = Math.min(1, p * 3);
        for (Position cible : t.cibles()) {
            double cx = r.centreX(cible);
            double cy = r.centreY(cible);
            double tx = ox + (cx - ox) * avance;
            double ty = oy + (cy - oy) * avance;
            g2.setStroke(new BasicStroke(r.cote() * 0.22f * alpha + 1f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.avecAlpha(Theme.ACCENT, 0.25 * alpha));
            g2.draw(new Line2D.Double(ox, oy, tx, ty));
            g2.setStroke(new BasicStroke(r.cote() * 0.07f * alpha + 1f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.avecAlpha(Color.WHITE, 0.9 * alpha));
            g2.draw(new Line2D.Double(ox, oy, tx, ty));
            if (avance >= 1) {
                anneau(g2, r, cible, Theme.DANGER, 1.0, Math.min(1, (p - 1.0 / 3) * 1.5));
            }
        }
    }

    private static void variation(Graphics2D g2, Repere r, Effet.Variation v, double p) {
        String texte = (v.delta() > 0 ? "+" : "") + v.delta();
        Color couleur = v.delta() < 0 ? Theme.DANGER : Theme.VERT;
        float alpha = (float) (1 - p * p);
        g2.setFont(Theme.police(Font.BOLD, r.cote() * 0.45f));
        double largeur = g2.getFontMetrics().stringWidth(texte);
        float x = (float) (r.centreX(v.position()) - largeur / 2);
        float y = (float) (r.centreY(v.position()) - r.cote() * 0.25 - p * r.cote() * 0.8);
        g2.setColor(Theme.avecAlpha(Color.BLACK, 0.6 * alpha));
        g2.drawString(texte, x + 1.5f, y + 1.5f);
        g2.setColor(Theme.avecAlpha(couleur, alpha));
        g2.drawString(texte, x, y);
    }
}
