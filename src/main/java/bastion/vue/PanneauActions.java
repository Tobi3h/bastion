package bastion.vue;

import bastion.controleur.ControleurHumain;
import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Passer;
import bastion.modele.action.Deplacer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.vue.animation.SuiviPartie;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Commandes du joueur humain (US24) : boutons et clavier. Seules les actions légales sont actives.
 *
 * <p>Clavier : H tir horizontal, V tir vertical, M mine, B bombe, C engin caché ou visible, Espace
 * attendre, flèches pour choisir la case d'un engin (ou clic sur une case en surbrillance), Échap pour
 * annuler. Le déplacement (US06) n'existe pas encore dans le moteur : les flèches sans engin à poser
 * n'ont donc pas d'effet pour l'instant.
 */
public final class PanneauActions extends JPanel {

    private static final long serialVersionUID = 1L;

    private enum Mode { AUCUN, MINE, BOMBE }

    private final transient ControleurHumain controleur;
    private final PanneauPlateau panneau;
    private final BoutonBastion tirHorizontal = new BoutonBastion("Tir horizontal (H)", Theme.ACCENT);
    private final BoutonBastion tirVertical = new BoutonBastion("Tir vertical (V)", Theme.ACCENT);
    private final BoutonBastion mine = new BoutonBastion("Mine (M)", Theme.MINE);
    private final BoutonBastion bombe = new BoutonBastion("Bombe (B)", Theme.BOMBE);
    private final BoutonBastion visibilite = new BoutonBastion("Engin : caché (C)", Theme.TEXTE_DISCRET);
    private final BoutonBastion bouclier = new BoutonBastion("Bouclier (S)", Theme.BOUCLIER);
    private final BoutonBastion attendre = new BoutonBastion("Attendre (Espace)", Theme.VERT);
    private final JLabel consigne = new JLabel(" ");
    /** Vrai si le prochain engin posé sera caché (seul son poseur le verra). */
    private boolean cache = true;
    private Mode mode = Mode.AUCUN;

    /**
     * Construit les commandes et les branche sur la fenêtre du joueur.
     *
     * @param controleur le contrôleur de l'humain
     * @param panneau    le panneau de dessin (pour la surbrillance et les clics)
     * @param suivi      le suivi de la partie, pour se mettre à jour à chaque événement
     * @throws NullPointerException si un argument est nul
     */
    public PanneauActions(ControleurHumain controleur, PanneauPlateau panneau, SuiviPartie suivi) {
        super(new GridBagLayout());
        this.controleur = Objects.requireNonNull(controleur, "controleur");
        this.panneau = Objects.requireNonNull(panneau, "panneau");
        Objects.requireNonNull(suivi, "suivi");
        setOpaque(false);
        consigne.setForeground(Theme.TEXTE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new java.awt.Insets(3, 4, 3, 4);
        c.gridy = 0;
        for (BoutonBastion b : new BoutonBastion[] {tirHorizontal, tirVertical, mine, bombe}) {
            add(b, c);
        }
        c.gridy = 1;
        add(visibilite, c);
        add(bouclier, c);
        add(attendre, c);
        c.gridy = 2;
        c.gridwidth = GridBagConstraints.REMAINDER;
        add(consigne, c);

        tirHorizontal.addActionListener(e -> jouer(new Tirer(true)));
        tirVertical.addActionListener(e -> jouer(new Tirer(false)));
        mine.addActionListener(e -> choisirMode(Mode.MINE));
        bombe.addActionListener(e -> choisirMode(Mode.BOMBE));
        visibilite.addActionListener(e -> basculerVisibilite());
        bouclier.addActionListener(e -> jouer(new ActiverBouclier()));
        attendre.addActionListener(e -> jouer(new Passer()));
        panneau.surClic(this::cliquer);
        installerClavier();
        suivi.abonner((evenement, effets) -> rafraichir());
        rafraichir();
    }

    private void installerClavier() {
        touche(KeyEvent.VK_H, "tirH", () -> jouer(new Tirer(true)));
        touche(KeyEvent.VK_V, "tirV", () -> jouer(new Tirer(false)));
        touche(KeyEvent.VK_M, "mine", () -> choisirMode(Mode.MINE));
        touche(KeyEvent.VK_B, "bombe", () -> choisirMode(Mode.BOMBE));
        touche(KeyEvent.VK_S, "bouclier", () -> jouer(new ActiverBouclier()));
        touche(KeyEvent.VK_SPACE, "attendre", () -> jouer(new Passer()));
        touche(KeyEvent.VK_ESCAPE, "annuler", () -> choisirMode(Mode.AUCUN));
        touche(KeyEvent.VK_C, "visibilite", this::basculerVisibilite);
        touche(KeyEvent.VK_UP, "haut", () -> fleche(Direction.HAUT));
        touche(KeyEvent.VK_DOWN, "bas", () -> fleche(Direction.BAS));
        touche(KeyEvent.VK_LEFT, "gauche", () -> fleche(Direction.GAUCHE));
        touche(KeyEvent.VK_RIGHT, "droite", () -> fleche(Direction.DROITE));
    }

    private void touche(int code, String nom, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(code, 0), nom);
        getActionMap().put(nom, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void jouer(Action action) {
        if (controleur.jouer(action)) {
            mode = Mode.AUCUN;
        }
        rafraichir();
    }

    private void choisirMode(Mode nouveau) {
        if (!controleur.estMonTour()) {
            return;
        }
        mode = nouveau == mode ? Mode.AUCUN : nouveau;
        rafraichir();
    }

    private void basculerVisibilite() {
        cache = !cache;
        rafraichir();
    }

    private void cliquer(Position cible) {
        if (mode != Mode.AUCUN) {
            jouer(new PoserEngin(cible, mode == Mode.BOMBE, !cache));
            return;
        }
        // sans engin à poser, un clic sur une case voisine y déplace le combattant (US06)
        Optional<EtatCombattant> moi = controleur.moi();
        for (Direction d : Direction.values()) {
            if (moi.isPresent() && moi.get().position().avancer(d).equals(cible)) {
                jouer(new Deplacer(d));
            }
        }
    }

    private void fleche(Direction direction) {
        Optional<EtatCombattant> moi = controleur.moi();
        if (mode != Mode.AUCUN && moi.isPresent()) {
            cliquer(moi.get().position().avancer(direction));    // pose de l'engin dans cette direction
        } else {
            jouer(new Deplacer(direction));                       // sinon, déplacement (US06)
        }
    }

    private Set<Position> casesPossibles(boolean estBombe) {
        Set<Position> cases = new HashSet<>();
        Optional<EtatCombattant> moi = controleur.moi();
        if (moi.isPresent()) {
            for (Position p : moi.get().position().voisines8()) {
                if (controleur.peutJouer(new PoserEngin(p, estBombe, !cache))) {
                    cases.add(p);
                }
            }
        }
        return cases;
    }

    /**
     * Le texte d'un bouton d'arme : les munitions qui restent, ou « Plus de … » quand l'arme est vide.
     *
     * @param action le nom de l'action et sa touche, par exemple « Mine (M) »
     * @param reste  les munitions restantes
     * @param arme   « tirs », « mines » ou « bombes »
     * @return par exemple « Mine (M) · 2 » ou « Plus de mines »
     */
    static String libelle(String action, int reste, String arme) {
        return reste > 0 ? action + " · " + reste : "Plus de " + arme;
    }

    private void rafraichir() {
        boolean tour = controleur.estMonTour();
        if (!tour) {
            mode = Mode.AUCUN;
        }
        boolean mineOk = tour && !casesPossibles(false).isEmpty();
        boolean bombeOk = tour && !casesPossibles(true).isEmpty();
        tirHorizontal.setEnabled(tour && controleur.peutJouer(new Tirer(true)));
        tirVertical.setEnabled(tour && controleur.peutJouer(new Tirer(false)));
        mine.setEnabled(mineOk);
        bombe.setEnabled(bombeOk);
        bouclier.setEnabled(tour && controleur.peutJouer(new ActiverBouclier()));
        controleur.moi().ifPresent(moi -> {
            tirHorizontal.setText(libelle("Tir horizontal (H)", moi.tirs(), "tirs"));
            tirVertical.setText(libelle("Tir vertical (V)", moi.tirs(), "tirs"));
            mine.setText(libelle("Mine (M)", moi.mines(), "mines"));
            bombe.setText(libelle("Bombe (B)", moi.bombes(), "bombes"));
        });
        attendre.setEnabled(tour);
        visibilite.setEnabled(tour);
        visibilite.setText(cache ? "Engin : caché (C)" : "Engin : visible (C)");
        panneau.fixerSurbrillance(switch (mode) {
            case MINE -> casesPossibles(false);
            case BOMBE -> casesPossibles(true);
            case AUCUN -> Set.of();
        });
        consigne.setText(texteConsigne(tour));
    }

    private String texteConsigne(boolean tour) {
        if (controleur.moi().map(c -> !c.estVivant()).orElse(true)) {
            return "Tu es éliminé : les robots finissent la partie.";
        }
        if (!tour) {
            return "Les robots jouent…";
        }
        return switch (mode) {
            case MINE -> "Mine : clique sur une case en surbrillance, ou utilise les flèches (Échap annule).";
            case BOMBE -> "Bombe : clique sur une case en surbrillance, ou utilise les flèches (Échap annule).";
            case AUCUN -> "À toi de jouer ! Flèches (ou clic sur une case voisine) pour te déplacer.";
        };
    }
}
