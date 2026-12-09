package bastion.vue.panneaux;

import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import bastion.vue.Icone;
import bastion.vue.Icone.Dessin;
import bastion.vue.Theme;
import bastion.vue.plateau.PanneauPlateau;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;

/**
 * Les commandes d'un joueur humain, dans sa fenêtre.
 *
 * <p>Chaque bouton construit une {@link Action} (pattern Command) ; il n'est actif que si l'action est
 * permise du point de vue du joueur. Pour poser une mine ou une bombe, on choisit l'engin puis on clique
 * sur l'une des cases voisines mises en évidence. Raccourcis : flèches, H / V (tirs), M / B (engins),
 * C (caché ou visible), X (bouclier), Espace (attendre).
 */
public final class PaveActions extends JPanel implements EcouteurPartie {

    private static final String STYLE = "arc: 12; margin: 8,12,8,14; background: #1B2130; borderColor: #2A3248";

    private final transient Plateau vue;
    private final int identifiant;
    private final PanneauPlateau panneau;
    private final transient Consumer<Action> jouer;
    private final Color couleur;

    private final JButton haut = petit(Dessin.HAUT, "Monter (↑)");
    private final JButton bas = petit(Dessin.BAS, "Descendre (↓)");
    private final JButton gauche = petit(Dessin.GAUCHE, "Aller à gauche (←)");
    private final JButton droite = petit(Dessin.DROITE, "Aller à droite (→)");
    private final JToggleButton mine = bascule("Mine", Dessin.MINE,
            "Poser une mine (M), puis cliquer une case voisine");
    private final JToggleButton bombe = bascule("Bombe", Dessin.BOMBE,
            "Poser une bombe (B), puis cliquer une case voisine");
    private final JToggleButton cache = bascule("Caché", Dessin.OEIL_BARRE, "Engin visible de vous seul (C)");
    private final JButton tirH = bouton("Tir H", Dessin.TIR_H, "Tir horizontal (H)");
    private final JButton tirV = bouton("Tir V", Dessin.TIR_V, "Tir vertical (V)");
    private final JButton bouclier = bouton("Bouclier", Dessin.BOUCLIER, "Lever le bouclier (X)");
    private final JButton attendre = bouton("Attendre", Dessin.ATTENDRE, "Ne rien faire (Espace)");

    /**
     * Crée les commandes.
     *
     * @param vue         le plateau vu par le joueur
     * @param identifiant l'identifiant du combattant contrôlé
     * @param panneau     le plateau graphique (sélection des cases)
     * @param jouer       reçoit l'action choisie
     */
    public PaveActions(Plateau vue, int identifiant, PanneauPlateau panneau, Consumer<Action> jouer) {
        super(new GridBagLayout());
        this.vue = vue;
        this.identifiant = identifiant;
        this.panneau = panneau;
        this.jouer = jouer;
        this.couleur = Theme.couleurJoueur(identifiant);
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(8, 8, 10, 8)));
        cache.setSelected(true);

        JPanel fleches = new JPanel(new GridLayout(2, 3, 4, 4));
        fleches.setOpaque(false);
        fleches.add(vide());
        fleches.add(haut);
        fleches.add(vide());
        fleches.add(gauche);
        fleches.add(bas);
        fleches.add(droite);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        add(fleches, c);
        c.gridheight = 1;
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        add(groupe(mine, bombe, cache), c);
        c.gridy = 1;
        add(groupe(tirH, tirV, bouclier, attendre), c);

        haut.addActionListener(e -> proposer(new Deplacer(Direction.HAUT)));
        bas.addActionListener(e -> proposer(new Deplacer(Direction.BAS)));
        gauche.addActionListener(e -> proposer(new Deplacer(Direction.GAUCHE)));
        droite.addActionListener(e -> proposer(new Deplacer(Direction.DROITE)));
        tirH.addActionListener(e -> proposer(new Tirer(true)));
        tirV.addActionListener(e -> proposer(new Tirer(false)));
        bouclier.addActionListener(e -> proposer(new ActiverBouclier()));
        attendre.addActionListener(e -> proposer(new Passer()));
        mine.addActionListener(e -> {
            if (mine.isSelected()) {
                bombe.setSelected(false);
            }
            rafraichir();
        });
        bombe.addActionListener(e -> {
            if (bombe.isSelected()) {
                mine.setSelected(false);
            }
            rafraichir();
        });
        cache.addActionListener(e -> rafraichir());
        panneau.surClic(this::caseCliquee);

        raccourci("UP", haut::doClick);
        raccourci("DOWN", bas::doClick);
        raccourci("LEFT", gauche::doClick);
        raccourci("RIGHT", droite::doClick);
        raccourci("H", tirH::doClick);
        raccourci("V", tirV::doClick);
        raccourci("X", bouclier::doClick);
        raccourci("SPACE", attendre::doClick);
        raccourci("M", mine::doClick);
        raccourci("B", bombe::doClick);
        raccourci("C", cache::doClick);

        vue.ajouterEcouteur(this);
        rafraichir();
    }

    /** Cesse d'observer la partie. */
    public void detacher() {
        vue.retirerEcouteur(this);
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        if (evenement instanceof TourDuCombattant || evenement instanceof PartieTerminee) {
            rafraichir();
        }
    }

    /** Le combattant du joueur, seulement si c'est à lui de jouer. */
    private Optional<EtatCombattant> moiSiCestMonTour() {
        return vue.combattantCourant().filter(c -> c.identifiant() == identifiant);
    }

    /** N'active que les boutons dont l'action est permise, et met en évidence les cases cibles. */
    private void rafraichir() {
        Optional<EtatCombattant> moi = moiSiCestMonTour();
        activer(haut, moi, () -> new Deplacer(Direction.HAUT));
        activer(bas, moi, () -> new Deplacer(Direction.BAS));
        activer(gauche, moi, () -> new Deplacer(Direction.GAUCHE));
        activer(droite, moi, () -> new Deplacer(Direction.DROITE));
        activer(tirH, moi, () -> new Tirer(true));
        activer(tirV, moi, () -> new Tirer(false));
        activer(bouclier, moi, ActiverBouclier::new);
        activer(attendre, moi, Passer::new);
        mine.setEnabled(moi.map(c -> c.mines() > 0).orElse(false));
        bombe.setEnabled(moi.map(c -> c.bombes() > 0).orElse(false));
        if (!mine.isEnabled()) {
            mine.setSelected(false);
        }
        if (!bombe.isEnabled()) {
            bombe.setSelected(false);
        }
        panneau.fixerSurbrillance(moi.map(this::cibles).orElse(List.of()), couleur);
        String consigne = null;
        if (moi.isPresent()) {
            consigne = enginChoisi()
                    ? "Cliquez une case voisine pour poser la " + (bombe.isSelected() ? "bombe" : "mine")
                    : "À vous ! Flèches pour bouger, ou une action ci-dessous";
        }
        panneau.fixerConsigne(consigne);
    }

    private void activer(AbstractButton bouton, Optional<EtatCombattant> moi, Supplier<Action> action) {
        bouton.setEnabled(moi.map(c -> action.get().estPermise(vue, c)).orElse(false));
    }

    private boolean enginChoisi() {
        return mine.isSelected() || bombe.isSelected();
    }

    /** Les cases cliquables : voisines libres pour un engin, voisines praticables pour un déplacement. */
    private List<Position> cibles(EtatCombattant moi) {
        if (enginChoisi()) {
            return moi.position().voisines8().stream()
                    .filter(p -> new PoserEngin(p, bombe.isSelected(), !cache.isSelected()).estPermise(vue, moi))
                    .toList();
        }
        return java.util.Arrays.stream(Direction.values())
                .filter(d -> new Deplacer(d).estPermise(vue, moi))
                .map(d -> moi.position().avancer(d)).toList();
    }

    private void caseCliquee(Position cible) {
        Optional<EtatCombattant> moi = moiSiCestMonTour();
        if (moi.isEmpty()) {
            return;
        }
        if (enginChoisi()) {
            PoserEngin pose = new PoserEngin(cible, bombe.isSelected(), !cache.isSelected());
            if (pose.estPermise(vue, moi.get())) {
                mine.setSelected(false);
                bombe.setSelected(false);
                proposer(pose);
            }
            return;
        }
        for (Direction d : Direction.values()) {
            if (moi.get().position().avancer(d).equals(cible)) {
                proposer(new Deplacer(d));
            }
        }
    }

    private void proposer(Action action) {
        Optional<EtatCombattant> moi = moiSiCestMonTour();
        if (moi.isPresent() && action.estPermise(vue, moi.get())) {
            panneau.fixerSurbrillance(List.of(), couleur);
            panneau.fixerConsigne(null);
            jouer.accept(action);
        }
    }

    // ------------------------------------------------------------------ fabrication des boutons

    private void raccourci(String touche, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(touche), touche);
        getActionMap().put(touche, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private static JPanel groupe(JComponent... elements) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);
        for (JComponent c : elements) {
            p.add(c);
        }
        return p;
    }

    private static JPanel vide() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    private static JButton petit(Dessin dessin, String aide) {
        JButton b = new JButton(new Icone(dessin, 14));
        b.setToolTipText(aide);
        b.setFocusable(false);
        b.putClientProperty("FlatLaf.style", "arc: 10; margin: 6,10,6,10; background: #1B2130; "
                + "borderColor: #2A3248");
        return b;
    }

    private static JButton bouton(String texte, Dessin dessin, String aide) {
        JButton b = new JButton(texte, new Icone(dessin, 16));
        b.setToolTipText(aide);
        b.setFocusable(false);
        b.setIconTextGap(6);
        b.putClientProperty("FlatLaf.style", STYLE);
        return b;
    }

    private static JToggleButton bascule(String texte, Dessin dessin, String aide) {
        JToggleButton b = new JToggleButton(texte, new Icone(dessin, 16));
        b.setToolTipText(aide);
        b.setFocusable(false);
        b.setIconTextGap(6);
        b.putClientProperty("FlatLaf.style", STYLE + "; selectedBackground: #2C3A5E; selectedForeground: #FFFFFF");
        return b;
    }
}
