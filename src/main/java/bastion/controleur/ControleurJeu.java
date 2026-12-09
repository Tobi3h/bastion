package bastion.controleur;

import bastion.config.ConfigurationJeu;
import bastion.config.JoueurConfigure;
import bastion.match.Match;
import bastion.modele.action.Action;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.plateau.Plateau;
import bastion.vue.FenetreJoueur;
import bastion.vue.FenetrePrincipale;
import bastion.vue.dialogues.DialogueParametres;
import bastion.vue.panneaux.BarreCommandes;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiFunction;
import javax.swing.AbstractAction;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Le contrôleur de l'interface graphique (le « C » de MVC).
 *
 * <p>Il traduit les gestes de l'utilisateur (boutons, clavier, lecture automatique) en appels au
 * {@link Match}, et crée ou remplace les fenêtres à chaque nouvelle partie. Les vues, elles, se mettent
 * à jour seules en observant la partie.
 */
public final class ControleurJeu {

    /** Délai entre deux coups automatiques au plus lent, en millisecondes. */
    static final int DELAI_LENT_MS = 1400;
    /** Délai entre deux coups automatiques au plus rapide, en millisecondes. */
    static final int DELAI_RAPIDE_MS = 120;

    private final FenetrePrincipale principale = new FenetrePrincipale();
    private final List<FenetreJoueur> fenetresJoueurs = new ArrayList<>();
    private final BiFunction<ConfigurationJeu, Long, Match> fabrique;
    private final Timer minuteur;
    private final Random hasard = new Random();
    private ConfigurationJeu configuration;
    private Match match;

    /**
     * Crée le contrôleur et sa fenêtre principale (encore cachée).
     *
     * @param fabrique crée un match démarré à partir d'une configuration et d'une graine
     */
    public ControleurJeu(BiFunction<ConfigurationJeu, Long, Match> fabrique) {
        this.fabrique = Objects.requireNonNull(fabrique, "fabrique");
        BarreCommandes barre = principale.commandes();
        minuteur = new Timer(delai(), e -> tic());
        barre.suivant().addActionListener(e -> suivant());
        barre.tour().addActionListener(e -> jouerLeTour());
        barre.auto().addActionListener(e -> fixerAuto(barre.auto().isSelected()));
        barre.vitesse().addChangeListener(e -> minuteur.setDelay(delai()));
        barre.vuesJoueurs().addActionListener(e -> afficherVuesJoueurs(barre.vuesJoueurs().isSelected()));
        barre.rejouer().addActionListener(e -> demarrer(configuration, null));
        barre.parametres().addActionListener(e -> ouvrirParametres());
        principale.bandeau().pointDeVue().addActionListener(e -> changerPointDeVue());
        raccourci("SPACE", this::suivant);
        raccourci("ENTER", this::jouerLeTour);
        raccourci("ctrl SPACE", () -> barre.auto().doClick());
    }

    /**
     * Ouvre les fenêtres et lance une première partie.
     *
     * @param config la configuration de départ
     * @param graine la graine de la première partie
     */
    public void lancer(ConfigurationJeu config, long graine) {
        demarrer(config, graine);
        principale.setVisible(true);
        principale.commandes().vuesJoueurs().setSelected(true);
        afficherVuesJoueurs(true);
        principale.toFront();
    }

    // ================================================================== cycle de vie d'une partie

    /**
     * Commence une nouvelle partie : les anciennes fenêtres de joueurs sont fermées.
     *
     * @param config la configuration
     * @param graine la graine imposée, ou {@code null} pour celle de la configuration (ou une nouvelle)
     */
    void demarrer(ConfigurationJeu config, Long graine) {
        fixerAuto(false);
        long graineDeLaPartie = graine != null ? graine : config.getGraine().orElse(hasard.nextLong());
        Match nouveau;
        try {
            nouveau = fabrique.apply(config, graineDeLaPartie);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(principale, "Impossible de créer la partie : " + e.getMessage(),
                    "Bastion", JOptionPane.ERROR_MESSAGE);
            return;
        }
        fenetresJoueurs.forEach(FenetreJoueur::fermer);
        fenetresJoueurs.clear();
        configuration = config;
        match = nouveau;
        Plateau plateau = match.plateau();
        principale.observer(plateau, this::libellePilote);
        plateau.ajouterEcouteur(this::evenement);
        remplirPointsDeVue();
        for (EtatCombattant c : plateau.combattants()) {
            boolean humain = estHumain(c.identifiant());
            fenetresJoueurs.add(new FenetreJoueur(match.vueDe(c.identifiant()), libellePilote(c.identifiant()),
                    humain ? this::jouerHumain : null));
        }
        disposerFenetres();
        boolean avecHumains = fenetresJoueurs.stream().anyMatch(FenetreJoueur::estHumaine);
        if (avecHumains) {
            // les robots jouent seuls ; la partie attend chaque humain dans sa fenêtre
            principale.commandes().vuesJoueurs().setSelected(true);
            afficherVuesJoueurs(true);
            fixerAuto(true);
        } else {
            afficherVuesJoueurs(principale.commandes().vuesJoueurs().isSelected());
        }
        rafraichirCommandes();
    }

    private boolean estHumain(int identifiant) {
        return JoueurConfigure.HUMAIN.equals(joueur(identifiant).pilote());
    }

    private JoueurConfigure joueur(int identifiant) {
        List<JoueurConfigure> joueurs = configuration.getJoueurs();
        return joueurs.get(Math.floorMod(identifiant - 1, joueurs.size()));
    }

    private String libellePilote(int identifiant) {
        return joueur(identifiant).libellePilote();
    }

    private void ouvrirParametres() {
        boolean etaitAuto = minuteur.isRunning();
        fixerAuto(false);
        Optional<ConfigurationJeu> choix = new DialogueParametres(principale, configuration).demander();
        if (choix.isPresent()) {
            demarrer(choix.get(), null);
        } else if (etaitAuto) {
            fixerAuto(true);
        }
    }

    // ================================================================== commandes

    /** Fait jouer le combattant courant ; si c'est un humain, montre sa fenêtre. */
    void suivant() {
        if (match.estTerminee()) {
            return;
        }
        if (match.attendUnHumain()) {
            montrerHumain();
            return;
        }
        match.etape();
        rafraichirCommandes();
    }

    /** Joue jusqu'à la fin du tour en cours (ou jusqu'à un humain). */
    void jouerLeTour() {
        if (match.estTerminee()) {
            return;
        }
        if (match.attendUnHumain()) {
            montrerHumain();
            return;
        }
        match.jouerLeTour();
        rafraichirCommandes();
    }

    private void jouerHumain(Action action) {
        match.jouerHumain(action);
        rafraichirCommandes();
    }

    /** Un « tic » de la lecture automatique : un robot joue, un humain est attendu. */
    void tic() {
        if (match.estTerminee()) {
            fixerAuto(false);
            return;
        }
        if (!match.attendUnHumain()) {
            match.etape();
        }
        rafraichirCommandes();
    }

    private void fixerAuto(boolean enMarche) {
        principale.commandes().auto().setSelected(enMarche);
        if (enMarche) {
            minuteur.start();
        } else {
            minuteur.stop();
        }
        rafraichirCommandes();
    }

    /**
     * Le délai entre deux coups automatiques, d'après le curseur de vitesse.
     *
     * @return de {@link #DELAI_LENT_MS} (lent) à {@link #DELAI_RAPIDE_MS} (rapide)
     */
    int delai() {
        int vitesse = principale.commandes().vitesse().getValue();
        return (int) (DELAI_LENT_MS - vitesse / 100.0 * (DELAI_LENT_MS - DELAI_RAPIDE_MS));
    }

    private void changerPointDeVue() {
        int index = principale.bandeau().pointDeVue().getSelectedIndex();
        if (index < 0 || match == null || principale.panneau() == null) {
            return;
        }
        Plateau vue = index == 0 ? match.plateau()
                : match.vueDe(match.plateau().combattants().get(index - 1).identifiant());
        if (principale.panneau().plateau() != vue) {
            principale.panneau().observer(vue);
        }
    }

    private void remplirPointsDeVue() {
        JComboBox<String> liste = principale.bandeau().pointDeVue();
        liste.removeAllItems();
        liste.addItem("Arbitre — tout voir");
        match.plateau().combattants().forEach(c -> liste.addItem("Vue de " + c.nom()));
        liste.setSelectedIndex(0);
    }

    private void evenement(Evenement evenement) {
        if (evenement instanceof TourDuCombattant || evenement instanceof PartieTerminee) {
            rafraichirCommandes();
        }
    }

    /** Met à jour l'état des boutons et la consigne affichée sous le plateau. */
    private void rafraichirCommandes() {
        if (match == null) {
            return;
        }
        BarreCommandes barre = principale.commandes();
        boolean finie = match.estTerminee();
        boolean humain = match.attendUnHumain();
        barre.suivant().setEnabled(!finie && !humain);
        barre.tour().setEnabled(!finie && !humain);
        barre.auto().setEnabled(!finie);
        String consigne = null;
        if (humain) {
            String nom = match.plateau().combattantCourant().map(EtatCombattant::nom).orElse("?");
            consigne = "En attente de " + nom + " : jouez depuis sa fenêtre de joueur";
        }
        principale.panneau().fixerConsigne(consigne);
    }

    // ================================================================== fenêtres

    private void afficherVuesJoueurs(boolean visibles) {
        fenetresJoueurs.forEach(f -> f.setVisible(visibles));
        if (visibles) {
            principale.toFront();
        }
        if (match != null && match.attendUnHumain()) {
            montrerHumain();
        }
    }

    private void montrerHumain() {
        int id = match.plateau().combattantCourant().map(EtatCombattant::identifiant).orElse(-1);
        fenetresJoueurs.stream().filter(f -> f.identifiant() == id).findFirst().ifPresent(f -> {
            f.setVisible(true);
            f.toFront();
            f.requestFocus();
        });
    }

    /**
     * Range les fenêtres : la principale à gauche, les vues des joueurs en mosaïque à droite (ou en
     * cascade si l'écran est trop petit). Un joueur humain reçoit une grande fenêtre.
     */
    private void disposerFenetres() {
        Rectangle ecran = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (!principale.isVisible()) {
            int w = Math.min(ecran.width - 40, Math.max(1120, (int) (ecran.width * 0.58)));
            int h = Math.min(ecran.height - 40, Math.max(760, (int) (ecran.height * 0.85)));
            principale.setBounds(ecran.x + 20, ecran.y + 20, w, h);
        }
        int n = fenetresJoueurs.size();
        int nbColonnes = n <= 2 ? 1 : 2;
        int nbLignes = (n + nbColonnes - 1) / nbColonnes;
        int zoneX = principale.getX() + principale.getWidth() + 8;
        int zoneLargeur = ecran.x + ecran.width - zoneX;
        for (int i = 0; i < n; i++) {
            FenetreJoueur f = fenetresJoueurs.get(i);
            if (f.estHumaine()) {
                int hw = Math.min(760, ecran.width - 40);
                int hh = Math.min(860, ecran.height - 40);
                f.setBounds(ecran.x + ecran.width - hw - 20 - i * 30, ecran.y + 20 + i * 30, hw, hh);
            } else if (zoneLargeur >= 360 * nbColonnes) {
                int cw = zoneLargeur / nbColonnes;
                int ch = ecran.height / nbLignes;
                f.setBounds(zoneX + (i % nbColonnes) * cw, ecran.y + (i / nbColonnes) * ch, cw, ch);
            } else {
                f.setLocation(ecran.x + 60 + i * 36, ecran.y + 60 + i * 36);
            }
        }
    }

    private void raccourci(String touche, Runnable action) {
        JComponent racine = principale.getRootPane();
        racine.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(touche), touche);
        racine.getActionMap().put(touche, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    /**
     * La fenêtre principale.
     *
     * @return la fenêtre
     */
    public FenetrePrincipale principale() {
        return principale;
    }

    /**
     * Les fenêtres des joueurs de la partie en cours.
     *
     * @return une copie de la liste
     */
    public List<FenetreJoueur> fenetresJoueurs() {
        return List.copyOf(fenetresJoueurs);
    }

    /**
     * Le match en cours.
     *
     * @return le match, ou {@code null} avant la première partie
     */
    public Match match() {
        return match;
    }
}
