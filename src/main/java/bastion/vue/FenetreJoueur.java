package bastion.vue;

import bastion.modele.action.Action;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.vue.panneaux.EnTeteJoueur;
import bastion.vue.panneaux.PaveActions;
import bastion.vue.plateau.PanneauPlateau;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * La fenêtre d'un joueur : elle ne montre que ce que son combattant peut voir, car elle observe le
 * proxy de ce joueur et non la partie complète. Pour un joueur humain, elle contient aussi ses
 * commandes.
 */
public final class FenetreJoueur extends JFrame {

    private final PanneauPlateau panneau;
    private final EnTeteJoueur enTete;
    private final PaveActions pave;
    private final int identifiant;

    /**
     * Crée la fenêtre.
     *
     * @param vue    le plateau vu par le joueur (son proxy)
     * @param pilote le libellé de son pilote
     * @param humain reçoit les actions du joueur s'il est humain, {@code null} pour un robot
     */
    public FenetreJoueur(ProxyPlateauJoueur vue, String pilote, Consumer<Action> humain) {
        super(nom(vue) + " — vue joueur");
        this.identifiant = vue.identifiantJoueur();
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        setIconImages(IconeApplication.images());
        getRootPane().putClientProperty("JRootPane.titleBarBackground", Theme.FOND);
        panneau = new PanneauPlateau(vue);
        panneau.setPreferredSize(humain != null ? new Dimension(640, 470) : new Dimension(520, 380));
        enTete = new EnTeteJoueur(vue, identifiant, pilote);
        pave = humain != null ? new PaveActions(vue, identifiant, panneau, humain) : null;

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.FOND);
        racine.add(enTete, BorderLayout.NORTH);
        racine.add(panneau, BorderLayout.CENTER);
        if (pave != null) {
            racine.add(pave, BorderLayout.SOUTH);
        }
        setContentPane(racine);
        pack();
    }

    private static String nom(ProxyPlateauJoueur vue) {
        return vue.combattants().stream().filter(c -> c.identifiant() == vue.identifiantJoueur())
                .map(c -> c.nom()).findFirst().orElse("?");
    }

    /**
     * L'identifiant du combattant de cette fenêtre.
     *
     * @return l'identifiant
     */
    public int identifiant() {
        return identifiant;
    }

    /**
     * Indique si un humain joue depuis cette fenêtre.
     *
     * @return vrai si la fenêtre a des commandes
     */
    public boolean estHumaine() {
        return pave != null;
    }

    /**
     * Le plateau graphique de la fenêtre.
     *
     * @return le plateau
     */
    public PanneauPlateau panneau() {
        return panneau;
    }

    /** Ferme la fenêtre et cesse d'observer la partie. */
    public void fermer() {
        panneau.detacher();
        enTete.detacher();
        if (pave != null) {
            pave.detacher();
        }
        dispose();
    }
}
