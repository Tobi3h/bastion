package bastion.vue.panneaux;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.RecitEvenement;
import bastion.modele.evenement.TourCommence;
import bastion.modele.plateau.Plateau;
import bastion.vue.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;

/** Journal de combat : la liste défilante des événements, racontés en français. */
public final class JournalCombat extends JScrollPane implements EcouteurPartie {

    private static final int LIGNES_MAX = 400;

    /**
     * Une ligne du journal.
     *
     * @param texte       le texte
     * @param identifiant le combattant concerné (0 si aucun)
     * @param separateur  vrai pour un séparateur de tour
     * @param marquant    vrai pour un événement marquant (élimination, fin de partie)
     */
    record Ligne(String texte, int identifiant, boolean separateur, boolean marquant) {
    }

    private final DefaultListModel<Ligne> lignes = new DefaultListModel<>();
    private final JList<Ligne> liste = new JList<>(lignes);
    private transient Plateau plateau;

    /** Crée un journal vide. */
    public JournalCombat() {
        setViewportView(liste);
        setBorder(BorderFactory.createEmptyBorder());
        getViewport().setBackground(Theme.PANNEAU);
        liste.setBackground(Theme.PANNEAU);
        liste.setFocusable(false);
        liste.setCellRenderer(new Rendu());
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
    }

    /**
     * Observe une nouvelle partie (le journal est vidé).
     *
     * @param nouveau la partie
     */
    public void observer(Plateau nouveau) {
        if (plateau != null) {
            plateau.retirerEcouteur(this);
        }
        plateau = nouveau;
        plateau.ajouterEcouteur(this);
        lignes.clear();
    }

    /**
     * Le nombre de lignes du journal.
     *
     * @return le nombre de lignes
     */
    public int nombreLignes() {
        return lignes.size();
    }

    /**
     * Le texte d'une ligne.
     *
     * @param index le rang de la ligne
     * @return son texte
     */
    public String ligne(int index) {
        return lignes.get(index).texte();
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        RecitEvenement.decrire(evenement).ifPresent(texte -> {
            int id = RecitEvenement.acteur(evenement).map(EtatCombattant::identifiant).orElse(0);
            boolean separateur = evenement instanceof TourCommence || evenement instanceof PartieCommencee;
            boolean marquant = evenement instanceof CombattantElimine || evenement instanceof PartieTerminee;
            lignes.addElement(new Ligne(texte, id, separateur, marquant));
            if (lignes.size() > LIGNES_MAX) {
                lignes.removeRange(0, lignes.size() - LIGNES_MAX - 1);
            }
            liste.ensureIndexIsVisible(lignes.size() - 1);
        });
    }

    /** Le dessin d'une ligne : pastille de la couleur du combattant, puis le texte. */
    private static final class Rendu extends JLabel implements ListCellRenderer<Ligne> {
        private transient Ligne ligne;

        Rendu() {
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Ligne> l, Ligne valeur, int index,
                                                      boolean choisie, boolean focus) {
            ligne = valeur;
            setText(valeur.texte());
            if (valeur.separateur()) {
                setFont(Theme.ui(Font.BOLD, 11f));
                setForeground(Theme.TEXTE_DISCRET);
                setBorder(BorderFactory.createEmptyBorder(10, 2, 4, 2));
                setHorizontalAlignment(CENTER);
            } else {
                setFont(valeur.marquant() ? Theme.ui(Font.BOLD, 12.5f) : Theme.ui(12.5f));
                boolean colore = valeur.marquant() && valeur.identifiant() > 0;
                setForeground(colore ? Theme.couleurJoueur(valeur.identifiant()) : Theme.TEXTE);
                setBorder(BorderFactory.createEmptyBorder(3, 20, 3, 4));
                setHorizontalAlignment(LEFT);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.lisser(g);
            if (ligne.separateur()) {
                g.setColor(Theme.BORDURE);
                int milieu = getHeight() / 2 + 3;
                g.drawLine(4, milieu, getWidth() / 2 - 50, milieu);
                g.drawLine(getWidth() / 2 + 50, milieu, getWidth() - 4, milieu);
            } else if (ligne.identifiant() > 0) {
                Color c = Theme.couleurJoueur(ligne.identifiant());
                g.setColor(c);
                g.fill(new Ellipse2D.Double(6, getHeight() / 2.0 - 3.5, 7, 7));
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }
}
