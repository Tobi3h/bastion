package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;
import java.util.Optional;
import javax.swing.JPanel;

/**
 * Panneau qui dessine un {@link Plateau} : murs, pastilles, engins et combattants (US15).
 *
 * <p>Il ne connaît que l'interface en lecture seule {@link Plateau}. On peut donc lui donner la partie
 * réelle (vue de l'arbitre) ou un {@code ProxyPlateauJoueur} (vue d'un joueur, US17) : le dessin est
 * le même, seules les données changent. Il se redessine à chaque événement reçu (pattern Observer).
 */
public final class PanneauPlateau extends JPanel implements EcouteurPartie {

    private static final long serialVersionUID = 1L;
    private static final int TAILLE_CASE_PREFEREE = 44;
    private static final Color FOND = new Color(0xF4F1EA);
    private static final Color MUR = new Color(0x3A3F4B);
    private static final Color GRILLE = new Color(0xD9D4C7);
    private static final Color PASTILLE = new Color(0xE0A800);
    private static final Color BOMBE = new Color(0xC62828);
    private static final Color MINE = new Color(0x6A1B9A);
    private static final Color BOUCLIER = new Color(0x00ACC1);
    private static final Color COURANT = new Color(0x111111);
    private static final Color[] COULEURS_JOUEURS = {
        new Color(0x1E88E5), new Color(0x43A047), new Color(0xFB8C00), new Color(0xD81B60),
        new Color(0x00897B), new Color(0x8E24AA),
    };

    private final transient Plateau plateau;
    private boolean connecte;

    /**
     * Crée le panneau pour un plateau. Il faut ensuite appeler {@link #connecter()} pour qu'il se
     * redessine tout seul quand la partie change.
     *
     * @param plateau le plateau à dessiner
     * @throws NullPointerException si le plateau est nul
     */
    public PanneauPlateau(Plateau plateau) {
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        setBackground(FOND);
        setPreferredSize(new Dimension(plateau.nombreColonnes() * TAILLE_CASE_PREFEREE,
                plateau.nombreLignes() * TAILLE_CASE_PREFEREE));
    }

    /** S'abonne au plateau (sans effet si c'est déjà fait). */
    public void connecter() {
        if (!connecte) {
            plateau.ajouterEcouteur(this);
            connecte = true;
        }
    }

    /** Se désabonne du plateau (sans effet si ce n'est pas connecté). */
    public void deconnecter() {
        if (connecte) {
            plateau.retirerEcouteur(this);
            connecte = false;
        }
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            dessiner(g2);
        } finally {
            g2.dispose();
        }
    }

    private void dessiner(Graphics2D g2) {
        int lignes = plateau.nombreLignes();
        int colonnes = plateau.nombreColonnes();
        int cote = Math.max(1, Math.min(getWidth() / colonnes, getHeight() / lignes));
        int origineX = (getWidth() - cote * colonnes) / 2;
        int origineY = (getHeight() - cote * lignes) / 2;

        for (int l = 0; l < lignes; l++) {
            for (int c = 0; c < colonnes; c++) {
                Position p = new Position(l, c);
                int x = origineX + c * cote;
                int y = origineY + l * cote;
                dessinerCase(g2, p, x, y, cote);
            }
        }
        for (EtatEngin engin : plateau.engins()) {
            dessinerEngin(g2, engin, origineX, origineY, cote);
        }
        Optional<EtatCombattant> courant = plateau.combattantCourant();
        for (EtatCombattant combattant : plateau.combattants()) {
            if (combattant.estVivant()) {
                boolean aLaMain = courant.isPresent() && courant.get().identifiant() == combattant.identifiant();
                dessinerCombattant(g2, combattant, aLaMain, origineX, origineY, cote);
            }
        }
    }

    private void dessinerCase(Graphics2D g2, Position p, int x, int y, int cote) {
        if (plateau.estMur(p)) {
            g2.setColor(MUR);
            g2.fillRect(x, y, cote, cote);
            return;
        }
        g2.setColor(GRILLE);
        g2.drawRect(x, y, cote, cote);
        if (plateau.aPastille(p)) {
            int d = Math.max(3, cote / 5);
            g2.setColor(PASTILLE);
            g2.fillOval(x + (cote - d) / 2, y + (cote - d) / 2, d, d);
        }
    }

    private void dessinerEngin(Graphics2D g2, EtatEngin engin, int origineX, int origineY, int cote) {
        int x = origineX + engin.position().colonne() * cote;
        int y = origineY + engin.position().ligne() * cote;
        int marge = cote / 4;
        int d = cote - 2 * marge;
        if (engin.estBombe()) {
            g2.setColor(BOMBE);
            g2.fillOval(x + marge, y + marge, d, d);
        } else {
            g2.setColor(MINE);
            int[] xs = {x + cote / 2, x + cote - marge, x + cote / 2, x + marge};
            int[] ys = {y + marge, y + cote / 2, y + cote - marge, y + cote / 2};
            g2.fillPolygon(xs, ys, 4);
        }
    }

    private void dessinerCombattant(Graphics2D g2, EtatCombattant combattant, boolean aLaMain,
                                    int origineX, int origineY, int cote) {
        int x = origineX + combattant.position().colonne() * cote;
        int y = origineY + combattant.position().ligne() * cote;
        int marge = Math.max(2, cote / 8);
        int d = cote - 2 * marge;
        g2.setColor(COULEURS_JOUEURS[Math.floorMod(combattant.identifiant(), COULEURS_JOUEURS.length)]);
        g2.fillOval(x + marge, y + marge, d, d);
        if (combattant.aBouclier()) {
            g2.setColor(BOUCLIER);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x + marge - 2, y + marge - 2, d + 4, d + 4);
        }
        if (aLaMain) {
            g2.setColor(COURANT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(x + 1, y + 1, cote - 2, cote - 2);
        }
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, Math.max(9f, cote / 3f)));
        String lettre = combattant.nom().isEmpty() ? "?" : combattant.nom().substring(0, 1).toUpperCase();
        int largeur = g2.getFontMetrics().stringWidth(lettre);
        g2.drawString(lettre, x + (cote - largeur) / 2, y + cote / 2 + g2.getFontMetrics().getAscent() / 3);
        if (cote >= 30) {
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, Math.max(8f, cote / 4.5f)));
            g2.setColor(COURANT);
            g2.drawString(String.valueOf(combattant.energie()), x + 2, y + cote - 2);
        }
    }
}
