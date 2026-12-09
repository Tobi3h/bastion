package bastion.vue;

import bastion.modele.plateau.Plateau;
import bastion.vue.panneaux.BandeauSuperieur;
import bastion.vue.panneaux.BarreCommandes;
import bastion.vue.panneaux.Carte;
import bastion.vue.panneaux.JournalCombat;
import bastion.vue.panneaux.ModeleTableauCombattants;
import bastion.vue.panneaux.TableCombattants;
import bastion.vue.plateau.PanneauPlateau;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.IntFunction;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * La fenêtre principale : toute la partie (vue arbitre, engins cachés compris), la table des
 * combattants, le journal de combat et les commandes.
 *
 * <p>Elle ne contient aucune logique de jeu : le contrôleur s'abonne à ses boutons, et chaque panneau
 * se met à jour seul en observant la partie.
 */
public final class FenetrePrincipale extends JFrame {

    private final BandeauSuperieur bandeau = new BandeauSuperieur();
    private final transient ModeleTableauCombattants modeleTable = new ModeleTableauCombattants();
    private final JournalCombat journal = new JournalCombat();
    private final BarreCommandes commandes = new BarreCommandes();
    private PanneauPlateau panneau;

    /** Construit la fenêtre, vide tant qu'aucune partie n'y est liée. */
    public FenetrePrincipale() {
        super("Bastion — arène tactique");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(IconeApplication.images());
        getRootPane().putClientProperty("JRootPane.titleBarBackground", Theme.FOND);
        getRootPane().putClientProperty("JRootPane.titleBarForeground", Theme.TEXTE);
        setMinimumSize(new Dimension(1100, 700));
    }

    /**
     * Lie la fenêtre à une nouvelle partie.
     *
     * @param plateau  la partie, en vue complète
     * @param pilotes  le libellé du pilote de chaque combattant, par identifiant
     */
    public void observer(Plateau plateau, IntFunction<String> pilotes) {
        if (panneau == null) {
            panneau = new PanneauPlateau(plateau);
            disposer();
        } else {
            panneau.observer(plateau);
        }
        bandeau.observer(plateau);
        modeleTable.observer(plateau, pilotes);
        journal.observer(plateau);
    }

    private void disposer() {
        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.FOND);
        racine.add(bandeau, BorderLayout.NORTH);
        racine.add(panneau, BorderLayout.CENTER);
        racine.add(commandes, BorderLayout.SOUTH);

        JPanel cote = new JPanel(new GridBagLayout());
        cote.setBackground(Theme.FOND_PROFOND);
        cote.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 14));
        cote.setPreferredSize(new Dimension(440, 100));
        JScrollPane defilement = new JScrollPane(new TableCombattants(modeleTable));
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getViewport().setBackground(Theme.PANNEAU);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.gridy = 0;
        c.weighty = 0.45;
        cote.add(new Carte("Combattants", defilement), c);
        c.gridy = 1;
        c.weighty = 0.55;
        c.insets = new Insets(12, 0, 0, 0);
        cote.add(new Carte("Journal de combat", journal), c);
        racine.add(cote, BorderLayout.EAST);
        setContentPane(racine);
    }

    /**
     * Le bandeau supérieur (ordre du tour, point de vue).
     *
     * @return le bandeau
     */
    public BandeauSuperieur bandeau() {
        return bandeau;
    }

    /**
     * La barre de commandes.
     *
     * @return la barre
     */
    public BarreCommandes commandes() {
        return commandes;
    }

    /**
     * Le plateau graphique.
     *
     * @return le plateau, ou {@code null} avant la première partie
     */
    public PanneauPlateau panneau() {
        return panneau;
    }

    /**
     * Le journal de combat.
     *
     * @return le journal
     */
    public JournalCombat journal() {
        return journal;
    }

    /**
     * Le modèle de la table des combattants.
     *
     * @return le modèle
     */
    public ModeleTableauCombattants modeleTable() {
        return modeleTable;
    }
}
