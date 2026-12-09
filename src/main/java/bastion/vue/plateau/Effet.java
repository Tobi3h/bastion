package bastion.vue.plateau;

import bastion.modele.grille.Position;
import bastion.vue.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Random;

/**
 * Effet visuel éphémère superposé au plateau : rayon de tir, explosion, texte flottant...
 *
 * <p>Un effet connaît sa date de début et sa durée ; {@link #dessiner(Graphics2D, GeometriePlateau, double)}
 * reçoit sa progression entre 0 et 1. Les effets sont purement décoratifs : ils ne lisent jamais le modèle.
 */
public abstract class Effet {

    private final long debut;
    private final long duree;

    /**
     * Crée un effet.
     *
     * @param debut date de début, en millisecondes
     * @param duree durée, en millisecondes
     */
    protected Effet(long debut, long duree) {
        this.debut = debut;
        this.duree = duree;
    }

    /**
     * Indique si l'effet est fini.
     *
     * @param maintenant date courante, en millisecondes
     * @return vrai si l'effet est terminé
     */
    public boolean estFini(long maintenant) {
        return maintenant - debut >= duree;
    }

    /**
     * Dessine l'effet à la date donnée (rien avant son début).
     *
     * @param g          le contexte
     * @param geometrie  la géométrie du plateau
     * @param maintenant date courante, en millisecondes
     */
    public final void dessiner(Graphics2D g, GeometriePlateau geometrie, long maintenant) {
        if (maintenant < debut) {
            return;
        }
        double p = Math.clamp((maintenant - debut) / (double) duree, 0, 1);
        Graphics2D copie = (Graphics2D) g.create();
        dessiner(copie, geometrie, p);
        copie.dispose();
    }

    /**
     * Dessine l'effet à une étape de sa progression.
     *
     * @param g         un contexte jetable
     * @param geometrie la géométrie du plateau
     * @param p         progression, de 0 à 1
     */
    protected abstract void dessiner(Graphics2D g, GeometriePlateau geometrie, double p);

    /**
     * Courbe de décélération.
     *
     * @param p progression, de 0 à 1
     * @return la progression ralentie en fin de course
     */
    static double ralenti(double p) {
        return 1 - Math.pow(1 - p, 3);
    }

    // ===================================================================== tir

    /** Rayon laser le long d'une ligne de tir. */
    public static final class Rayon extends Effet {
        private final Position origine;
        private final List<Position> extremites;
        private final Color couleur;

        /**
         * Crée le rayon.
         *
         * @param debut      date de début
         * @param origine    case du tireur
         * @param extremites cases les plus lointaines atteintes, une par direction
         * @param couleur    couleur du tireur
         */
        public Rayon(long debut, Position origine, List<Position> extremites, Color couleur) {
            super(debut, 520);
            this.origine = origine;
            this.extremites = List.copyOf(extremites);
            this.couleur = couleur;
        }

        @Override
        protected void dessiner(Graphics2D g, GeometriePlateau geo, double p) {
            double s = geo.cote();
            double ox = geo.cx(origine.colonne());
            double oy = geo.cy(origine.ligne());
            double croissance = Math.min(1, p * 5);
            double fondu = p < 0.2 ? 1 : 1 - (p - 0.2) / 0.8;
            for (Position fin : extremites) {
                double ex = ox + (geo.cx(fin.colonne()) - ox) * croissance;
                double ey = oy + (geo.cy(fin.ligne()) - oy) * croissance;
                double dx = Math.signum(fin.colonne() - origine.colonne()) * s * 0.45;
                double dy = Math.signum(fin.ligne() - origine.ligne()) * s * 0.45;
                Line2D ligne = new Line2D.Double(ox, oy, ex + dx * croissance, ey + dy * croissance);
                trait(g, ligne, s * 0.32, Theme.alpha(couleur, 0.18 * fondu));
                trait(g, ligne, s * 0.14, Theme.alpha(couleur, 0.55 * fondu));
                trait(g, ligne, s * 0.045, Theme.alpha(Color.WHITE, 0.95 * fondu));
                if (croissance >= 1) {
                    Dessins.halo(g, ex + dx, ey + dy, s * 0.35 * (1 - p * 0.5), couleur, 0.7 * fondu);
                }
            }
            Dessins.halo(g, ox, oy, s * 0.55 * (1 - p * 0.6), Color.WHITE, 0.6 * fondu);
        }

        private static void trait(Graphics2D g, Line2D ligne, double epaisseur, Color couleur) {
            g.setStroke(new BasicStroke((float) epaisseur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(couleur);
            g.draw(ligne);
        }
    }

    // ===================================================================== explosion

    /** Explosion : éclair, boule de feu, onde de choc, cases soufflées, étincelles et fumée. */
    public static final class Deflagration extends Effet {
        private final Position centre;
        private final List<Position> zone;
        private final double[] angles;
        private final double[] vitesses;
        private final double[] tailles;
        private final boolean grosse;

        /**
         * Crée l'explosion.
         *
         * @param debut  date de début
         * @param centre case de l'engin
         * @param zone   cases soufflées
         * @param grosse vrai pour une bombe, faux pour une mine
         * @param graine graine des étincelles
         */
        public Deflagration(long debut, Position centre, List<Position> zone, boolean grosse, long graine) {
            super(debut, grosse ? 1100 : 850);
            this.centre = centre;
            this.zone = List.copyOf(zone);
            this.grosse = grosse;
            Random hasard = new Random(graine);
            int n = grosse ? 46 : 26;
            angles = new double[n];
            vitesses = new double[n];
            tailles = new double[n];
            for (int i = 0; i < n; i++) {
                angles[i] = hasard.nextDouble() * Math.PI * 2;
                vitesses[i] = 0.4 + hasard.nextDouble() * (grosse ? 1.4 : 0.9);
                tailles[i] = 0.03 + hasard.nextDouble() * 0.06;
            }
        }

        @Override
        protected void dessiner(Graphics2D g, GeometriePlateau geo, double p) {
            double s = geo.cote();
            double cx = geo.cx(centre.colonne());
            double cy = geo.cy(centre.ligne());
            double fondu = 1 - p;
            double chaleur = Math.max(0, 1 - p * 1.6);
            for (Position c : zone) {
                if (chaleur <= 0) {
                    break;
                }
                g.setColor(Theme.alpha(Theme.melange(Theme.ALERTE, Theme.DANGER, p * 1.5), 0.45 * chaleur));
                g.fill(new RoundRectangle2D.Double(geo.x(c.colonne()) + 2, geo.y(c.ligne()) + 2, s - 4, s - 4,
                        s * 0.2, s * 0.2));
            }
            if (p < 0.35) {
                Dessins.halo(g, cx, cy, s * (grosse ? 2.2 : 1.2), new Color(0xFFF4D6), 0.95 * (1 - p / 0.35));
            }
            double feu = s * (grosse ? 1.25 : 0.7) * ralenti(Math.min(1, p * 2.2));
            Dessins.halo(g, cx, cy, feu, Theme.ALERTE, 0.85 * Math.max(0, 1 - p * 1.4));
            double onde = s * (grosse ? 1.9 : 1.0) * ralenti(p);
            g.setStroke(new BasicStroke((float) (s * 0.08 * fondu + 0.5)));
            g.setColor(Theme.alpha(new Color(0xFFE2A8), 0.8 * fondu));
            g.draw(new Ellipse2D.Double(cx - onde, cy - onde, onde * 2, onde * 2));
            for (int i = 0; i < angles.length; i++) {
                double d = s * vitesses[i] * ralenti(p);
                double px = cx + Math.cos(angles[i]) * d;
                double py = cy + Math.sin(angles[i]) * d + s * 0.25 * p * p;
                double r = s * tailles[i] * (1 - p * 0.7);
                g.setColor(Theme.alpha(Theme.melange(new Color(0xFFF1B8), Theme.DANGER, p), fondu));
                g.fill(new Ellipse2D.Double(px - r, py - r, r * 2, r * 2));
            }
            if (p > 0.25) {
                double q = (p - 0.25) / 0.75;
                for (int i = 0; i < (grosse ? 6 : 3); i++) {
                    double px = cx + Math.cos(angles[i]) * s * 0.35 * q;
                    double py = cy - s * 0.4 * q + Math.sin(angles[i]) * s * 0.2;
                    double r = s * (0.18 + 0.25 * q);
                    g.setColor(Theme.alpha(new Color(0x4A5063), 0.35 * (1 - q)));
                    g.fill(new Ellipse2D.Double(px - r, py - r, r * 2, r * 2));
                }
            }
        }
    }

    // ===================================================================== textes

    /** Texte qui s'élève et s'estompe : dégâts, énergie regagnée, coup bloqué. */
    public static final class TexteFlottant extends Effet {
        private final Position position;
        private final String texte;
        private final Color couleur;

        /**
         * Crée le texte.
         *
         * @param debut    date de début
         * @param position case d'origine
         * @param texte    le texte
         * @param couleur  sa couleur
         */
        public TexteFlottant(long debut, Position position, String texte, Color couleur) {
            super(debut, 1200);
            this.position = position;
            this.texte = texte;
            this.couleur = couleur;
        }

        @Override
        protected void dessiner(Graphics2D g, GeometriePlateau geo, double p) {
            double s = geo.cote();
            double cx = geo.cx(position.colonne());
            double cy = geo.cy(position.ligne()) - s * 0.35 - s * 0.55 * ralenti(p);
            double opacite = p < 0.7 ? 1 : 1 - (p - 0.7) / 0.3;
            double rebond = p < 0.12 ? 0.6 + p / 0.12 * 0.55 : p < 0.22 ? 1.15 - (p - 0.12) : 1.05;
            g.setComposite(AlphaComposite.SrcOver.derive((float) opacite));
            float taille = (float) (Math.max(11, s * 0.3) * rebond);
            Dessins.texteCentre(g, texte, Theme.titre(taille), cx + 1.5, cy + 1.5, Theme.alpha(Color.BLACK, 0.7));
            Dessins.texteCentre(g, texte, Theme.titre(taille), cx, cy, couleur);
        }
    }

    // ===================================================================== ondes

    /** Onde circulaire : bouclier, pastille, pose d'un engin. */
    public static final class Onde extends Effet {
        private final Position position;
        private final Color couleur;
        private final double rayonMax;
        private final boolean versLInterieur;

        /**
         * Crée l'onde.
         *
         * @param debut          date de début
         * @param position       la case
         * @param couleur        la couleur
         * @param rayonMax       rayon maximal, en cases
         * @param versLInterieur vrai pour une onde qui se contracte
         */
        public Onde(long debut, Position position, Color couleur, double rayonMax, boolean versLInterieur) {
            super(debut, 650);
            this.position = position;
            this.couleur = couleur;
            this.rayonMax = rayonMax;
            this.versLInterieur = versLInterieur;
        }

        @Override
        protected void dessiner(Graphics2D g, GeometriePlateau geo, double p) {
            double s = geo.cote();
            double k = versLInterieur ? 1 - ralenti(p) : ralenti(p);
            double r = s * (0.2 + rayonMax * k);
            g.setStroke(new BasicStroke((float) Math.max(1, s * 0.06 * (1 - p))));
            g.setColor(Theme.alpha(couleur, 0.9 * (1 - p)));
            g.draw(new Ellipse2D.Double(geo.cx(position.colonne()) - r, geo.cy(position.ligne()) - r, r * 2, r * 2));
        }
    }

    // ===================================================================== élimination

    /** Éclatement du jeton d'un combattant éliminé. */
    public static final class Eclatement extends Effet {
        private final Position position;
        private final Color couleur;

        /**
         * Crée l'éclatement.
         *
         * @param debut    date de début
         * @param position case du combattant
         * @param couleur  couleur du joueur
         */
        public Eclatement(long debut, Position position, Color couleur) {
            super(debut, 1300);
            this.position = position;
            this.couleur = couleur;
        }

        @Override
        protected void dessiner(Graphics2D g, GeometriePlateau geo, double p) {
            double s = geo.cote();
            double cx = geo.cx(position.colonne());
            double cy = geo.cy(position.ligne());
            double fondu = 1 - p;
            Dessins.halo(g, cx, cy, s * (0.6 + p), couleur, 0.6 * fondu);
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * 2 * i / 10 + 0.3;
                double d = s * 0.9 * ralenti(p);
                Graphics2D eclat = (Graphics2D) g.create();
                eclat.translate(cx + Math.cos(a) * d, cy + Math.sin(a) * d + s * 0.4 * p * p);
                eclat.rotate(a + p * 6);
                eclat.setColor(Theme.alpha(couleur, fondu));
                double w = s * 0.12 * (1 - p * 0.5);
                eclat.fill(new Rectangle2D.Double(-w / 2, -w / 4, w, w / 2));
                eclat.dispose();
            }
            if (p < 0.6) {
                g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - p / 0.6)));
                Dessins.texteCentre(g, "K.O.", Theme.titre((float) (s * 0.32)), cx, cy - s * 0.1 - p * s * 0.4,
                        Color.WHITE);
            }
        }
    }
}
