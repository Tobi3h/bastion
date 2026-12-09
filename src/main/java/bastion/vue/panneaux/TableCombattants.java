package bastion.vue.panneaux;

import bastion.modele.combattant.EtatCombattant;
import bastion.vue.Icone;
import bastion.vue.Theme;
import bastion.vue.plateau.Dessins;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableCellRenderer;

/** Table des combattants, aux cellules dessinées sur mesure : jetons, jauges, munitions, statut. */
public final class TableCombattants extends JTable {

    private static final int[] LARGEURS = {178, 78, 106, 64};

    private final transient ModeleTableauCombattants modele;

    /**
     * Crée la table.
     *
     * @param modele le modèle (adaptateur de la partie)
     */
    public TableCombattants(ModeleTableauCombattants modele) {
        super(modele);
        this.modele = modele;
        setRowHeight(48);
        setFillsViewportHeight(true);
        setShowGrid(false);
        setFocusable(false);
        setRowSelectionAllowed(false);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setResizingAllowed(false);
        for (int i = 0; i < LARGEURS.length; i++) {
            getColumnModel().getColumn(i).setPreferredWidth(LARGEURS[i]);
        }
        setDefaultRenderer(EtatCombattant.class, new Rendu());
    }

    /** Un seul rendu, qui dessine la cellule selon sa colonne. */
    private final class Rendu extends JComponent implements TableCellRenderer {
        private transient EtatCombattant combattant;
        private ModeleTableauCombattants.Colonne colonne;
        private boolean joue;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean choisie,
                                                       boolean focus, int ligne, int col) {
            combattant = (EtatCombattant) valeur;
            colonne = ModeleTableauCombattants.Colonne.values()[col];
            joue = modele.plateau() != null && modele.plateau().combattantCourant()
                    .map(c -> c.identifiant() == combattant.identifiant()).orElse(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.lisser(g);
            int w = getWidth();
            int h = getHeight();
            Color couleur = Theme.couleurJoueur(combattant.identifiant());
            g.setColor(joue ? Theme.melange(Theme.PANNEAU, couleur, 0.12) : Theme.PANNEAU);
            g.fillRect(0, 0, w, h);
            g.setColor(Theme.BORDURE);
            g.drawLine(0, h - 1, w, h - 1);
            if (!enJeu()) {
                g.setComposite(AlphaComposite.SrcOver.derive(0.4f));
            }
            switch (colonne) {
                case COMBATTANT -> dessinerIdentite(g, h, couleur);
                case ENERGIE -> dessinerEnergie(g, w, h);
                case ARSENAL -> dessinerArsenal(g, h);
                case ETAT -> dessinerEtat(g, h, couleur);
                default -> throw new IllegalStateException("colonne inconnue : " + colonne);
            }
            g.dispose();
        }

        private boolean enJeu() {
            return combattant.estVivant() && combattant.energie() > 0;
        }

        private void dessinerIdentite(Graphics2D g, int h, Color couleur) {
            if (joue) {
                g.setColor(couleur);
                g.fill(new RoundRectangle2D.Double(0, 8, 3, h - 16, 3, 3));
            }
            Dessins.jeton(g, 26, h / 2.0, 14, couleur, combattant.type());
            g.setFont(Theme.ui(Font.BOLD, 13f));
            g.setColor(Theme.TEXTE);
            g.drawString(combattant.nom(), 48, h / 2 - 2);
            g.setFont(Theme.ui(10.5f));
            g.setColor(Theme.TEXTE_DISCRET);
            g.drawString(combattant.type() + " · " + modele.pilote(combattant.identifiant()), 48, h / 2 + 13);
        }

        private void dessinerEnergie(Graphics2D g, int w, int h) {
            JaugeEnergie.dessiner(g, 4, h / 2.0 + 3, w - 14, 6, combattant.energie(), combattant.energieInitiale());
            g.setFont(Theme.titre(12f));
            g.setColor(Theme.TEXTE);
            g.drawString(String.valueOf(Math.max(0, combattant.energie())), 4, h / 2 - 4);
            g.setFont(Theme.ui(10f));
            g.setColor(Theme.TEXTE_PALE);
            g.drawString("/ " + combattant.energieInitiale(), 40, h / 2 - 4);
        }

        private void dessinerArsenal(Graphics2D g, int h) {
            int[] nombres = {combattant.mines(), combattant.bombes(), combattant.tirs()};
            Icone.Dessin[] dessins = {Icone.Dessin.MINE, Icone.Dessin.BOMBE, Icone.Dessin.TIR_H};
            int x = 2;
            for (int i = 0; i < nombres.length; i++) {
                boolean reste = nombres[i] > 0;
                new Icone(dessins[i], 14, reste ? Theme.TEXTE_DISCRET : Theme.TEXTE_PALE)
                        .paintIcon(null, g, x, h / 2 - 7);
                g.setFont(Theme.ui(Font.BOLD, 12f));
                g.setColor(reste ? Theme.TEXTE : Theme.TEXTE_PALE);
                g.drawString(String.valueOf(nombres[i]), x + 17, h / 2 + 5);
                x += 33;
            }
        }

        private void dessinerEtat(Graphics2D g, int h, Color couleur) {
            String texte;
            Color c;
            if (!enJeu()) {
                texte = "K.O.";
                c = Theme.DANGER;
            } else if (joue) {
                texte = "JOUE";
                c = couleur;
            } else if (combattant.aBouclier()) {
                texte = "BOUCLIER";
                c = Theme.CYAN;
            } else {
                texte = "PRÊT";
                c = Theme.TEXTE_PALE;
            }
            Font police = Theme.ui(Font.BOLD, 9.5f);
            g.setFont(police);
            int tw = g.getFontMetrics().stringWidth(texte) + 12;
            RoundRectangle2D puce = new RoundRectangle2D.Double(2, h / 2.0 - 10, tw, 20, 20, 20);
            g.setColor(Theme.alpha(c, 0.16));
            g.fill(puce);
            g.setColor(Theme.alpha(c, 0.8));
            g.setStroke(new BasicStroke(1f));
            g.draw(puce);
            Dessins.texteCentre(g, texte, police, 2 + tw / 2.0, h / 2.0, c);
        }
    }
}
