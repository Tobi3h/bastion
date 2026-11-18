package bastion.vue;

import bastion.controleur.ControleurPartie;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Fenêtre principale (US15) : le plateau, une barre d'état et le bouton « Suivant ».
 *
 * <p>Le bouton appelle le {@link ControleurPartie}. La fenêtre ne se redessine pas à la main : elle
 * écoute la partie (Observer) et met à jour le texte, le bouton et le dessin à chaque événement.
 */
public final class FenetrePrincipale extends JFrame implements EcouteurPartie {

    private static final long serialVersionUID = 1L;

    private final transient Plateau plateau;
    private final PanneauPlateau panneau;
    private final JLabel etat = new JLabel("", SwingConstants.CENTER);
    private final JButton boutonSuivant = new JButton("Suivant");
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
        this.plateau = Objects.requireNonNull(plateau, "Le plateau ne peut pas être nul");
        Objects.requireNonNull(controleur, "Le contrôleur ne peut pas être nul");
        this.panneau = new PanneauPlateau(plateau);

        boutonSuivant.addActionListener(e -> controleur.suivant());
        JPanel commandes = new JPanel();
        commandes.add(boutonSuivant);
        bas.add(etat);
        bas.add(commandes);

        add(panneau, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        panneau.connecter();
        plateau.ajouterEcouteur(this);
        rafraichir();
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
    public void evenementSurvenu(Evenement evenement) {
        rafraichir();
    }

    private void rafraichir() {
        etat.setText(ResumePartie.decrire(plateau));
        boutonSuivant.setEnabled(!plateau.estTerminee());
    }

    @Override
    public void dispose() {
        panneau.deconnecter();
        plateau.retirerEcouteur(this);
        super.dispose();
    }
}
