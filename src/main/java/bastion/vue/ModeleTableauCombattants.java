package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.plateau.Plateau;
import java.util.Objects;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;

/**
 * Adaptateur entre le modèle du jeu ({@link Plateau}) et un composant Swing {@link JTable}
 * (patrons Adapter et Observer, US16).
 *
 * <p>Cette classe présente les combattants sous forme d'un tableau sans dupliquer
 * les données métier. Elle s'abonne aux événements de la partie pour notifier automatiquement la
 * table graphique ({@link #fireTableDataChanged()}) lors de toute modification (déplacement, dégât, bouclier).
 */
public final class ModeleTableauCombattants extends AbstractTableModel implements EcouteurPartie {

    private static final long serialVersionUID = 1L;

    private static final String[] NOMS_COLONNES = {
        "Combattant", "Énergie", "Mines", "Bombes", "Tirs", "État", "Type"
    };

    private final transient Plateau plateau;

    /**
     * Initialise l'adaptateur et l'abonne aux événements du plateau.
     *
     * @param plateau la partie ou le proxy à adapter
     */
    public ModeleTableauCombattants(Plateau plateau) {
        this.plateau = Objects.requireNonNull(plateau, "plateau");
        this.plateau.ajouterEcouteur(this);
    }

    /**
     * Désabonne cet adaptateur des événements du plateau.
     */
    public void detacher() {
        this.plateau.retirerEcouteur(this);
    }

    @Override
    public int getRowCount() {
        return plateau.combattants().size();
    }

    @Override
    public int getColumnCount() {
        return NOMS_COLONNES.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return NOMS_COLONNES[columnIndex];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0, 5, 6 -> String.class;
            case 1, 2, 3, 4 -> Integer.class;
            default -> Object.class;
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= plateau.combattants().size()) {
            return null;
        }
        EtatCombattant combattant = plateau.combattants().get(rowIndex);
        return switch (columnIndex) {
            case 0 -> combattant.nom();
            case 1 -> combattant.energie();
            case 2 -> combattant.mines();
            case 3 -> combattant.bombes();
            case 4 -> combattant.tirs();
            case 5 -> determinerEtat(combattant);
            case 6 -> combattant.type();
            default -> null;
        };
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        fireTableDataChanged();
    }

    /**
     * Crée un composant d'affichage prêt à l'emploi (JTable enrobée dans un JScrollPane).
     *
     * @param plateau le plateau à adapter
     * @return le JScrollPane contenant la table configurée
     */
    public static JScrollPane creerVueTable(Plateau plateau) {
        ModeleTableauCombattants modele = new ModeleTableauCombattants(plateau);
        JTable table = new JTable(modele);
        table.setFillsViewportHeight(true);
        return new JScrollPane(table);
    }

    private String determinerEtat(EtatCombattant combattant) {
        if (!combattant.estVivant() || combattant.energie() <= 0) {
            return "Éliminé";
        }
        if (plateau.combattantCourant()
                .map(courant -> courant.identifiant() == combattant.identifiant())
                .orElse(false)) {
            return combattant.aBouclier() ? "En jeu (Bouclier)" : "En train de jouer";
        }
        if (combattant.aBouclier()) {
            return "Bouclier actif";
        }
        return "Prêt";
    }
}
