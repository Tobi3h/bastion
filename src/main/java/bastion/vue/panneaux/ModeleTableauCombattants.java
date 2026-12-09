package bastion.vue.panneaux;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import java.util.List;
import java.util.function.IntFunction;
import javax.swing.table.AbstractTableModel;

/**
 * Modèle de la table des combattants.
 *
 * <p>C'est un <em>Adapter</em> : il présente les combattants de la partie sous la forme qu'attend une
 * {@link javax.swing.JTable}. C'est aussi un <em>Observer</em> : il se rafraîchit à chaque événement.
 * Chaque cellule contient le combattant lui-même ; le rendu de {@link TableCombattants} choisit
 * quoi en afficher selon la colonne.
 */
public final class ModeleTableauCombattants extends AbstractTableModel implements EcouteurPartie {

    /** Les colonnes de la table. */
    public enum Colonne {
        /** Jeton, nom, type et pilote. */
        COMBATTANT("Combattant"),
        /** Jauge d'énergie. */
        ENERGIE("Énergie"),
        /** Munitions restantes. */
        ARSENAL("Arsenal"),
        /** Statut : joue, bouclier, éliminé. */
        ETAT("État");

        private final String titre;

        Colonne(String titre) {
            this.titre = titre;
        }

        /**
         * Le titre affiché en tête de colonne.
         *
         * @return le titre
         */
        public String titre() {
            return titre;
        }
    }

    private transient Plateau plateau;
    private transient IntFunction<String> pilotes = id -> "";
    private transient List<EtatCombattant> lignes = List.of();

    /**
     * Observe une nouvelle partie.
     *
     * @param nouveau  la partie
     * @param libelles le libellé du pilote de chaque combattant, par identifiant
     */
    public void observer(Plateau nouveau, IntFunction<String> libelles) {
        if (plateau != null) {
            plateau.retirerEcouteur(this);
        }
        plateau = nouveau;
        pilotes = libelles;
        plateau.ajouterEcouteur(this);
        rafraichir();
    }

    /** Cesse d'observer la partie. */
    public void detacher() {
        if (plateau != null) {
            plateau.retirerEcouteur(this);
        }
    }

    /**
     * La partie observée.
     *
     * @return le plateau, ou {@code null} avant la première partie
     */
    public Plateau plateau() {
        return plateau;
    }

    /**
     * Le libellé du pilote d'un combattant (« Humain », « Chasseur »...).
     *
     * @param identifiant l'identifiant du combattant
     * @return le libellé
     */
    public String pilote(int identifiant) {
        return pilotes.apply(identifiant);
    }

    private void rafraichir() {
        lignes = plateau.combattants();
        fireTableDataChanged();
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        if (!(evenement instanceof EnginPose)) {
            rafraichir();
        }
    }

    @Override
    public int getRowCount() {
        return lignes.size();
    }

    @Override
    public int getColumnCount() {
        return Colonne.values().length;
    }

    @Override
    public String getColumnName(int colonne) {
        return Colonne.values()[colonne].titre();
    }

    @Override
    public Class<?> getColumnClass(int colonne) {
        return EtatCombattant.class;
    }

    @Override
    public boolean isCellEditable(int ligne, int colonne) {
        return false;
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        return lignes.get(ligne);
    }
}
