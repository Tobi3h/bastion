package bastion.vue;

import bastion.controleur.ControleurAuto;
import java.util.Objects;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

/**
 * Barre du mode automatique (US22) : un bouton « Auto / Pause » et un curseur de vitesse.
 */
public final class BarreAutomatique extends JPanel {

    private static final long serialVersionUID = 1L;
    /** Vitesse la plus lente du curseur. */
    public static final int VITESSE_MIN = 1;
    /** Vitesse la plus rapide du curseur. */
    public static final int VITESSE_MAX = 10;
    private static final int VITESSE_DEPART = 5;

    private final transient ControleurAuto auto;
    private final BoutonBastion bouton = new BoutonBastion("Auto", Theme.VERT);
    private final JSlider curseur = new JSlider(VITESSE_MIN, VITESSE_MAX, VITESSE_DEPART);

    /**
     * Construit la barre et la relie au mode automatique.
     *
     * @param auto le contrôleur du mode automatique
     * @throws NullPointerException si le contrôleur est nul
     */
    public BarreAutomatique(ControleurAuto auto) {
        this.auto = Objects.requireNonNull(auto, "Le contrôleur ne peut pas être nul");
        setOpaque(false);
        JLabel vitesse = new JLabel("Vitesse");
        vitesse.setForeground(Theme.TEXTE_DISCRET);
        curseur.setOpaque(false);
        curseur.setFocusable(false);
        add(bouton);
        add(vitesse);
        add(curseur);

        auto.fixerDelai(delaiPourVitesse(curseur.getValue()));
        curseur.addChangeListener(e -> auto.fixerDelai(delaiPourVitesse(curseur.getValue())));
        bouton.addActionListener(e -> {
            if (auto.estEnMarche()) {
                auto.arreter();
            } else {
                auto.demarrer();
            }
        });
        auto.surChangement(this::rafraichir);
        rafraichir();
    }

    /**
     * Convertit une vitesse du curseur en délai entre deux coups (plus la vitesse est grande, plus le
     * délai est court).
     *
     * @param vitesse vitesse entre {@link #VITESSE_MIN} et {@link #VITESSE_MAX}
     * @return le délai en millisecondes
     */
    public static int delaiPourVitesse(int vitesse) {
        int v = Math.max(VITESSE_MIN, Math.min(VITESSE_MAX, vitesse));
        int etendue = ControleurAuto.DELAI_MAX_MS - ControleurAuto.DELAI_MIN_MS;
        return ControleurAuto.DELAI_MAX_MS - (v - VITESSE_MIN) * etendue / (VITESSE_MAX - VITESSE_MIN);
    }

    private void rafraichir() {
        bouton.setText(auto.estEnMarche() ? "Pause" : "Auto");
    }
}
