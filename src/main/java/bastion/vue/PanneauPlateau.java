package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import bastion.vue.animation.Effet;
import bastion.vue.animation.MoteurAnimation;
import bastion.vue.animation.MoteurAnimation.EnCours;
import bastion.vue.animation.Photo.PhotoEngin;
import bastion.vue.animation.SuiviPartie;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JPanel;

/**
 * Panneau qui dessine un {@link Plateau} : murs, pastilles, engins, combattants et effets animés.
 *
 * <p>Il ne connaît que l'interface en lecture seule {@link Plateau}. On peut donc lui donner la partie
 * réelle (vue de l'arbitre) ou un {@code ProxyPlateauJoueur} (vue d'un joueur) : le dessin est le même,
 * seules les données changent. Il se redessine à chaque changement signalé par le {@link SuiviPartie}
 * (Observer) et joue les animations avec un {@link MoteurAnimation} (US15, US27).
 */
public final class PanneauPlateau extends JPanel implements SuiviPartie.Observateur {

    private static final long serialVersionUID = 1L;
    private static final int COTE_PREFERE = 52;
    private static final int MARGE = 14;

    private final transient Plateau plateau;
    private final transient SuiviPartie suivi;
    private final transient MoteurAnimation moteur;
    private transient Set<Position> surbrillance = Set.of();
    private transient Consumer<Position> surClic = p -> { };

    /**
     * Crée le panneau avec son propre suivi. Il faut ensuite appeler {@link #connecter()}.
     *
     * @param plateau le plateau à dessiner
     * @throws NullPointerException si le plateau est nul
     */
    public PanneauPlateau(Plateau plateau) {
        this(plateau, new SuiviPartie(plateau));
    }

    /**
     * Crée le panneau avec un suivi partagé avec d'autres composants de la même fenêtre.
     *
     * @param plateau le plateau à dessiner
     * @param suivi   le suivi de ce plateau
     * @throws NullPointerException si un argument est nul
     */
    public PanneauPlateau(Plateau plateau, SuiviPartie suivi) {
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        this.suivi = Objects.requireNonNull(suivi, "Le suivi ne peut pas être nul");
        this.moteur = new MoteurAnimation(this::repaint);
        setBackground(Theme.FOND_PLATEAU);
        setPreferredSize(new Dimension(plateau.nombreColonnes() * COTE_PREFERE + 2 * MARGE,
                plateau.nombreLignes() * COTE_PREFERE + 2 * MARGE));
        suivi.abonner(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                positionAu(e.getX(), e.getY()).ifPresent(p -> surClic.accept(p));
            }
        });
    }

    /** S'abonne à la partie (sans effet si c'est déjà fait). */
    public void connecter() {
        suivi.connecter();
    }

    /** Se désabonne de la partie (sans effet si ce n'est pas connecté). */
    public void deconnecter() {
        suivi.deconnecter();
    }

    /**
     * Met en valeur des cases (par exemple celles où le joueur peut poser un engin).
     *
     * @param cases les cases à surligner (vide : aucune)
     */
    public void fixerSurbrillance(Set<Position> cases) {
        this.surbrillance = Set.copyOf(cases);
        repaint();
    }

    /**
     * Enregistre ce qui se passe quand on clique sur une case de la grille.
     *
     * @param action reçoit la case cliquée
     * @throws NullPointerException si l'action est nulle
     */
    public void surClic(Consumer<Position> action) {
        this.surClic = Objects.requireNonNull(action, "action");
    }

    /**
     * Trouve la case située sous un point de l'écran.
     *
     * @param x abscisse en pixels
     * @param y ordonnée en pixels
     * @return la case, ou rien si le point est hors de la grille
     */
    public Optional<Position> positionAu(int x, int y) {
        Repere r = repere();
        int colonne = Math.floorDiv(x - r.x0(), r.cote());
        int ligne = Math.floorDiv(y - r.y0(), r.cote());
        if (colonne < 0 || ligne < 0 || colonne >= plateau.nombreColonnes() || ligne >= plateau.nombreLignes()) {
            return Optional.empty();
        }
        return Optional.of(new Position(ligne, colonne));
    }

    @Override
    public void changement(Evenement evenement, List<Effet> effets) {
        moteur.ajouter(effets, MoteurAnimation.maintenant());
        repaint();
    }

    private Repere repere() {
        int colonnes = plateau.nombreColonnes();
        int lignes = plateau.nombreLignes();
        int cote = Math.max(8, Math.min((getWidth() - 2 * MARGE) / colonnes, (getHeight() - 2 * MARGE) / lignes));
        return new Repere((getWidth() - cote * colonnes) / 2, (getHeight() - cote * lignes) / 2, cote);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            dessiner(g2);
        } finally {
            g2.dispose();
        }
    }

    private void dessiner(Graphics2D g2) {
        Repere r = repere();
        List<EnCours> effets = moteur.enCours(MoteurAnimation.maintenant());
        dessinerCadre(g2, r);
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            for (int c = 0; c < plateau.nombreColonnes(); c++) {
                dessinerCase(g2, r, new Position(l, c));
            }
        }
        for (PhotoEngin engin : suivi.photo().engins()) {
            dessinerEngin(g2, r, engin);
        }
        Map<Integer, EnCours> glissements = new HashMap<>();
        for (EnCours e : effets) {
            if (e.effet() instanceof Effet.Deplacement d) {
                glissements.put(d.identifiant(), e);
            }
        }
        Optional<EtatCombattant> courant = plateau.combattantCourant();
        for (EtatCombattant c : plateau.combattants()) {
            if (c.estVivant()) {
                boolean aLaMain = courant.isPresent() && courant.get().identifiant() == c.identifiant();
                dessinerCombattant(g2, r, c, aLaMain, glissements.get(c.identifiant()));
            }
        }
        RenduEffets.dessiner(g2, r, effets);
    }

    private void dessinerCadre(Graphics2D g2, Repere r) {
        int largeur = r.cote() * plateau.nombreColonnes();
        int hauteur = r.cote() * plateau.nombreLignes();
        g2.setColor(Theme.avecAlpha(Color.BLACK, 0.35));
        g2.fillRoundRect(r.x0() - 4, r.y0() - 2, largeur + 8, hauteur + 10, 18, 18);
        g2.setColor(Theme.BORDURE);
        g2.fillRoundRect(r.x0() - 4, r.y0() - 4, largeur + 8, hauteur + 8, 18, 18);
    }

    private void dessinerCase(Graphics2D g2, Repere r, Position p) {
        int x = r.x(p.colonne());
        int y = r.y(p.ligne());
        int cote = r.cote();
        if (plateau.estMur(p)) {
            g2.setColor(Theme.MUR);
            g2.fillRect(x, y, cote, cote);
            g2.setColor(Theme.MUR_CLAIR);
            g2.fillRect(x, y, cote, Math.max(3, cote / 10));
            g2.setColor(Theme.avecAlpha(Color.BLACK, 0.3));
            g2.fillRect(x, y + cote - Math.max(3, cote / 12), cote, Math.max(3, cote / 12));
            return;
        }
        g2.setColor((p.ligne() + p.colonne()) % 2 == 0 ? Theme.CASE_A : Theme.CASE_B);
        g2.fillRect(x, y, cote, cote);
        if (surbrillance.contains(p)) {
            g2.setColor(Theme.avecAlpha(Theme.ACCENT, 0.28));
            g2.fillRect(x, y, cote, cote);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(x + 1, y + 1, cote - 2, cote - 2);
        }
        if (suivi.photo().pastilles().contains(p)) {
            double d = Math.max(5, cote * 0.22);
            double cx = r.centreX(p);
            double cy = r.centreY(p);
            g2.setColor(Theme.avecAlpha(Theme.PASTILLE, 0.22));
            g2.fill(new Ellipse2D.Double(cx - d, cy - d, 2 * d, 2 * d));
            g2.setColor(Theme.PASTILLE);
            g2.fill(new Ellipse2D.Double(cx - d / 2, cy - d / 2, d, d));
        }
    }

    private void dessinerEngin(Graphics2D g2, Repere r, PhotoEngin engin) {
        double cx = r.centreX(engin.position());
        double cy = r.centreY(engin.position());
        double rayon = r.cote() * 0.28;
        Color couleur = engin.bombe() ? Theme.BOMBE : Theme.MINE;
        double opacite = engin.visiblePourTous() ? 1.0 : 0.6;
        g2.setColor(Theme.avecAlpha(couleur, 0.2 * opacite));
        g2.fill(new Ellipse2D.Double(cx - rayon * 1.5, cy - rayon * 1.5, rayon * 3, rayon * 3));
        g2.setColor(Theme.avecAlpha(couleur, opacite));
        if (engin.bombe()) {
            g2.fill(new Ellipse2D.Double(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon));
            g2.setColor(Theme.avecAlpha(Color.WHITE, opacite));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine((int) cx, (int) (cy - rayon), (int) (cx + rayon * 0.5), (int) (cy - rayon * 1.4));
        } else {
            Path2D.Double losange = new Path2D.Double();
            losange.moveTo(cx, cy - rayon * 1.1);
            losange.lineTo(cx + rayon * 1.1, cy);
            losange.lineTo(cx, cy + rayon * 1.1);
            losange.lineTo(cx - rayon * 1.1, cy);
            losange.closePath();
            g2.fill(losange);
        }
        // L'anneau a la couleur du poseur : continu si l'engin est visible de tous, en pointillés
        // s'il est caché (on ne voit alors que les siens, grâce au proxy).
        g2.setColor(Theme.couleurJoueur(engin.proprietaire()));
        float[] pointilles = engin.visiblePourTous() ? null : new float[] {3f, 3f};
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, pointilles, 0f));
        g2.draw(new Ellipse2D.Double(cx - rayon * 1.4, cy - rayon * 1.4, rayon * 2.8, rayon * 2.8));
        if (engin.visiblePourTous()) {
            dessinerOeil(g2, cx + rayon * 1.25, cy - rayon * 1.25, rayon * 0.55);
        }
    }

    /** Un petit œil : l'engin est visible de tous les combattants. */
    private static void dessinerOeil(Graphics2D g2, double cx, double cy, double taille) {
        Path2D.Double oeil = new Path2D.Double();
        oeil.moveTo(cx - taille, cy);
        oeil.quadTo(cx, cy - taille * 0.9, cx + taille, cy);
        oeil.quadTo(cx, cy + taille * 0.9, cx - taille, cy);
        oeil.closePath();
        g2.setColor(Color.WHITE);
        g2.fill(oeil);
        g2.setColor(Theme.FOND);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(oeil);
        double pupille = taille * 0.45;
        g2.fill(new Ellipse2D.Double(cx - pupille, cy - pupille, 2 * pupille, 2 * pupille));
    }

    private void dessinerCombattant(Graphics2D g2, Repere r, EtatCombattant c, boolean aLaMain, EnCours glissement) {
        double cx = r.centreX(c.position());
        double cy = r.centreY(c.position());
        if (glissement != null && glissement.effet() instanceof Effet.Deplacement d) {
            double t = 1 - Math.pow(1 - glissement.progression(), 3);
            cx = r.centreX(d.de()) + (r.centreX(d.vers()) - r.centreX(d.de())) * t;
            cy = r.centreY(d.de()) + (r.centreY(d.vers()) - r.centreY(d.de())) * t;
        }
        double diametre = r.cote() * 0.68;
        Color couleur = Theme.couleurJoueur(c.identifiant());
        if (aLaMain) {
            g2.setColor(Theme.avecAlpha(couleur, 0.22));
            double halo = diametre * 1.55;
            g2.fill(new Ellipse2D.Double(cx - halo / 2, cy - halo / 2, halo, halo));
        }
        g2.setColor(Theme.avecAlpha(Color.BLACK, 0.4));
        g2.fill(new Ellipse2D.Double(cx - diametre / 2 + 2, cy - diametre / 2 + 3, diametre, diametre));
        g2.setPaint(new RadialGradientPaint((float) (cx - diametre * 0.15), (float) (cy - diametre * 0.2),
                (float) (diametre * 0.75), new float[] {0f, 1f}, new Color[] {couleur.brighter(), couleur.darker()}));
        g2.fill(new Ellipse2D.Double(cx - diametre / 2, cy - diametre / 2, diametre, diametre));
        if (c.aBouclier()) {
            g2.setColor(Theme.BOUCLIER);
            g2.setStroke(new BasicStroke(3f));
            double b = diametre + 8;
            g2.draw(new Ellipse2D.Double(cx - b / 2, cy - b / 2, b, b));
        }
        if (aLaMain) {
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new Ellipse2D.Double(cx - diametre / 2, cy - diametre / 2, diametre, diametre));
        }
        g2.setFont(Theme.police(Font.BOLD, (float) (diametre * 0.5)));
        FontMetrics fm = g2.getFontMetrics();
        String lettre = c.nom().isEmpty() ? "?" : c.nom().substring(0, 1).toUpperCase();
        g2.setColor(Theme.FOND);
        g2.drawString(lettre, (float) (cx - fm.stringWidth(lettre) / 2.0), (float) (cy + fm.getAscent() * 0.35));
        dessinerBarreEnergie(g2, r, c, cx, cy);
    }

    private void dessinerBarreEnergie(Graphics2D g2, Repere r, EtatCombattant c, double cx, double cy) {
        double largeur = r.cote() * 0.7;
        double hauteur = Math.max(3, r.cote() * 0.07);
        double x = cx - largeur / 2;
        double y = cy + r.cote() * 0.36;
        double ratio = Math.max(0, Math.min(1, (double) c.energie() / suivi.energieMax()));
        g2.setColor(Theme.avecAlpha(Color.BLACK, 0.6));
        g2.fillRoundRect((int) x - 1, (int) y - 1, (int) largeur + 2, (int) hauteur + 2, 4, 4);
        Color remplissage = ratio > 0.5 ? Theme.VERT : ratio > 0.25 ? Theme.PASTILLE : Theme.DANGER;
        g2.setColor(remplissage);
        g2.fillRoundRect((int) x, (int) y, (int) (largeur * ratio), (int) hauteur, 3, 3);
    }
}
