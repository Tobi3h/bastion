package bastion.vue;

import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.partie.ProxyPlateauJoueur;
import java.awt.BorderLayout;
import java.util.Objects;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Fenêtre d'un joueur (US17) : le même dessin que la fenêtre principale, mais construit sur un
 * {@link ProxyPlateauJoueur}. Les mines des adversaires n'y apparaissent donc jamais.
 */
public final class FenetreJoueur extends JFrame implements EcouteurPartie {

    private static final long serialVersionUID = 1L;

    private final transient ProxyPlateauJoueur vueDuJoueur;
    private final PanneauPlateau panneau;
    private final JLabel etat = new JLabel("", SwingConstants.CENTER);

    /**
     * Construit la fenêtre (sans l'afficher).
     *
     * @param vueDuJoueur la partie vue par ce joueur
     * @param nomJoueur   le nom affiché dans le titre
     * @throws NullPointerException si un argument est nul
     */
    public FenetreJoueur(ProxyPlateauJoueur vueDuJoueur, String nomJoueur) {
        super("Bastion — vue de " + Objects.requireNonNull(nomJoueur, "Le nom ne peut pas être nul"));
        this.vueDuJoueur = Objects.requireNonNull(vueDuJoueur, "La vue ne peut pas être nulle");
        this.panneau = new PanneauPlateau(vueDuJoueur);
        add(panneau, BorderLayout.CENTER);
        add(etat, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        panneau.connecter();
        vueDuJoueur.ajouterEcouteur(this);
        rafraichir();
        pack();
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        rafraichir();
    }

    private void rafraichir() {
        etat.setText(ResumePartie.decrire(vueDuJoueur));
    }

    @Override
    public void dispose() {
        panneau.deconnecter();
        vueDuJoueur.retirerEcouteur(this);
        super.dispose();
    }
}
