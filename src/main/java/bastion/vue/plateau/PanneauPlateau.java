package bastion.vue.plateau;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.AttaqueBloquee;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import bastion.vue.Icone;
import bastion.vue.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Le plateau graphique d'une partie : la vue complète (arbitre) ou le proxy d'un joueur.
 *
 * <p>Le composant observe le plateau qu'on lui confie (pattern Observer) et transforme les événements
 * en animations : déplacements fluides, rayons de tir, explosions, textes flottants. Les animations
 * sont enchaînées sur une ligne de temps pour rester lisibles : un combattant arrive sur une mine
 * <em>avant</em> qu'elle n'explose.
 *
 * <p>Le dessin ne dépend que de l'interface {@link Plateau} : le même composant affiche la vue complète
 * et les vues partielles, chacune ne montrant que ce que son observateur a le droit de voir.
 */
public final class PanneauPlateau extends JComponent implements EcouteurPartie {

    private static final long DUREE_PAS_MS = 170;
    private static final double MARGE = 26;
    private static final int IMAGE_MS = 16;
    /** Une animation ne démarre jamais plus de 0,9 s après son événement, même si d'autres attendent. */
    private static final long RETARD_MAX_MS = 900;

    /** Un déplacement en cours d'animation. */
    private record Pas(Position depart, Position arrivee, long debut) {
    }

    private Plateau plateau;
    private final List<Effet> effets = new ArrayList<>();
    private final Map<Integer, Pas> pas = new HashMap<>();
    private final Map<Integer, Long> mourants = new HashMap<>();
    private final Map<EtatEngin, Long> enginsFantomes = new LinkedHashMap<>();
    private final Map<Position, Long> pastillesFantomes = new LinkedHashMap<>();
    private final Set<Position> surbrillance = new HashSet<>();
    private final Timer horloge = new Timer(IMAGE_MS, e -> repaint());
    private final long epoque = System.currentTimeMillis();

    private long curseur;
    private long secousseJusqua;
    private double secousseForce;
    private long finDePartie = -1;
    private Color couleurSurbrillance = Theme.ACCENT;
    private Position survol;
    private Consumer<Position> surClic;
    private BufferedImage fond;
    private String cleFond = "";
    private String consigne;

    /**
     * Crée le plateau graphique.
     *
     * @param plateau le plateau à afficher
     */
    public PanneauPlateau(Plateau plateau) {
        setOpaque(true);
        setPreferredSize(new Dimension(760, 560));
        setToolTipText("");
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                survol = geometrie().caseEn(e.getX(), e.getY()).orElse(null);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                geometrie().caseEn(e.getX(), e.getY()).ifPresent(PanneauPlateau.this::cliquerSur);
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
        observer(plateau);
    }

    /**
     * Change le plateau observé (nouvelle partie, ou autre point de vue).
     *
     * @param nouveau le nouveau plateau
     */
    public void observer(Plateau nouveau) {
        Objects.requireNonNull(nouveau, "plateau");
        if (plateau != null) {
            plateau.retirerEcouteur(this);
        }
        plateau = nouveau;
        plateau.ajouterEcouteur(this);
        effets.clear();
        pas.clear();
        mourants.clear();
        enginsFantomes.clear();
        pastillesFantomes.clear();
        surbrillance.clear();
        cleFond = "";
        finDePartie = plateau.estTerminee() ? maintenant() : -1;
        repaint();
    }

    /**
     * Le plateau affiché.
     *
     * @return le plateau
     */
    public Plateau plateau() {
        return plateau;
    }

    /**
     * Ce qu'il faut faire quand on clique sur une case.
     *
     * @param action reçoit la case cliquée
     */
    public void surClic(Consumer<Position> action) {
        this.surClic = action;
    }

    /**
     * Clique sur une case, comme le ferait la souris.
     *
     * @param position la case cliquée
     */
    public void cliquerSur(Position position) {
        if (surClic != null) {
            surClic.accept(position);
        }
    }

    /**
     * Met des cases en évidence (cibles possibles d'une action humaine).
     *
     * @param cases   les cases
     * @param couleur la couleur de mise en évidence
     */
    public void fixerSurbrillance(Collection<Position> cases, Color couleur) {
        surbrillance.clear();
        surbrillance.addAll(cases);
        couleurSurbrillance = couleur;
    }

    /**
     * Les cases mises en évidence.
     *
     * @return une copie de l'ensemble
     */
    public Set<Position> surbrillance() {
        return Set.copyOf(surbrillance);
    }

    /**
     * Affiche un message en bas du plateau.
     *
     * @param texte le message, ou {@code null} pour l'effacer
     */
    public void fixerConsigne(String texte) {
        this.consigne = texte;
    }

    /**
     * Le message affiché en bas du plateau.
     *
     * @return le message, ou {@code null}
     */
    public String consigne() {
        return consigne;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        horloge.start();
    }

    @Override
    public void removeNotify() {
        horloge.stop();
        super.removeNotify();
    }

    /** Cesse d'observer le plateau (fenêtre fermée). */
    public void detacher() {
        plateau.retirerEcouteur(this);
        horloge.stop();
    }

    private long maintenant() {
        return System.currentTimeMillis() - epoque;
    }

    private GeometriePlateau geometrie() {
        return GeometriePlateau.ajuster(getWidth(), getHeight(), plateau.nombreLignes(), plateau.nombreColonnes(),
                MARGE);
    }

    private Integer observateur() {
        return plateau instanceof ProxyPlateauJoueur proxy ? proxy.identifiantJoueur() : null;
    }

    // ================================================================== événements → animations

    /** Réserve un créneau sur la ligne de temps et renvoie sa date de début. */
    private long planifier(long duree) {
        long n = maintenant();
        long debut = Math.min(Math.max(n, curseur), n + RETARD_MAX_MS);
        curseur = debut + duree;
        return debut;
    }

    /** Une date juste avant la fin du dernier créneau, pour accompagner l'animation en cours. */
    private long pendantLeDernier(long avance) {
        return Math.max(maintenant(), curseur - avance);
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        switch (evenement) {
            case CombattantDeplace e -> pas.put(e.combattant().identifiant(),
                    new Pas(e.depart(), e.arrivee(), planifier(DUREE_PAS_MS)));
            case TirEffectue e -> effets.add(new Effet.Rayon(planifier(140), e.tireur().position(),
                    extremites(e), Theme.couleurJoueur(e.tireur().identifiant())));
            case Explosion e -> exploser(e);
            case CombattantTouche e -> effets.add(new Effet.TexteFlottant(pendantLeDernier(60),
                    e.combattant().position(), "-" + e.degats(), Theme.DANGER));
            case AttaqueBloquee e -> {
                long debut = pendantLeDernier(60);
                effets.add(new Effet.TexteFlottant(debut, e.combattant().position(), "BLOQUÉ", Theme.CYAN));
                effets.add(new Effet.Onde(debut, e.combattant().position(), Theme.CYAN, 0.45, false));
            }
            case PastilleRamassee e -> {
                long debut = pendantLeDernier(40);
                pastillesFantomes.put(e.position(), debut);
                effets.add(new Effet.TexteFlottant(debut, e.position(), "+" + e.energie(), Theme.SUCCES));
                effets.add(new Effet.Onde(debut, e.position(), Theme.SUCCES, 0.5, false));
            }
            case BouclierActive e -> effets.add(new Effet.Onde(planifier(120), e.combattant().position(),
                    Theme.CYAN, 0.6, false));
            case EnginPose e -> effets.add(new Effet.Onde(planifier(120), e.engin().position(),
                    Theme.couleurJoueur(e.poseur().identifiant()), 0.6, true));
            case CombattantElimine e -> {
                long debut = planifier(300);
                mourants.put(e.combattant().identifiant(), debut);
                effets.add(new Effet.Eclatement(debut, e.combattant().position(),
                        Theme.couleurJoueur(e.combattant().identifiant())));
            }
            case ActionImpossible e -> effets.add(new Effet.TexteFlottant(planifier(100), e.combattant().position(),
                    "ÉCHEC", Theme.TEXTE_DISCRET));
            case CombattantAPasse e -> effets.add(new Effet.TexteFlottant(planifier(80), e.combattant().position(),
                    "zZ", Theme.TEXTE_DISCRET));
            case PartieTerminee e -> finDePartie = Math.max(maintenant(), curseur) + 300;
            default -> {
                // les autres événements ne s'animent pas : le plateau se redessine de lui-même
            }
        }
    }

    private void exploser(Explosion e) {
        long debut = planifier(160);
        boolean bombe = e.engin().estBombe();
        Position centre = e.engin().position();
        List<Position> zone = new ArrayList<>(e.zone());
        effets.add(new Effet.Deflagration(debut, centre, zone, bombe, centre.hashCode() * 31L + debut));
        Integer moi = observateur();
        if (moi == null || e.engin().estVisiblePar(moi)) {
            enginsFantomes.put(e.engin(), debut);
        }
        secousseJusqua = debut + (bombe ? 420 : 260);
        secousseForce = bombe ? 6 : 3;
    }

    /** Les extrémités d'un tir, une par direction effectivement parcourue. */
    static List<Position> extremites(TirEffectue tir) {
        Position origine = tir.tireur().position();
        Direction[] sens = tir.horizontal() ? new Direction[] {Direction.GAUCHE, Direction.DROITE}
                : new Direction[] {Direction.HAUT, Direction.BAS};
        List<Position> fins = new ArrayList<>();
        for (Direction d : sens) {
            Position loin = null;
            for (Position p : tir.trajectoire()) {
                int dl = Integer.signum(p.ligne() - origine.ligne());
                int dc = Integer.signum(p.colonne() - origine.colonne());
                boolean dansCeSens = dl == d.decalageLigne() && dc == d.decalageColonne();
                if (dansCeSens && (loin == null || distance(p, origine) > distance(loin, origine))) {
                    loin = p;
                }
            }
            if (loin != null) {
                fins.add(loin);
            }
        }
        return fins;
    }

    private static int distance(Position a, Position b) {
        return Math.abs(a.ligne() - b.ligne()) + Math.abs(a.colonne() - b.colonne());
    }

    // ================================================================== dessin

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.lisser(g);
        int w = getWidth();
        int h = getHeight();
        long n = maintenant();
        double t = n / 1000.0;
        GeometriePlateau geo = geometrie();

        g.setPaint(new RadialGradientPaint(new Point2D.Double(w / 2.0, h * 0.45), (float) Math.max(w, h) * 0.75f,
                new float[] {0f, 1f}, new Color[] {new Color(0x161C2B), Theme.FOND_PROFOND}));
        g.fillRect(0, 0, w, h);

        if (n < secousseJusqua) {
            double k = (secousseJusqua - n) / 400.0 * secousseForce;
            g.translate(Math.sin(n * 0.09) * k, Math.cos(n * 0.13) * k);
        }

        g.drawImage(fond(geo, w, h), 0, 0, null);
        dessinerZonesDangereuses(g, geo, t);
        dessinerSurbrillance(g, geo, t);
        dessinerPastilles(g, geo, t, n);
        dessinerEngins(g, geo, t, n);
        dessinerCombattants(g, geo, t, n);
        dessinerEffets(g, geo, n);
        dessinerConsigne(g, w, h);
        if (finDePartie >= 0 && n >= finDePartie) {
            dessinerFin(g, w, h, (n - finDePartie) / 600.0);
        }
        g.dispose();
    }

    /** Sol, murs, cadre et coordonnées : calculés une seule fois par taille de fenêtre. */
    private BufferedImage fond(GeometriePlateau geo, int w, int h) {
        String cle = w + "x" + h + "@" + System.identityHashCode(plateau);
        if (fond != null && cle.equals(cleFond)) {
            return fond;
        }
        BufferedImage image = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Theme.lisser(g);
        double s = geo.cote();
        RoundRectangle2D cadre = new RoundRectangle2D.Double(geo.origineX() - 8, geo.origineY() - 8,
                geo.largeur() + 16, geo.hauteur() + 16, 18, 18);
        for (int i = 6; i >= 1; i--) {
            g.setColor(Theme.alpha(Color.BLACK, 0.06));
            g.fill(new RoundRectangle2D.Double(cadre.getX() - i * 2, cadre.getY() - i * 2 + 6,
                    cadre.getWidth() + i * 4, cadre.getHeight() + i * 4, 24 + i * 2, 24 + i * 2));
        }
        g.setColor(Theme.JOINT);
        g.fill(cadre);
        g.setColor(Theme.BORDURE);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(cadre);
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            for (int c = 0; c < plateau.nombreColonnes(); c++) {
                if (plateau.estMur(new Position(l, c))) {
                    Dessins.mur(g, geo.x(c), geo.y(l), s);
                } else {
                    Dessins.sol(g, geo.x(c), geo.y(l), s, (l + c) % 2 == 1);
                }
            }
        }
        Font police = Theme.ui(Font.BOLD, (float) Math.clamp(s * 0.26, 9, 12));
        for (int c = 0; c < plateau.nombreColonnes(); c++) {
            Dessins.texteCentre(g, Position.libelleColonne(c), police, geo.cx(c), geo.origineY() - 17,
                    Theme.TEXTE_PALE);
        }
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            Dessins.texteCentre(g, String.valueOf(l + 1), police, geo.origineX() - 18, geo.cy(l), Theme.TEXTE_PALE);
        }
        g.dispose();
        fond = image;
        cleFond = cle;
        return image;
    }

    /** Les cases que soufflera une bombe au prochain tour : hachures rouges qui pulsent. */
    private void dessinerZonesDangereuses(Graphics2D g, GeometriePlateau geo, double t) {
        double s = geo.cote();
        double pulsation = 0.5 + 0.5 * Math.sin(t * 6);
        for (EtatEngin engin : plateau.engins()) {
            if (!engin.estBombe() || engin.toursRestants() > 1) {
                continue;
            }
            List<Position> zone = new ArrayList<>(engin.position().voisines8());
            zone.add(engin.position());
            for (Position p : zone) {
                if (plateau.estMur(p)) {
                    continue;
                }
                Rectangle2D c = new Rectangle2D.Double(geo.x(p.colonne()) + 2, geo.y(p.ligne()) + 2, s - 4, s - 4);
                g.setColor(Theme.alpha(Theme.DANGER, 0.10 + 0.08 * pulsation));
                g.fill(c);
                Graphics2D hachures = (Graphics2D) g.create();
                hachures.clip(c);
                hachures.setColor(Theme.alpha(Theme.DANGER, 0.16 + 0.1 * pulsation));
                hachures.setStroke(new BasicStroke((float) (s * 0.06)));
                for (double k = -s; k < s * 2; k += s * 0.25) {
                    hachures.draw(new Line2D.Double(c.getX() + k, c.getY(), c.getX() + k - s, c.getY() + s));
                }
                hachures.dispose();
            }
        }
    }

    private void dessinerSurbrillance(Graphics2D g, GeometriePlateau geo, double t) {
        double s = geo.cote();
        for (Position p : surbrillance) {
            RoundRectangle2D r = new RoundRectangle2D.Double(geo.x(p.colonne()) + 3, geo.y(p.ligne()) + 3, s - 6,
                    s - 6, s * 0.2, s * 0.2);
            boolean survolee = p.equals(survol);
            g.setColor(Theme.alpha(couleurSurbrillance, survolee ? 0.35 : 0.13 + 0.06 * Math.sin(t * 5)));
            g.fill(r);
            g.setColor(Theme.alpha(couleurSurbrillance, survolee ? 1 : 0.7));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[] {5, 4},
                    (float) (t * 12)));
            g.draw(r);
        }
        if (survol != null && !surbrillance.contains(survol) && !plateau.estMur(survol)) {
            g.setColor(Theme.alpha(Color.WHITE, 0.06));
            g.fill(new RoundRectangle2D.Double(geo.x(survol.colonne()) + 1, geo.y(survol.ligne()) + 1, s - 2, s - 2,
                    s * 0.18, s * 0.18));
        }
    }

    private void dessinerPastilles(Graphics2D g, GeometriePlateau geo, double t, long n) {
        pastillesFantomes.values().removeIf(jusqua -> n >= jusqua);
        Set<Position> pastilles = new HashSet<>(pastillesFantomes.keySet());
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            for (int c = 0; c < plateau.nombreColonnes(); c++) {
                Position p = new Position(l, c);
                if (plateau.aPastille(p)) {
                    pastilles.add(p);
                }
            }
        }
        for (Position p : pastilles) {
            Dessins.pastille(g, geo.cx(p.colonne()), geo.cy(p.ligne()), geo.cote(), t);
        }
    }

    private void dessinerEngins(Graphics2D g, GeometriePlateau geo, double t, long n) {
        enginsFantomes.values().removeIf(jusqua -> n >= jusqua);
        List<EtatEngin> engins = new ArrayList<>(plateau.engins());
        engins.addAll(enginsFantomes.keySet());
        for (EtatEngin e : engins) {
            double cx = geo.cx(e.position().colonne());
            double cy = geo.cy(e.position().ligne());
            Color proprietaire = Theme.couleurJoueur(e.identifiantProprietaire());
            if (e.estBombe()) {
                Dessins.bombe(g, cx, cy, geo.cote(), proprietaire, e.toursRestants(), e.estCache(), t);
            } else {
                Dessins.mine(g, cx, cy, geo.cote(), proprietaire, e.estCache(), t);
            }
        }
    }

    private void dessinerCombattants(Graphics2D g, GeometriePlateau geo, double t, long n) {
        double s = geo.cote();
        Optional<EtatCombattant> courant = plateau.combattantCourant();
        Integer moi = observateur();
        for (EtatCombattant c : plateau.combattants()) {
            int id = c.identifiant();
            Long mortA = mourants.get(id);
            if (!enJeu(c) && (mortA == null || n >= mortA)) {
                continue;
            }
            double ligne = c.position().ligne();
            double colonne = c.position().colonne();
            double saut = 0;
            Pas p = pas.get(id);
            if (p != null) {
                double progression = Math.clamp((n - p.debut()) / (double) DUREE_PAS_MS, 0, 1);
                if (progression >= 1) {
                    pas.remove(id);
                } else {
                    double e = Effet.ralenti(progression);
                    ligne = p.depart().ligne() + (p.arrivee().ligne() - p.depart().ligne()) * e;
                    colonne = p.depart().colonne() + (p.arrivee().colonne() - p.depart().colonne()) * e;
                    saut = Math.sin(Math.PI * progression) * s * 0.08;
                }
            }
            double cx = geo.cx(colonne);
            double cy = geo.cy(ligne);
            Color couleur = Theme.couleurJoueur(id);
            if (courant.map(a -> a.identifiant() == id).orElse(false)) {
                marqueActif(g, cx, cy, s, couleur, t);
            }
            double ratio = c.energie() / (double) Math.max(1, c.energieInitiale());
            Dessins.combattant(g, cx, cy - saut, s, couleur, c.type(), ratio, c.aBouclier(), t);
            boolean estMoi = moi != null && moi == id;
            etiquette(g, cx, cy, s, estMoi ? "VOUS" : c.nom(), couleur, estMoi);
        }
    }

    private static boolean enJeu(EtatCombattant c) {
        return c.estVivant() && c.energie() > 0;
    }

    /** Anneau tournant et chevron au-dessus du combattant dont c'est le tour. */
    private static void marqueActif(Graphics2D g, double cx, double cy, double s, Color couleur, double t) {
        double r = s * 0.49;
        Dessins.halo(g, cx, cy, s * 0.75, couleur, 0.22 + 0.08 * Math.sin(t * 4));
        g.setColor(Theme.alpha(couleur, 0.9));
        g.setStroke(new BasicStroke((float) Math.max(1.5, s * 0.035), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1, new float[] {(float) (s * 0.16), (float) (s * 0.1)}, (float) (t * s * 0.5)));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        double haut = cy - s * 0.62 + Math.sin(t * 5) * s * 0.04;
        Path2D chevron = new Path2D.Double();
        chevron.moveTo(cx - s * 0.1, haut - s * 0.08);
        chevron.lineTo(cx, haut + s * 0.03);
        chevron.lineTo(cx + s * 0.1, haut - s * 0.08);
        g.setStroke(new BasicStroke((float) Math.max(2, s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Color.WHITE);
        g.draw(chevron);
    }

    private static void etiquette(Graphics2D g, double cx, double cy, double s, String nom, Color couleur,
                                  boolean moi) {
        if (s < 34) {
            return;
        }
        Font police = Theme.ui(Font.BOLD, (float) Math.clamp(s * 0.16, 9, 12));
        g.setFont(police);
        double w = g.getFontMetrics().stringWidth(nom) + 10;
        double h = police.getSize2D() + 4;
        double y = cy + s * 0.5 - h * 0.35;
        RoundRectangle2D cadre = new RoundRectangle2D.Double(cx - w / 2, y - h / 2, w, h, h, h);
        g.setColor(moi ? couleur : Theme.alpha(Theme.FOND_PROFOND, 0.82));
        g.fill(cadre);
        g.setColor(Theme.alpha(couleur, 0.9));
        g.setStroke(new BasicStroke(1f));
        g.draw(cadre);
        Dessins.texteCentre(g, nom, police, cx, y, moi ? Theme.FOND_PROFOND : Theme.TEXTE);
    }

    private void dessinerEffets(Graphics2D g, GeometriePlateau geo, long n) {
        for (Iterator<Effet> it = effets.iterator(); it.hasNext();) {
            Effet e = it.next();
            if (e.estFini(n)) {
                it.remove();
            } else {
                e.dessiner(g, geo, n);
            }
        }
    }

    private void dessinerConsigne(Graphics2D g, int w, int h) {
        if (consigne == null || consigne.isBlank()) {
            return;
        }
        Font police = Theme.ui(Font.BOLD, 13f);
        g.setFont(police);
        double largeur = g.getFontMetrics().stringWidth(consigne) + 28;
        RoundRectangle2D cadre = new RoundRectangle2D.Double((w - largeur) / 2, h - 40, largeur, 28, 28, 28);
        g.setColor(Theme.alpha(Theme.FOND_PROFOND, 0.85));
        g.fill(cadre);
        g.setColor(Theme.alpha(couleurSurbrillance, 0.8));
        g.draw(cadre);
        Dessins.texteCentre(g, consigne, police, w / 2.0, h - 26, Theme.TEXTE);
    }

    /** Écran de fin : voile sombre, trophée et nom du vainqueur dans sa couleur. */
    private void dessinerFin(Graphics2D g, int w, int h, double p) {
        double a = Math.clamp(p, 0, 1);
        g.setComposite(AlphaComposite.SrcOver.derive((float) a));
        g.setColor(Theme.alpha(Theme.FOND_PROFOND, 0.72));
        g.fillRect(-20, -20, w + 40, h + 40);
        Optional<EtatCombattant> vainqueur = plateau.vainqueur();
        Color couleur = vainqueur.map(v -> Theme.couleurJoueur(v.identifiant())).orElse(Theme.TEXTE_DISCRET);
        double cy = h / 2.0 - 20 - (1 - Effet.ralenti(a)) * 30;
        Dessins.halo(g, w / 2.0, cy - 40, 160, couleur, 0.35);
        new Icone(Icone.Dessin.TROPHEE, 64, couleur).paintIcon(this, g, w / 2 - 32, (int) cy - 110);
        String titre = vainqueur.isPresent() ? "VICTOIRE" : "MATCH NUL";
        Dessins.texteCentre(g, titre, Theme.titre(46f), w / 2.0, cy + 2, Theme.alpha(Color.BLACK, 0.5));
        Dessins.texteCentre(g, titre, Theme.titre(46f), w / 2.0, cy, Color.WHITE);
        String sousTitre = vainqueur.map(v -> v.nom() + " · " + v.type() + " · " + v.energie() + " PE restants")
                .orElse("Aucun vainqueur");
        Dessins.texteCentre(g, sousTitre, Theme.ui(Font.BOLD, 18f), w / 2.0, cy + 48, couleur);
        Dessins.texteCentre(g, "Tour " + plateau.numeroTour(), Theme.ui(14f), w / 2.0, cy + 76,
                Theme.TEXTE_DISCRET);
    }

    // ================================================================== infobulles

    @Override
    public String getToolTipText(MouseEvent e) {
        return geometrie().caseEn(e.getX(), e.getY()).map(this::infobulle).orElse(null);
    }

    /**
     * Le texte de l'infobulle d'une case : combattant, engin, pastille ou mur.
     *
     * @param p la case
     * @return le texte HTML
     */
    String infobulle(Position p) {
        StringBuilder texte = new StringBuilder("<html><b>").append(p.libelle()).append("</b>");
        plateau.combattantEn(p).ifPresent(c -> texte.append("<br><span style='color:")
                .append(Theme.hexa(Theme.couleurJoueur(c.identifiant()))).append("'><b>").append(c.nom())
                .append("</b></span> · ").append(c.type())
                .append("<br>Énergie : ").append(c.energie()).append(" / ").append(c.energieInitiale())
                .append("<br>Mines ").append(c.mines()).append(" · Bombes ").append(c.bombes())
                .append(" · Tirs ").append(c.tirs())
                .append(c.portee() > 0 ? " (portée " + c.portee() + ")" : "")
                .append(c.armure() > 0 ? "<br>Armure : " + c.armure() + " %" : "")
                .append(c.aBouclier() ? "<br><b>Bouclier levé</b>" : ""));
        for (EtatEngin engin : plateau.engins()) {
            if (engin.position().equals(p)) {
                String poseur = plateau.combattants().stream()
                        .filter(c -> c.identifiant() == engin.identifiantProprietaire())
                        .map(EtatCombattant::nom).findFirst().orElse("?");
                texte.append("<br>").append(engin.estBombe()
                        ? "Bombe (explose dans " + engin.toursRestants() + " tour(s))" : "Mine")
                        .append(" de ").append(poseur).append(engin.estCache() ? " · cachée" : " · visible");
            }
        }
        if (plateau.aPastille(p)) {
            texte.append("<br>Pastille d'énergie");
        }
        if (plateau.estMur(p)) {
            texte.append("<br>Mur");
        }
        return texte.append("</html>").toString();
    }
}
