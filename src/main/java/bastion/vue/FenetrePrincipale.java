package bastion.vue;

import bastion.controleur.ControleurPartie;
import bastion.modele.plateau.Plateau;
import bastion.vue.animation.SuiviPartie;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.Objects;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/**
 * Fenêtre principale (US15, US27) : bandeau d'état, plateau animé, cartes des combattants, journal
 * et bouton « Suivant ».
 *
 * <p>Le bouton appelle le {@link ControleurPartie}. La fenêtre ne se redessine pas à la main : tous ses
 * composants écoutent la partie (Observer) à travers un {@link SuiviPartie}.
 */
public final class FenetrePrincipale extends JFrame {

    private static final int LARGEUR_TABLEAU = 440;
    /** Lignes du JTable visibles sans faire défiler. */
    private static final int LIGNES_VISIBLES = 6;

    private static final long serialVersionUID = 1L;

    private final transient SuiviPartie suivi;
    private final PanneauPlateau panneau;
    private final BoutonBastion boutonSuivant = BoutonBastion.principal("Suivant");
    private final JPanel bas = new JPanel(new GridLayout(0, 1));
    private final JPanel commandes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));

    /**
     * Construit la fenêtre (sans l'afficher).
     *
     * @param plateau    la partie à montrer
     * @param controleur le contrôleur appelé par le bouton « Suivant »
     * @throws NullPointerException si un argument est nul
     */
    public FenetrePrincipale(Plateau plateau, ControleurPartie controleur) {
        super("Bastion");
        Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        Objects.requireNonNull(controleur, "Le contrôleur ne peut pas être nul");
        this.suivi = new SuiviPartie(plateau);
        this.panneau = new PanneauPlateau(plateau, suivi);

        boutonSuivant.addActionListener(e -> controleur.suivant());
        boutonSuivant.setEnabled(!plateau.estTerminee());
        suivi.abonner((evenement, effets) -> boutonSuivant.setEnabled(!plateau.estTerminee()));

        commandes.setOpaque(false);
        commandes.add(boutonSuivant);
        bas.setOpaque(false);
        bas.add(commandes);

        JPanel lateral = new JPanel(new BorderLayout(0, 10));
        lateral.setOpaque(false);
        lateral.add(TableauCombattants.defilant(suivi), BorderLayout.NORTH);
        lateral.add(new JournalEvenements(suivi), BorderLayout.CENTER);
        // Adapter (US16) : le JTable de Swing lit le plateau à travers ModeleTableauCombattants
        lateral.add(tableauAdapte(plateau), BorderLayout.SOUTH);

        JPanel centre = new JPanel(new BorderLayout(14, 0));
        centre.setOpaque(false);
        centre.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        centre.add(panneau, BorderLayout.CENTER);
        centre.add(lateral, BorderLayout.EAST);

        getContentPane().setBackground(Theme.FOND);
        add(new BandeauEtat(plateau, suivi, "Vue de l'arbitre : tout est visible"), BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        suivi.connecter();
        pack();
    }

    /**
     * Ajoute un bouton à côté de « Suivant » (par exemple « Nouvelle partie »).
     *
     * @param bouton le bouton
     */
    public void ajouterCommande(AbstractButton bouton) {
        commandes.add(bouton);
        revalidate();
        pack();
    }

    /**
     * Ajoute le bouton « Vues des joueurs », qui ouvre ou ferme d'un coup les fenêtres des joueurs.
     * Elles restent fermées au départ : l'utilisateur ne voit d'abord que la partie complète.
     *
     * @param fenetres les fenêtres des joueurs
     * @return le bouton ajouté
     */
    public AbstractButton proposerVuesJoueurs(List<? extends Window> fenetres) {
        List<Window> vues = List.copyOf(fenetres);
        for (Window vue : vues) {
            if (vue instanceof JFrame cadre) {          // la croix cache la vue : le bouton pourra la rouvrir
                cadre.setDefaultCloseOperation(HIDE_ON_CLOSE);
            }
        }
        BoutonBastion bouton = new BoutonBastion("Vues des joueurs", Theme.ACCENT);
        bouton.addActionListener(e -> {
            boolean ouvrir = vues.stream().noneMatch(Window::isVisible);
            vues.forEach(v -> v.setVisible(ouvrir));
            bouton.setText(ouvrir ? "Masquer les vues" : "Vues des joueurs");
            toFront();
        });
        commandes.add(bouton);
        revalidate();
        pack();
        return bouton;
    }

    /**
     * Ajoute un composant (par exemple la barre du mode automatique, US22) sous le bouton « Suivant ».
     *
     * @param composant le composant à ajouter
     */
    public void ajouterEnBas(JComponent composant) {
        bas.add(composant);
        revalidate();
        pack();
    }

    @Override
    public void dispose() {
        suivi.deconnecter();
        super.dispose();
    }

    /** Le JTable de l'Adapter, à la hauteur de ses lignes et aux couleurs du thème. */
    private static JScrollPane tableauAdapte(Plateau plateau) {
        JScrollPane defilement = ModeleTableauCombattants.creerVueTable(plateau);
        JTable table = (JTable) defilement.getViewport().getView();
        table.setPreferredScrollableViewportSize(
                new Dimension(LARGEUR_TABLEAU, table.getRowHeight() * Math.min(table.getRowCount(), LIGNES_VISIBLES)));
        table.setBackground(Theme.CARTE);
        table.setForeground(Theme.TEXTE);
        table.setGridColor(Theme.BORDURE);
        table.getTableHeader().setBackground(Theme.FOND_PLATEAU);
        table.getTableHeader().setForeground(Theme.TEXTE_DISCRET);
        defilement.getViewport().setBackground(Theme.CARTE);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        return defilement;
    }
}
