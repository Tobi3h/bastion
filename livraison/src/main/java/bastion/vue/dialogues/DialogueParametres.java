package bastion.vue.dialogues;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.config.JoueurConfigure;
import bastion.modele.combattant.FabriqueCombattant;
import bastion.modele.combattant.ProfilCombattant;
import bastion.modele.generation.Generateurs;
import bastion.vue.Icone;
import bastion.vue.Theme;
import bastion.vue.panneaux.BarreCommandes;
import bastion.vue.panneaux.Carte;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Boîte de dialogue de préparation d'une partie : arène, règles et joueurs. */
public final class DialogueParametres extends JDialog {

    /** Nombre maximal de joueurs proposé par l'interface (une couleur distincte par joueur). */
    public static final int JOUEURS_MAX = 8;

    /** Un libellé associé à une valeur, pour les listes déroulantes. */
    private record Choix(String libelle, String valeur) {
        @Override
        public String toString() {
            return libelle;
        }
    }

    private transient ConfigurationJeu configuration;
    private transient ConfigurationJeu resultat;

    private final JSpinner lignes = compteur(6, 30);
    private final JSpinner colonnes = compteur(6, 40);
    private final JComboBox<Choix> generateur = new JComboBox<>();
    private final JSlider densite = new JSlider(0, 40);
    private final JSpinner pastilles = compteur(0, 60);
    private final JComboBox<Choix> ordre = new JComboBox<>();
    private final JSpinner toursMax = compteur(10, 2000);
    private final JSpinner delaiBombe = compteur(1, 9);
    private final JCheckBox enChaine = new JCheckBox("Explosions en chaîne");
    private final JTextField graine = new JTextField(10);
    private final JPanel panneauJoueurs = new JPanel();
    private final List<LigneJoueur> lignesJoueurs = new ArrayList<>();
    private final JButton ajouter = new JButton("Ajouter un joueur", new Icone(Icone.Dessin.PLUS, 13));

    /**
     * Crée la boîte de dialogue.
     *
     * @param parent  la fenêtre parente
     * @param actuelle les réglages proposés au départ
     */
    public DialogueParametres(JFrame parent, ConfigurationJeu actuelle) {
        super(parent, "Nouvelle partie", true);
        this.configuration = actuelle;
        for (String id : ConfigurationJeu.GENERATEURS) {
            generateur.addItem(new Choix(Generateurs.libelle(id), id));
        }
        ordre.addItem(new Choix("Ordre fixe", "fixe"));
        ordre.addItem(new Choix("Ordre aléatoire à chaque tour", "aleatoire"));
        densite.setOpaque(false);
        enChaine.setOpaque(false);
        graine.putClientProperty("JTextField.placeholderText", "aléatoire");

        JPanel contenu = new JPanel(new BorderLayout(14, 14));
        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        contenu.add(titre(), BorderLayout.NORTH);

        JPanel gauche = new JPanel(new GridLayout(2, 1, 0, 14));
        gauche.setOpaque(false);
        gauche.add(new Carte("Arène", formulaire("Lignes", lignes, "Colonnes", colonnes, "Disposition", generateur,
                "Densité de murs", densite, "Pastilles d'énergie", pastilles)));
        gauche.add(new Carte("Règles", formulaire("Ordre de jeu", ordre, "Tours maximum", toursMax,
                "Délai des bombes", delaiBombe, "", enChaine, "Graine", graine)));
        gauche.setPreferredSize(new Dimension(330, 520));

        panneauJoueurs.setLayout(new BoxLayout(panneauJoueurs, BoxLayout.Y_AXIS));
        panneauJoueurs.setOpaque(false);
        JScrollPane defilement = new JScrollPane(panneauJoueurs);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        JPanel boiteJoueurs = new JPanel(new BorderLayout(0, 10));
        boiteJoueurs.setOpaque(false);
        boiteJoueurs.add(defilement, BorderLayout.CENTER);
        ajouter.addActionListener(e -> ajouterLigne(ConfigurationJeu.joueursParRotation(JOUEURS_MAX)
                .get(lignesJoueurs.size() % JOUEURS_MAX)));
        boiteJoueurs.add(ajouter, BorderLayout.SOUTH);
        Carte carteJoueurs = new Carte("Combattants (2 à " + JOUEURS_MAX + ")", boiteJoueurs);
        carteJoueurs.setPreferredSize(new Dimension(580, 520));

        contenu.add(gauche, BorderLayout.WEST);
        contenu.add(carteJoueurs, BorderLayout.CENTER);
        contenu.add(boutons(), BorderLayout.SOUTH);
        setContentPane(contenu);
        charger(actuelle);
        pack();
        setLocationRelativeTo(parent);
    }

    /**
     * Affiche la boîte de dialogue et attend la décision de l'utilisateur.
     *
     * @return les nouveaux réglages, ou vide si l'utilisateur annule
     */
    public Optional<ConfigurationJeu> demander() {
        setVisible(true);
        return Optional.ofNullable(resultat);
    }

    // ------------------------------------------------------------------ remplissage

    private void charger(ConfigurationJeu c) {
        lignes.setValue(Math.clamp(c.getHauteurGrille(), 6, 30));
        colonnes.setValue(Math.clamp(c.getLargeurGrille(), 6, 40));
        choisir(generateur, c.getGenerateur());
        densite.setValue((int) Math.round(c.getDensiteMurs() * 100));
        pastilles.setValue(Math.clamp(c.getNombrePastilles(), 0, 60));
        choisir(ordre, c.isOrdreAleatoire() ? "aleatoire" : "fixe");
        toursMax.setValue(Math.clamp(c.getNombreToursMax(), 10, 2000));
        delaiBombe.setValue(Math.clamp(c.getDelaiBombe(), 1, 9));
        enChaine.setSelected(c.isReactionEnChaine());
        graine.setText(c.getGraine().map(String::valueOf).orElse(""));
        lignesJoueurs.clear();
        panneauJoueurs.removeAll();
        c.getJoueurs().stream().limit(JOUEURS_MAX).forEach(this::ajouterLigne);
    }

    private static void choisir(JComboBox<Choix> liste, String valeur) {
        for (int i = 0; i < liste.getItemCount(); i++) {
            if (liste.getItemAt(i).valeur().equals(valeur)) {
                liste.setSelectedIndex(i);
            }
        }
    }

    private void ajouterLigne(JoueurConfigure joueur) {
        if (lignesJoueurs.size() >= JOUEURS_MAX) {
            return;
        }
        LigneJoueur ligne = new LigneJoueur(joueur);
        lignesJoueurs.add(ligne);
        panneauJoueurs.add(ligne);
        renumeroter();
    }

    private void renumeroter() {
        for (int i = 0; i < lignesJoueurs.size(); i++) {
            lignesJoueurs.get(i).numeroter(i + 1);
        }
        ajouter.setEnabled(lignesJoueurs.size() < JOUEURS_MAX);
        panneauJoueurs.revalidate();
        panneauJoueurs.repaint();
    }

    /** Les réglages saisis, ou vide (avec un message) s'ils sont invalides. */
    private Optional<ConfigurationJeu> lire() {
        try {
            String texteGraine = graine.getText().trim();
            Long valeurGraine = texteGraine.isEmpty() ? null : Long.parseLong(texteGraine);
            List<JoueurConfigure> joueurs = lignesJoueurs.stream().map(LigneJoueur::joueur).toList();
            int largeur = (Integer) colonnes.getValue();
            int hauteur = (Integer) lignes.getValue();
            if (joueurs.size() > largeur * hauteur / 4) {
                throw new IllegalArgumentException("L'arène est trop petite pour " + joueurs.size() + " joueurs.");
            }
            ConfigurationJeu c = configuration.avecGrille(largeur, hauteur)
                    .avecArene(((Choix) generateur.getSelectedItem()).valeur(), densite.getValue() / 100.0,
                            (Integer) pastilles.getValue(), configuration.getEnergiePastille())
                    .avecOrdreAleatoire("aleatoire".equals(((Choix) ordre.getSelectedItem()).valeur()))
                    .avecDurees((Integer) toursMax.getValue(), (Integer) delaiBombe.getValue())
                    .avecExplosions(enChaine.isSelected(), configuration.isBouclierContreMines())
                    .avecGraine(valeurGraine)
                    .avecJoueurs(joueurs);
            return Optional.of(c);
        } catch (NumberFormatException e) {
            avertir("La graine doit être un nombre entier, ou rester vide.");
        } catch (IllegalArgumentException e) {
            avertir(e.getMessage());
        }
        return Optional.empty();
    }

    private void avertir(String message) {
        JOptionPane.showMessageDialog(this, message, "Réglages invalides", JOptionPane.WARNING_MESSAGE);
    }

    // ------------------------------------------------------------------ mise en page

    private static JComponent titre() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel titre = new JLabel("Préparer la bataille");
        titre.setFont(Theme.titre(20f));
        titre.setForeground(Theme.TEXTE);
        JLabel sousTitre = new JLabel("Choisissez l'arène, les règles et les combattants. "
                + "Un pilote « Humain » joue depuis sa fenêtre de joueur.");
        sousTitre.setFont(Theme.ui(12.5f));
        sousTitre.setForeground(Theme.TEXTE_DISCRET);
        p.add(titre);
        p.add(Box.createVerticalStrut(4));
        p.add(sousTitre);
        return p;
    }

    private static JComponent formulaire(Object... etiquettesEtChamps) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 10);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < etiquettesEtChamps.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            JLabel etiquette = new JLabel((String) etiquettesEtChamps[i]);
            etiquette.setForeground(Theme.TEXTE_DISCRET);
            p.add(etiquette, c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add((JComponent) etiquettesEtChamps[i + 1], c);
        }
        c.gridy++;
        c.weighty = 1;
        p.add(Box.createVerticalGlue(), c);
        return p;
    }

    private JComponent boutons() {
        JButton fichier = new JButton("Charger un fichier…");
        fichier.addActionListener(e -> chargerFichier());
        JButton annuler = new JButton("Annuler");
        annuler.putClientProperty("FlatLaf.style", "arc: 12; margin: 8,18,8,18");
        annuler.addActionListener(e -> dispose());
        JButton lancer = new JButton("Lancer la partie", new Icone(Icone.Dessin.LECTURE, 14, Color.WHITE));
        lancer.putClientProperty("FlatLaf.style", BarreCommandes.STYLE_PRINCIPAL + "; margin: 8,18,8,18");
        lancer.addActionListener(e -> lire().ifPresent(c -> {
            resultat = c;
            dispose();
        }));
        getRootPane().setDefaultButton(lancer);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(fichier, BorderLayout.WEST);
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        droite.setOpaque(false);
        droite.add(annuler);
        droite.add(lancer);
        p.add(droite, BorderLayout.EAST);
        return p;
    }

    private void chargerFichier() {
        JFileChooser choix = new JFileChooser(".");
        if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            configuration = ChargeurConfiguration.chargerFichier(choix.getSelectedFile().toPath());
            charger(configuration);
        }
    }

    private static JSpinner compteur(int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(min, min, max, 1));
        s.setPreferredSize(new Dimension(90, 30));
        return s;
    }

    // ------------------------------------------------------------------ ligne d'un joueur

    /** Une ligne de la liste des joueurs : couleur, nom, type et pilote. */
    private final class LigneJoueur extends JPanel {
        private final JTextField nom = new JTextField(9);
        private final JComboBox<Choix> type = new JComboBox<>();
        private final JComboBox<Choix> pilote = new JComboBox<>();
        private int numero;

        LigneJoueur(JoueurConfigure joueur) {
            super(new FlowLayout(FlowLayout.LEFT, 8, 6));
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            for (FabriqueCombattant f : FabriqueCombattant.toutes(configuration)) {
                type.addItem(new Choix(f.nomType(), f.identifiantType()));
            }
            for (String id : JoueurConfigure.PILOTES) {
                String libelle = JoueurConfigure.libellePilote(id);
                pilote.addItem(new Choix(JoueurConfigure.HUMAIN.equals(id) ? libelle : "Robot " + libelle, id));
            }
            nom.setText(joueur.nom());
            choisir(type, joueur.type());
            choisir(pilote, joueur.pilote());
            nom.setPreferredSize(new Dimension(130, 30));
            type.setPreferredSize(new Dimension(150, 30));
            pilote.setPreferredSize(new Dimension(160, 30));
            expliquerType();
            type.addActionListener(e -> expliquerType());

            JComponent pastille = new JComponent() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Theme.lisser(g);
                    g.setColor(Theme.couleurJoueur(numero));
                    g.fill(new Ellipse2D.Double(3, 3, 16, 16));
                    g.setFont(Theme.ui(Font.BOLD, 10f));
                    g.setColor(Theme.FOND_PROFOND);
                    String n = String.valueOf(numero);
                    g.drawString(n, 11 - g.getFontMetrics().stringWidth(n) / 2f, 15);
                    g.dispose();
                }
            };
            pastille.setPreferredSize(new Dimension(22, 22));
            JButton retirer = new JButton(new Icone(Icone.Dessin.FERMER, 14));
            retirer.setToolTipText("Retirer ce joueur");
            retirer.putClientProperty("JButton.buttonType", "borderless");
            retirer.addActionListener(e -> {
                if (lignesJoueurs.size() > ConfigurationJeu.JOUEURS_MIN) {
                    lignesJoueurs.remove(this);
                    panneauJoueurs.remove(this);
                    renumeroter();
                }
            });
            add(pastille);
            add(nom);
            add(type);
            add(pilote);
            add(retirer);
        }

        void numeroter(int n) {
            numero = n;
            repaint();
        }

        private void expliquerType() {
            String id = ((Choix) type.getSelectedItem()).valeur();
            FabriqueCombattant.toutes(configuration).stream().filter(f -> f.identifiantType().equals(id))
                    .findFirst().ifPresent(f -> {
                        ProfilCombattant p = f.profil();
                        type.setToolTipText("<html><b>" + f.nomType() + "</b> — " + f.description()
                                + "<br>Énergie " + p.energie() + " · mines " + p.mines() + " · bombes " + p.bombes()
                                + " · tirs " + p.tirs() + " · portée " + p.portee()
                                + (p.armure() > 0 ? " · armure " + p.armure() + " %" : "") + "</html>");
                    });
        }

        JoueurConfigure joueur() {
            String texte = nom.getText().trim().replace(":", "").replace(",", "");
            if (texte.isEmpty()) {
                throw new IllegalArgumentException("Chaque joueur doit avoir un nom.");
            }
            return new JoueurConfigure(texte, ((Choix) type.getSelectedItem()).valeur(),
                    ((Choix) pilote.getSelectedItem()).valeur());
        }
    }
}
