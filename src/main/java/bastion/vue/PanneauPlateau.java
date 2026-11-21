package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import bastion.vue.animation.Effet;
import bastion.vue.animation.MoteurAnimation;
import bastion.vue.animation.MoteurAnimation.EnCours;
import bastion.vue.animation.SuiviPartie;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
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
        for (EtatEngin engin : plateau.engins()) {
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
        MessageFin.pour(plateau).ifPresent(message -> dessinerMessage(g2, r, message));
    }

    /** Le grand message de fin (ou « Éliminé ») au milieu du plateau. */
    private void dessinerMessage(Graphics2D g2, Repere r, MessageFin message) {
        int largeur = r.cote() * plateau.nombreColonnes();
        int hauteur = r.cote() * plateau.nombreLignes();
        g2.setColor(Theme.avecAlpha(Theme.FOND, message.finDePartie() ? 0.7 : 0.35));
        g2.fillRect(r.x0(), r.y0(), largeur, hauteur);
        Font titre = Theme.police(Font.BOLD, Math.max(22f, Math.min(44f, r.cote() * 0.8f)));
        Font sousTitre = Theme.police(Font.PLAIN, Math.max(13f, Math.min(18f, r.cote() * 0.32f)));
        FontMetrics ft = g2.getFontMetrics(titre);
        FontMetrics fs = g2.getFontMetrics(sousTitre);
        int largeurCarte = Math.max(ft.stringWidth(message.titre()), fs.stringWidth(message.sousTitre())) + 48;
        int hauteurCarte = ft.getHeight() + fs.getHeight() + 28;
        int x = r.x0() + (largeur - largeurCarte) / 2;
        int y = r.y0() + (hauteur - hauteurCarte) / 2;
        g2.setColor(Theme.avecAlpha(Theme.FOND, 0.92));
        g2.fillRoundRect(x, y, largeurCarte, hauteurCarte, 22, 22);
        g2.setColor(message.couleur());
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, largeurCarte, hauteurCarte, 22, 22);
        g2.setFont(titre);
        g2.drawString(message.titre(), x + (largeurCarte - ft.stringWidth(message.titre())) / 2,
                y + 12 + ft.getAscent());
        g2.setFont(sousTitre);
        g2.setColor(Theme.TEXTE_DISCRET);
        g2.drawString(message.sousTitre(), x + (largeurCarte - fs.stringWidth(message.sousTitre())) / 2,
                y + 16 + ft.getHeight() + fs.getAscent());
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
        int arrondi = Math.max(4, cote / 5);
        g2.setColor(Theme.FOND_PLATEAU);                  // le joint entre les cases
        g2.fillRect(x, y, cote, cote);
        if (plateau.estMur(p)) {
            // un bloc aux coins arrondis : arête claire en haut, ombre en bas
            g2.setColor(Theme.avecAlpha(Color.BLACK, 0.35));
            g2.fillRoundRect(x + 1, y + 3, cote - 2, cote - 3, arrondi, arrondi);
            g2.setColor(Theme.MUR);
            g2.fillRoundRect(x + 1, y + 1, cote - 2, cote - 4, arrondi, arrondi);
            g2.setColor(Theme.MUR_CLAIR);
            g2.fillRoundRect(x + 1, y + 1, cote - 2, Math.max(4, cote / 6), arrondi, arrondi);
            return;
        }
        g2.setColor((p.ligne() + p.colonne()) % 2 == 0 ? Theme.CASE_A : Theme.CASE_B);
        g2.fillRoundRect(x + 1, y + 1, cote - 2, cote - 2, arrondi, arrondi);
        if (surbrillance.contains(p)) {
            g2.setColor(Theme.avecAlpha(Theme.ACCENT, 0.28));
            g2.fillRect(x, y, cote, cote);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(x + 1, y + 1, cote - 2, cote - 2);
        }
        if (plateau.aPastille(p)) {
            double d = Math.max(5, cote * 0.22);
            double cx = r.centreX(p);
            double cy = r.centreY(p);
            g2.setColor(Theme.avecAlpha(Theme.PASTILLE, 0.22));
            g2.fill(new Ellipse2D.Double(cx - d, cy - d, 2 * d, 2 * d));
            g2.setColor(Theme.PASTILLE);
            g2.fill(new Ellipse2D.Double(cx - d / 2, cy - d / 2, d, d));
        }
    }

    private void dessinerEngin(Graphics2D g2, Repere r, EtatEngin engin) {
        // visible par un combattant qui n'existe pas = visible par tout le monde
        boolean visiblePourTous = engin.estVisiblePar(Integer.MIN_VALUE);
        double cx = r.centreX(engin.position());
        double cy = r.centreY(engin.position());
        double rayon = r.cote() * 0.28;
        Color couleur = engin.estBombe() ? Theme.BOMBE : Theme.MINE;
        double opacite = visiblePourTous ? 1.0 : 0.6;
        g2.setColor(Theme.avecAlpha(couleur, 0.2 * opacite));
        g2.fill(new Ellipse2D.Double(cx - rayon * 1.5, cy - rayon * 1.5, rayon * 3, rayon * 3));
        g2.setColor(Theme.avecAlpha(couleur, opacite));
        if (engin.estBombe()) {
            g2.fill(new Ellipse2D.Double(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon));
            g2.setColor(Theme.avecAlpha(Color.WHITE, opacite));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine((int) cx, (int) (cy - rayon), (int) (cx + rayon * 0.5), (int) (cy - rayon * 1.4));
            // le compte à rebours, au centre de la bombe
            String reste = compteARebours(engin);
            g2.setFont(Theme.police(Font.BOLD, (float) Math.max(10, rayon * 1.25)));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.avecAlpha(Theme.FOND, opacite));
            g2.drawString(reste, (float) (cx - fm.stringWidth(reste) / 2.0),
                    (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0));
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
        g2.setColor(Theme.couleurJoueur(engin.identifiantProprietaire()));
        float[] pointilles = visiblePourTous ? null : new float[] {3f, 3f};
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, pointilles, 0f));
        g2.draw(new Ellipse2D.Double(cx - rayon * 1.4, cy - rayon * 1.4, rayon * 2.8, rayon * 2.8));
        if (visiblePourTous) {
            dessinerOeil(g2, cx + rayon * 1.25, cy - rayon * 1.25, rayon * 0.55);
        }
    }

    /**
     * Le texte affiché sur un engin : les tours avant l'explosion d'une bombe, rien pour une mine.
     *
     * @param engin l'engin
     * @return par exemple « 3 », ou une chaîne vide
     */
    static String compteARebours(EtatEngin engin) {
        return engin.estBombe() ? String.valueOf(engin.toursRestants()) : "";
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
        int cote = r.cote();
        double rayon = cote * 0.28;
        Color couleur = Theme.couleurJoueur(c.identifiant());
        if (aLaMain) {                                     // case du joueur courant en surbrillance
            g2.setColor(Theme.avecAlpha(Theme.ACCENT, 0.25));
            g2.fillRoundRect((int) (cx - cote / 2.0) + 2, (int) (cy - cote / 2.0) + 2, cote - 4, cote - 4,
                    cote / 5, cote / 5);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect((int) (cx - cote / 2.0) + 2, (int) (cy - cote / 2.0) + 2, cote - 4, cote - 4,
                    cote / 5, cote / 5);
        }
        if (c.aBouclier()) {
            g2.setColor(Theme.BOUCLIER);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new Ellipse2D.Double(cx - rayon - 5, cy - rayon - 5, 2 * rayon + 10, 2 * rayon + 10));
        }
        // un disque sombre, un anneau épais à la couleur du joueur et son initiale
        g2.setColor(Theme.CARTE);
        g2.fill(new Ellipse2D.Double(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon));
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(new Ellipse2D.Double(cx - rayon, cy - rayon, 2 * rayon, 2 * rayon));
        g2.setFont(Theme.police(Font.BOLD, (float) (rayon * 1.1)));
        FontMetrics fm = g2.getFontMetrics();
        String lettre = c.nom().isEmpty() ? "?" : c.nom().substring(0, 1).toUpperCase();
        g2.drawString(lettre, (float) (cx - fm.stringWidth(lettre) / 2.0), (float) (cy + fm.getAscent() * 0.35));
        dessinerBarreEnergie(g2, r, c, cx, cy);
    }

    /** La barre de vie sous le combattant : verte, orange puis rouge selon l'énergie qui reste. */
    private void dessinerBarreEnergie(Graphics2D g2, Repere r, EtatCombattant c, double cx, double cy) {
        double largeur = Math.round(r.cote() * 0.8);
        double hauteur = Math.max(3, Math.round(r.cote() / 14.0));
        Theme.dessinerJauge(g2, Math.round(cx - largeur / 2), Math.round(cy + r.cote() * 0.32), largeur, hauteur,
                (double) c.energie() / suivi.energieMax(c));
    }
}
