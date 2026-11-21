package bastion.vue;

import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.animation.SuiviPartie;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Fenêtre d'un joueur (US17) : le même dessin que la fenêtre principale, mais construit sur un
 * {@link ProxyPlateauJoueur}. Les mines des adversaires n'y apparaissent donc jamais, ni dans le
 * dessin, ni dans le journal.
 */
public final class FenetreJoueur extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient SuiviPartie suivi;
    private final PanneauPlateau panneau;
    private final JPanel bas = new JPanel(new BorderLayout());

    /**
     * Construit une fenêtre compacte (sans l'afficher).
     *
     * @param vueDuJoueur la partie vue par ce joueur
     * @param nomJoueur   le nom affiché dans le titre
     * @throws NullPointerException si un argument est nul
     */
    public FenetreJoueur(ProxyPlateauJoueur vueDuJoueur, String nomJoueur) {
        this(vueDuJoueur, nomJoueur, false);
    }

    /**
     * Construit la fenêtre (sans l'afficher).
     *
     * @param vueDuJoueur la partie vue par ce joueur
     * @param nomJoueur   le nom affiché dans le titre
     * @param detaillee   vrai pour ajouter les cartes des combattants et le journal sur le côté
     * @throws NullPointerException si un argument est nul
     */
    public FenetreJoueur(ProxyPlateauJoueur vueDuJoueur, String nomJoueur, boolean detaillee) {
        super("Bastion — vue de " + Objects.requireNonNull(nomJoueur, "Le nom ne peut pas être nul"));
        Objects.requireNonNull(vueDuJoueur, "La vue ne peut pas être nulle");
        this.suivi = new SuiviPartie(vueDuJoueur);
        this.panneau = new PanneauPlateau(vueDuJoueur, suivi);

        JPanel centre = new JPanel(new BorderLayout(14, 0));
        centre.setOpaque(false);
        centre.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        centre.add(panneau, BorderLayout.CENTER);
        if (detaillee) {
            JPanel lateral = new JPanel(new BorderLayout(0, 10));
            lateral.setOpaque(false);
            lateral.add(TableauCombattants.defilant(suivi), BorderLayout.NORTH);
            lateral.add(new JournalEvenements(suivi), BorderLayout.CENTER);
            centre.add(lateral, BorderLayout.EAST);
        }
        bas.setOpaque(false);

        getContentPane().setBackground(Theme.FOND);
        add(new BandeauEtat(vueDuJoueur, suivi, "Vue de " + nomJoueur),
                BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        suivi.connecter();
        pack();
    }

    /**
     * Le panneau de dessin (pour y brancher des clics ou une surbrillance, US24).
     *
     * @return le panneau
     */
    public PanneauPlateau panneau() {
        return panneau;
    }

    /**
     * Le suivi de cette fenêtre (pour y abonner d'autres composants).
     *
     * @return le suivi
     */
    public SuiviPartie suivi() {
        return suivi;
    }

    /**
     * Ajoute un composant sous le plateau (par exemple les commandes du joueur humain, US24).
     *
     * @param composant le composant à ajouter
     */
    public void ajouterEnBas(JComponent composant) {
        ajouterLigne(composant, BorderLayout.CENTER);
    }

    /**
     * Ajoute un bouton sous les commandes du joueur (par exemple « Nouvelle partie »).
     *
     * @param bouton le bouton
     */
    public void ajouterCommande(javax.swing.AbstractButton bouton) {
        ajouterLigne(bouton, BorderLayout.SOUTH);
    }

    private void ajouterLigne(JComponent composant, String position) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        ligne.setOpaque(false);
        ligne.add(composant);
        bas.add(ligne, position);
        revalidate();
        pack();
    }

    @Override
    public void dispose() {
        suivi.deconnecter();
        super.dispose();
    }
}
