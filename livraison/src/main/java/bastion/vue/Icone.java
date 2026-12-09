package bastion.vue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Icônes vectorielles dessinées en Java2D : nettes à toutes les tailles et sans fichier image.
 * Chaque icône est dessinée dans un repère de 24 × 24 unités, avec la couleur d'avant-plan du
 * composant (atténuée quand il est désactivé).
 */
public final class Icone implements Icon {

    /** Les dessins disponibles. */
    public enum Dessin {
        /** Lecture. */
        LECTURE,
        /** Pause. */
        PAUSE,
        /** Coup suivant. */
        SUIVANT,
        /** Tour complet. */
        TOUR,
        /** Nouvelle partie. */
        REJOUER,
        /** Paramètres. */
        REGLAGES,
        /** Fenêtres des joueurs. */
        FENETRES,
        /** Œil. */
        OEIL,
        /** Œil barré (caché). */
        OEIL_BARRE,
        /** Mine. */
        MINE,
        /** Bombe. */
        BOMBE,
        /** Bouclier. */
        BOUCLIER,
        /** Tir horizontal. */
        TIR_H,
        /** Tir vertical. */
        TIR_V,
        /** Attendre. */
        ATTENDRE,
        /** Flèche vers le haut. */
        HAUT,
        /** Flèche vers le bas. */
        BAS,
        /** Flèche vers la gauche. */
        GAUCHE,
        /** Flèche vers la droite. */
        DROITE,
        /** Trophée. */
        TROPHEE,
        /** Éclair (énergie). */
        ECLAIR,
        /** Croix (retirer). */
        FERMER,
        /** Plus (ajouter). */
        PLUS
    }

    private static final double REPERE = 24.0;

    private final Dessin dessin;
    private final int taille;
    private final Color couleur;

    /**
     * Icône de la couleur du composant qui l'affiche.
     *
     * @param dessin le dessin
     * @param taille taille en pixels
     */
    public Icone(Dessin dessin, int taille) {
        this(dessin, taille, null);
    }

    /**
     * Icône d'une couleur imposée.
     *
     * @param dessin  le dessin
     * @param taille  taille en pixels
     * @param couleur la couleur, ou {@code null} pour suivre le composant
     */
    public Icone(Dessin dessin, int taille, Color couleur) {
        this.dessin = dessin;
        this.taille = taille;
        this.couleur = couleur;
    }

    @Override
    public int getIconWidth() {
        return taille;
    }

    @Override
    public int getIconHeight() {
        return taille;
    }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.lisser(g);
        g.translate(x, y);
        g.scale(taille / REPERE, taille / REPERE);
        Color trait = couleur != null ? couleur : c != null ? c.getForeground() : Theme.TEXTE;
        if (c != null && !c.isEnabled()) {
            trait = Theme.alpha(trait, 0.35);
        }
        g.setColor(trait);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dessiner(g, dessin);
        g.dispose();
    }

    /**
     * Dessine un dessin dans le repère 24 × 24 courant (couleur et trait déjà choisis).
     *
     * @param g      le contexte
     * @param dessin le dessin
     */
    public static void dessiner(Graphics2D g, Dessin dessin) {
        switch (dessin) {
            case LECTURE -> g.fill(polygone(7, 4.5, 19.5, 12, 7, 19.5));
            case PAUSE -> {
                g.fill(new RoundRectangle2D.Double(6, 5, 4, 14, 2, 2));
                g.fill(new RoundRectangle2D.Double(14, 5, 4, 14, 2, 2));
            }
            case SUIVANT -> {
                g.fill(polygone(5, 5, 15.5, 12, 5, 19));
                g.fill(new RoundRectangle2D.Double(16.5, 5, 3, 14, 2, 2));
            }
            case TOUR -> {
                g.fill(polygone(3, 5, 12, 12, 3, 19));
                g.fill(polygone(12, 5, 21, 12, 12, 19));
            }
            case REJOUER -> {
                g.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 60, 290, Arc2D.OPEN));
                g.fill(polygone(15, 2.5, 20.5, 5.5, 15.5, 9.5));
            }
            case REGLAGES -> {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7,
                            12 + Math.cos(a) * 9.5, 12 + Math.sin(a) * 9.5));
                }
                g.draw(new Ellipse2D.Double(5.5, 5.5, 13, 13));
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
            }
            case FENETRES -> {
                g.draw(new RoundRectangle2D.Double(3, 4, 11, 9, 3, 3));
                g.draw(new RoundRectangle2D.Double(10, 11, 11, 9, 3, 3));
            }
            case OEIL, OEIL_BARRE -> dessinerOeil(g, dessin == Dessin.OEIL_BARRE);
            case MINE -> {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12, 12, 12 + Math.cos(a) * 9, 12 + Math.sin(a) * 9));
                }
                g.fill(new Ellipse2D.Double(6, 6, 12, 12));
            }
            case BOMBE -> {
                g.fill(new Ellipse2D.Double(3.5, 7.5, 14, 14));
                Path2D meche = new Path2D.Double();
                meche.moveTo(14.5, 8.5);
                meche.quadTo(16.5, 3.5, 20, 4.5);
                g.draw(meche);
                g.fill(new Ellipse2D.Double(19, 2, 3.5, 3.5));
            }
            case BOUCLIER -> g.draw(ecu(12, 12, 9));
            case TIR_H -> {
                g.draw(new Line2D.Double(3, 12, 21, 12));
                g.fill(polygone(2, 12, 7, 8, 7, 16));
                g.fill(polygone(22, 12, 17, 8, 17, 16));
                g.fill(new Ellipse2D.Double(10, 10, 4, 4));
            }
            case TIR_V -> {
                g.draw(new Line2D.Double(12, 3, 12, 21));
                g.fill(polygone(12, 2, 8, 7, 16, 7));
                g.fill(polygone(12, 22, 8, 17, 16, 17));
                g.fill(new Ellipse2D.Double(10, 10, 4, 4));
            }
            case ATTENDRE -> dessinerSablier(g);
            case HAUT -> g.fill(polygone(12, 5, 20, 17, 4, 17));
            case BAS -> g.fill(polygone(12, 19, 20, 7, 4, 7));
            case GAUCHE -> g.fill(polygone(5, 12, 17, 4, 17, 20));
            case DROITE -> g.fill(polygone(19, 12, 7, 4, 7, 20));
            case TROPHEE -> dessinerTrophee(g);
            case ECLAIR -> g.fill(polygone(13.5, 2, 5, 13.5, 11, 13.5, 9.5, 22, 19, 9.5, 13, 9.5));
            case FERMER -> {
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case PLUS -> {
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
            }
            default -> throw new IllegalArgumentException("dessin inconnu : " + dessin);
        }
    }

    private static void dessinerOeil(Graphics2D g, boolean barre) {
        Path2D oeil = new Path2D.Double();
        oeil.moveTo(2.5, 12);
        oeil.quadTo(12, 2, 21.5, 12);
        oeil.quadTo(12, 22, 2.5, 12);
        g.draw(oeil);
        g.fill(new Ellipse2D.Double(9, 9, 6, 6));
        if (barre) {
            g.draw(new Line2D.Double(4, 20, 20, 4));
        }
    }

    private static void dessinerSablier(Graphics2D g) {
        g.draw(new Line2D.Double(6, 3.5, 18, 3.5));
        g.draw(new Line2D.Double(6, 20.5, 18, 20.5));
        g.draw(polygone(7, 4, 17, 4, 12, 12, 17, 20, 7, 20, 12, 12));
    }

    private static void dessinerTrophee(Graphics2D g) {
        Path2D coupe = new Path2D.Double();
        coupe.moveTo(6, 3);
        coupe.lineTo(18, 3);
        coupe.lineTo(17, 10);
        coupe.quadTo(12, 16, 7, 10);
        coupe.closePath();
        g.fill(coupe);
        g.draw(new Arc2D.Double(2.5, 4, 6, 6, 90, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Double(15.5, 4, 6, 6, 90, -180, Arc2D.OPEN));
        g.draw(new Line2D.Double(12, 14, 12, 19));
        g.fill(new RoundRectangle2D.Double(7, 19, 10, 3, 2, 2));
    }

    /**
     * Une silhouette d'écu, utilisée pour le bouclier et l'emblème du Colosse.
     *
     * @param cx    centre x
     * @param cy    centre y
     * @param rayon demi-hauteur
     * @return la silhouette
     */
    public static Path2D ecu(double cx, double cy, double rayon) {
        double w = rayon * 0.85;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - rayon);
        p.quadTo(cx + w * 0.5, cy - rayon * 0.72, cx + w, cy - rayon * 0.72);
        p.quadTo(cx + w, cy + rayon * 0.35, cx, cy + rayon);
        p.quadTo(cx - w, cy + rayon * 0.35, cx - w, cy - rayon * 0.72);
        p.quadTo(cx - w * 0.5, cy - rayon * 0.72, cx, cy - rayon);
        p.closePath();
        return p;
    }

    /**
     * Un polygone fermé.
     *
     * @param points abscisses et ordonnées alternées
     * @return le polygone
     */
    public static Path2D polygone(double... points) {
        Path2D p = new Path2D.Double();
        p.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            p.lineTo(points[i], points[i + 1]);
        }
        p.closePath();
        return p;
    }
}
