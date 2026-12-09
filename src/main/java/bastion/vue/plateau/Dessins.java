package bastion.vue.plateau;

import bastion.vue.Icone;
import bastion.vue.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;

/**
 * Dessins vectoriels des éléments du plateau : sol, murs, pastilles, engins et combattants.
 *
 * <p>Toutes les méthodes prennent la taille de case {@code s} : le plateau reste net quelle que soit
 * la taille de la fenêtre. Le paramètre {@code t} (temps en secondes) anime les éléments vivants :
 * pulsation des pastilles, mèche des bombes, témoin des mines.
 */
public final class Dessins {

    private Dessins() {
    }

    // ================================================================== terrain

    /**
     * Une case de sol.
     *
     * @param g      le contexte
     * @param x      bord gauche de la case
     * @param y      bord haut de la case
     * @param s      taille de case
     * @param sombre vrai pour la case sombre du damier
     */
    public static void sol(Graphics2D g, double x, double y, double s, boolean sombre) {
        Color base = sombre ? Theme.SOL_B : Theme.SOL_A;
        RoundRectangle2D dalle = new RoundRectangle2D.Double(x + 1, y + 1, s - 2, s - 2, s * 0.18, s * 0.18);
        g.setPaint(new GradientPaint((float) x, (float) y, Theme.melange(base, Color.WHITE, 0.035),
                (float) x, (float) (y + s), Theme.melange(base, Color.BLACK, 0.12)));
        g.fill(dalle);
        g.setColor(Theme.alpha(Color.WHITE, 0.025));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(x + s * 0.2, y + 1.5, x + s * 0.8, y + 1.5));
    }

    /**
     * Un mur : bloc de pierre en relief, avec des joints de briques.
     *
     * @param g le contexte
     * @param x bord gauche
     * @param y bord haut
     * @param s taille de case
     */
    public static void mur(Graphics2D g, double x, double y, double s) {
        double arrondi = s * 0.2;
        g.setColor(Theme.alpha(Color.BLACK, 0.35));
        g.fill(new RoundRectangle2D.Double(x + 1, y + s * 0.12, s - 2, s - 1, arrondi, arrondi));
        g.setColor(Theme.MUR_FLANC);
        g.fill(new RoundRectangle2D.Double(x + 1, y + 1, s - 2, s - 2, arrondi, arrondi));
        RoundRectangle2D dessus = new RoundRectangle2D.Double(x + 1, y + 1, s - 2, s * 0.8, arrondi, arrondi);
        g.setPaint(new GradientPaint((float) x, (float) y, Theme.MUR_CLAIR, (float) x, (float) (y + s * 0.8),
                Theme.MUR_DESSUS));
        g.fill(dessus);
        g.setColor(Theme.alpha(Theme.MUR_FLANC, 0.55));
        g.setStroke(new BasicStroke((float) Math.max(1, s * 0.025)));
        double milieu = y + 1 + s * 0.4;
        g.draw(new Line2D.Double(x + s * 0.12, milieu, x + s * 0.88, milieu));
        g.draw(new Line2D.Double(x + s * 0.5, y + s * 0.1, x + s * 0.5, milieu));
        g.draw(new Line2D.Double(x + s * 0.3, milieu, x + s * 0.3, y + s * 0.74));
        g.draw(new Line2D.Double(x + s * 0.72, milieu, x + s * 0.72, y + s * 0.74));
        g.setColor(Theme.alpha(Color.WHITE, 0.16));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(x + arrondi * 0.6, y + 1.8, x + s - arrondi * 0.6, y + 1.8));
    }

    // ================================================================== pastilles

    /**
     * Une pastille d'énergie : gemme lumineuse qui flotte et pulse.
     *
     * @param g  le contexte
     * @param cx centre x
     * @param cy centre y
     * @param s  taille de case
     * @param t  temps en secondes
     */
    public static void pastille(Graphics2D g, double cx, double cy, double s, double t) {
        double flottement = Math.sin(t * 2.4 + cx * 0.05) * s * 0.035;
        double pulsation = 0.75 + 0.25 * Math.sin(t * 3.1 + cy * 0.07);
        halo(g, cx, cy + flottement, s * 0.5 * (0.9 + 0.1 * pulsation), Theme.SUCCES, 0.38 * pulsation);
        g.setColor(Theme.alpha(Color.BLACK, 0.3));
        g.fill(new Ellipse2D.Double(cx - s * 0.13, cy + s * 0.24, s * 0.26, s * 0.07));
        double r = s * 0.2;
        Path2D gemme = hexagone(cx, cy + flottement, r, -Math.PI / 2);
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), new Color(0xB8FFE2),
                (float) cx, (float) (cy + r), new Color(0x13A86E)));
        g.fill(gemme);
        g.setColor(Theme.alpha(Color.WHITE, 0.7));
        g.setStroke(new BasicStroke((float) Math.max(1, s * 0.02)));
        g.draw(gemme);
        Graphics2D eclair = (Graphics2D) g.create();
        eclair.translate(cx - r * 0.62, cy + flottement - r * 0.62);
        eclair.scale(r * 1.24 / 24, r * 1.24 / 24);
        eclair.setColor(new Color(0x0B5E3E));
        Icone.dessiner(eclair, Icone.Dessin.ECLAIR);
        eclair.dispose();
    }

    // ================================================================== engins

    /**
     * Une mine : disque métallique à pointes, avec un témoin qui clignote.
     *
     * @param g            le contexte
     * @param cx           centre x
     * @param cy           centre y
     * @param s            taille de case
     * @param proprietaire couleur du poseur
     * @param cachee       vrai si la mine est cachée (dessin estompé)
     * @param t            temps en secondes
     */
    public static void mine(Graphics2D g, double cx, double cy, double s, Color proprietaire, boolean cachee,
                            double t) {
        Graphics2D m = (Graphics2D) g.create();
        if (cachee) {
            m.setComposite(AlphaComposite.SrcOver.derive(0.55f));
        }
        double r = s * 0.2;
        m.setColor(Theme.alpha(Color.BLACK, 0.35));
        m.fill(new Ellipse2D.Double(cx - r * 1.2, cy + r * 0.5, r * 2.4, r * 0.9));
        m.setColor(new Color(0x5A6278));
        m.setStroke(new BasicStroke((float) (s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i + Math.PI / 8;
            m.draw(new Line2D.Double(cx + Math.cos(a) * r * 0.8, cy + Math.sin(a) * r * 0.8,
                    cx + Math.cos(a) * r * 1.45, cy + Math.sin(a) * r * 1.45));
        }
        m.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.35, cy - r * 0.4), (float) (r * 1.4),
                new float[] {0f, 1f}, new Color[] {new Color(0x8891A8), new Color(0x262B38)}));
        m.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        m.setColor(proprietaire);
        m.setStroke(new BasicStroke((float) (s * 0.035)));
        m.draw(new Ellipse2D.Double(cx - r * 0.72, cy - r * 0.72, r * 1.44, r * 1.44));
        double clignotement = 0.5 + 0.5 * Math.sin(t * 6 + cx);
        halo(m, cx, cy, r * 0.9, Theme.DANGER, 0.55 * clignotement);
        m.setColor(Theme.melange(new Color(0x6B1020), Theme.DANGER, clignotement));
        m.fill(new Ellipse2D.Double(cx - r * 0.28, cy - r * 0.28, r * 0.56, r * 0.56));
        m.dispose();
        if (cachee) {
            marqueCache(g, cx - s * 0.3, cy - s * 0.3, s);
        }
    }

    /**
     * Une bombe : sphère noire, mèche qui crépite et compte à rebours.
     *
     * @param g            le contexte
     * @param cx           centre x
     * @param cy           centre y
     * @param s            taille de case
     * @param proprietaire couleur du poseur
     * @param rebours      tours restants avant l'explosion
     * @param cachee       vrai si la bombe est cachée
     * @param t            temps en secondes
     */
    public static void bombe(Graphics2D g, double cx, double cy, double s, Color proprietaire, int rebours,
                             boolean cachee, double t) {
        Graphics2D b = (Graphics2D) g.create();
        if (cachee) {
            b.setComposite(AlphaComposite.SrcOver.derive(0.55f));
        }
        boolean urgente = rebours <= 1;
        double r = s * 0.22 * (urgente ? 1 + 0.06 * Math.sin(t * 10) : 1);
        double by = cy + s * 0.04;
        if (urgente) {
            halo(b, cx, by, s * 0.55, Theme.DANGER, 0.25 + 0.15 * Math.sin(t * 10));
        }
        b.setColor(Theme.alpha(Color.BLACK, 0.4));
        b.fill(new Ellipse2D.Double(cx - r * 1.1, by + r * 0.65, r * 2.2, r * 0.8));
        b.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.4, by - r * 0.45), (float) (r * 1.5),
                new float[] {0f, 0.35f, 1f},
                new Color[] {new Color(0x6E7489), new Color(0x2B2F3B), new Color(0x0B0C10)}));
        b.fill(new Ellipse2D.Double(cx - r, by - r, r * 2, r * 2));
        b.setColor(proprietaire);
        b.setStroke(new BasicStroke((float) (s * 0.03)));
        b.draw(new Arc2D.Double(cx - r * 0.78, by - r * 0.78, r * 1.56, r * 1.56, 200, 140, Arc2D.OPEN));
        b.setColor(new Color(0x3A3F4E));
        b.fill(new RoundRectangle2D.Double(cx + r * 0.25, by - r * 1.15, r * 0.55, r * 0.45, 3, 3));
        Path2D meche = new Path2D.Double();
        meche.moveTo(cx + r * 0.52, by - r * 1.1);
        meche.quadTo(cx + r * 0.75, by - r * 1.75, cx + r * 1.25, by - r * 1.6);
        b.setColor(new Color(0xC9A26B));
        b.setStroke(new BasicStroke((float) (s * 0.03), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        b.draw(meche);
        etincelle(b, cx + r * 1.28, by - r * 1.62, s * 0.09, t);
        double pr = s * 0.13;
        double px = cx + s * 0.24;
        double py = cy + s * 0.24;
        Color pastille = rebours <= 1 ? Theme.DANGER : rebours == 2 ? Theme.ALERTE : new Color(0x39425C);
        b.setColor(Theme.alpha(Color.BLACK, 0.5));
        b.fill(new Ellipse2D.Double(px - pr - 1, py - pr + 1, pr * 2 + 2, pr * 2 + 2));
        b.setColor(pastille);
        b.fill(new Ellipse2D.Double(px - pr, py - pr, pr * 2, pr * 2));
        b.setColor(Theme.alpha(Color.WHITE, 0.85));
        b.setStroke(new BasicStroke(1.2f));
        b.draw(new Ellipse2D.Double(px - pr, py - pr, pr * 2, pr * 2));
        texteCentre(b, String.valueOf(rebours), Theme.titre((float) (s * 0.15)), px, py, Color.WHITE);
        b.dispose();
        if (cachee) {
            marqueCache(g, cx - s * 0.3, cy - s * 0.3, s);
        }
    }

    private static void etincelle(Graphics2D g, double x, double y, double taille, double t) {
        double scintillement = 0.7 + 0.3 * Math.sin(t * 23) * Math.sin(t * 17 + 1);
        halo(g, x, y, taille * 2.2, Theme.ALERTE, 0.6 * scintillement);
        g.setColor(new Color(0xFFF1B8));
        g.setStroke(new BasicStroke((float) Math.max(1, taille * 0.25), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i + t * 4;
            double longueur = taille * (0.6 + 0.5 * Math.abs(Math.sin(t * 13 + i)));
            g.draw(new Line2D.Double(x, y, x + Math.cos(a) * longueur, y + Math.sin(a) * longueur));
        }
    }

    /** Pastille « œil barré » qui signale un engin caché. */
    private static void marqueCache(Graphics2D g, double x, double y, double s) {
        double d = s * 0.22;
        Graphics2D b = (Graphics2D) g.create();
        b.setColor(Theme.alpha(Theme.FOND_PROFOND, 0.85));
        b.fill(new Ellipse2D.Double(x - d / 2, y - d / 2, d, d));
        b.setColor(Theme.alpha(Theme.TEXTE, 0.9));
        b.setStroke(new BasicStroke(1f));
        b.draw(new Ellipse2D.Double(x - d / 2, y - d / 2, d, d));
        b.translate(x - d * 0.34, y - d * 0.34);
        b.scale(d * 0.68 / 24, d * 0.68 / 24);
        b.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Icone.dessiner(b, Icone.Dessin.OEIL_BARRE);
        b.dispose();
    }

    // ================================================================== combattants

    /**
     * Le jeton d'un combattant sur le plateau : socle coloré, emblème du type, jauge d'énergie
     * circulaire et, s'il le faut, bulle de bouclier.
     *
     * @param g       le contexte
     * @param cx      centre x
     * @param cy      centre y
     * @param s       taille de case
     * @param couleur couleur du joueur
     * @param type    type du combattant (choix de l'emblème)
     * @param energie énergie / énergie initiale
     * @param bouclier vrai si le bouclier est levé
     * @param t       temps en secondes
     */
    public static void combattant(Graphics2D g, double cx, double cy, double s, Color couleur, String type,
                                  double energie, boolean bouclier, double t) {
        double r = s * 0.33;
        g.setColor(Theme.alpha(Color.BLACK, 0.45));
        g.fill(new Ellipse2D.Double(cx - r * 0.95, cy + r * 0.62, r * 1.9, r * 0.62));
        halo(g, cx, cy, r * 1.7, couleur, 0.28);
        jeton(g, cx, cy, r, couleur, type);

        double anneau = r + s * 0.075;
        g.setStroke(new BasicStroke((float) Math.max(2, s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Theme.alpha(Color.BLACK, 0.55));
        g.draw(new Ellipse2D.Double(cx - anneau, cy - anneau, anneau * 2, anneau * 2));
        double ratio = Math.clamp(energie, 0, 1);
        g.setColor(Theme.couleurEnergie(ratio));
        g.draw(new Arc2D.Double(cx - anneau, cy - anneau, anneau * 2, anneau * 2, 90, -360 * ratio, Arc2D.OPEN));

        if (bouclier) {
            bulleBouclier(g, cx, cy, s, t);
        }
    }

    /**
     * Le socle et l'emblème seuls (utilisés aussi dans la table, l'en-tête et l'ordre du tour).
     *
     * @param g       le contexte
     * @param cx      centre x
     * @param cy      centre y
     * @param r       rayon
     * @param couleur couleur du joueur
     * @param type    type du combattant
     */
    public static void jeton(Graphics2D g, double cx, double cy, double r, Color couleur, String type) {
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.35, cy - r * 0.45), (float) (r * 1.6),
                new float[] {0f, 0.55f, 1f}, new Color[] {Theme.melange(couleur, Color.WHITE, 0.45), couleur,
                    Theme.melange(couleur, Color.BLACK, 0.5)}));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(Theme.melange(couleur, Color.BLACK, 0.55));
        double ri = r * 0.7;
        g.fill(new Ellipse2D.Double(cx - ri, cy - ri, ri * 2, ri * 2));
        g.setColor(Theme.alpha(Color.WHITE, 0.25));
        g.setStroke(new BasicStroke((float) Math.max(1, r * 0.06)));
        g.draw(new Arc2D.Double(cx - r * 0.86, cy - r * 0.86, r * 1.72, r * 1.72, 110, 80, Arc2D.OPEN));
        embleme(g, type, cx, cy, ri * 1.25, Theme.melange(couleur, Color.WHITE, 0.75));
    }

    /** L'emblème propre à chaque type : écu (Colosse), chevrons (Soldat), viseur (Tireur), bombe (Sapeur). */
    private static void embleme(Graphics2D g0, String type, double cx, double cy, double taille, Color couleur) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(cx - taille / 2, cy - taille / 2);
        g.scale(taille / 24, taille / 24);
        g.setColor(couleur);
        g.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        String nom = type == null ? "" : type.toLowerCase(Locale.ROOT);
        if (nom.startsWith("colosse")) {
            g.fill(Icone.ecu(12, 12.5, 8));
            g.setColor(Theme.alpha(Color.BLACK, 0.35));
            g.draw(new Line2D.Double(12, 6.5, 12, 17.5));
        } else if (nom.startsWith("soldat")) {
            Path2D chevrons = new Path2D.Double();
            for (int i = 0; i < 3; i++) {
                chevrons.moveTo(6, 9 + 5 * i);
                chevrons.lineTo(12, 5 + 5 * i);
                chevrons.lineTo(18, 9 + 5 * i);
            }
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(chevrons);
        } else if (nom.startsWith("tireur")) {
            g.draw(new Ellipse2D.Double(5, 5, 14, 14));
            g.draw(new Line2D.Double(12, 2.5, 12, 8));
            g.draw(new Line2D.Double(12, 16, 12, 21.5));
            g.draw(new Line2D.Double(2.5, 12, 8, 12));
            g.draw(new Line2D.Double(16, 12, 21.5, 12));
            g.fill(new Ellipse2D.Double(10.5, 10.5, 3, 3));
        } else if (nom.startsWith("sapeur")) {
            Icone.dessiner(g, Icone.Dessin.BOMBE);
        } else {
            texteCentre(g, nom.isEmpty() ? "?" : nom.substring(0, 1).toUpperCase(Locale.ROOT), Theme.uiGras(14f),
                    12, 12, couleur);
        }
        g.dispose();
    }

    /**
     * La bulle de bouclier animée.
     *
     * @param g  le contexte
     * @param cx centre x
     * @param cy centre y
     * @param s  taille de case
     * @param t  temps en secondes
     */
    public static void bulleBouclier(Graphics2D g, double cx, double cy, double s, double t) {
        double r = s * 0.47;
        Path2D bulle = hexagone(cx, cy, r, Math.PI / 6);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r, new float[] {0.55f, 1f},
                new Color[] {Theme.alpha(Theme.CYAN, 0.02), Theme.alpha(Theme.CYAN, 0.28)}));
        g.fill(bulle);
        g.setColor(Theme.alpha(Theme.CYAN, 0.75 + 0.2 * Math.sin(t * 4)));
        g.setStroke(new BasicStroke((float) Math.max(1.5, s * 0.03)));
        g.draw(bulle);
        g.setColor(Theme.alpha(Color.WHITE, 0.6));
        g.setStroke(new BasicStroke((float) Math.max(1.5, s * 0.035), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        double rr = r * 0.86;
        g.draw(new Arc2D.Double(cx - rr, cy - rr, rr * 2, rr * 2, (t * 120) % 360, 50, Arc2D.OPEN));
    }

    // ================================================================== utilitaires

    /**
     * Un halo lumineux circulaire (dégradé radial vers la transparence).
     *
     * @param g       le contexte
     * @param cx      centre x
     * @param cy      centre y
     * @param rayon   rayon
     * @param couleur couleur
     * @param opacite opacité au centre
     */
    public static void halo(Graphics2D g, double cx, double cy, double rayon, Color couleur, double opacite) {
        if (rayon <= 0 || opacite <= 0) {
            return;
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) rayon, new float[] {0f, 0.45f, 1f},
                new Color[] {Theme.alpha(couleur, opacite), Theme.alpha(couleur, opacite * 0.35),
                    Theme.alpha(couleur, 0)}));
        g.fill(new Ellipse2D.Double(cx - rayon, cy - rayon, rayon * 2, rayon * 2));
    }

    /**
     * Un texte centré sur un point.
     *
     * @param g       le contexte
     * @param texte   le texte
     * @param police  la police
     * @param cx      centre x
     * @param cy      centre y
     * @param couleur la couleur
     */
    public static void texteCentre(Graphics2D g, String texte, Font police, double cx, double cy, Color couleur) {
        g.setFont(police);
        FontMetrics fm = g.getFontMetrics();
        Rectangle2D cadre = fm.getStringBounds(texte, g);
        g.setColor(couleur);
        g.drawString(texte, (float) (cx - cadre.getWidth() / 2), (float) (cy - cadre.getHeight() / 2 + fm.getAscent()));
    }

    /** Un hexagone régulier. */
    private static Path2D hexagone(double cx, double cy, double r, double angleDepart) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i + angleDepart;
            double px = cx + Math.cos(a) * r;
            double py = cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(px, py);
            } else {
                p.lineTo(px, py);
            }
        }
        p.closePath();
        return p;
    }
}
