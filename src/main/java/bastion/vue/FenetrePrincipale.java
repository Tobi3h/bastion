package bastion.vue;

import bastion.controleur.ControleurPartie;
import bastion.modele.plateau.Plateau;
import bastion.vue.animation.SuiviPartie;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Fenêtre principale (US15, US27) : bandeau d'état, plateau animé, cartes des combattants, journal
 * et bouton « Suivant ».
 *
 * <p>Le bouton appelle le {@link ControleurPartie}. La fenêtre ne se redessine pas à la main : tous ses
 * composants écoutent la partie (Observer) à travers un {@link SuiviPartie}.
 */
public final class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient SuiviPartie suivi;
    private final PanneauPlateau panneau;
    private final BoutonBastion boutonSuivant = new BoutonBastion("Suivant", Theme.ACCENT);
    private final JPanel bas = new JPanel(new GridLayout(0, 1));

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

        JPanel commandes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        commandes.setOpaque(false);
        commandes.add(boutonSuivant);
        bas.setOpaque(false);
        bas.add(commandes);

        JPanel lateral = new JPanel(new BorderLayout(0, 10));
        lateral.setOpaque(false);
        lateral.add(new TableauCombattants(suivi), BorderLayout.NORTH);
        lateral.add(new JournalEvenements(suivi), BorderLayout.CENTER);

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
}
