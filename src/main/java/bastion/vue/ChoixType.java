package bastion.vue;

import bastion.modele.combattant.FabriqueCombattant;
import bastion.modele.combattant.ProfilCombattant;
import java.awt.BorderLayout;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * La petite fenêtre où le joueur humain saisit son nom et choisit son type de combattant au début
 * d'une partie.
 */
public final class ChoixType {

    private ChoixType() {
    }

    /**
     * Le choix du joueur.
     *
     * @param nom  le nom saisi (peut être vide)
     * @param type la fabrique du type choisi
     */
    public record Choix(String nom, FabriqueCombattant type) {
    }

    /**
     * Demande au joueur son nom et son type de combattant.
     *
     * @param types      les types proposés
     * @param nomPropose le nom déjà inscrit dans le champ
     * @return le choix, ou vide si la fenêtre est fermée sans choisir
     */
    public static Optional<Choix> demander(List<FabriqueCombattant> types, String nomPropose) {
        String[] noms = types.stream().map(f -> f.profil().nomType()).toArray(String[]::new);
        StringBuilder tableau = new StringBuilder("<html><b>Choisis ton combattant</b><br><br><table>");
        tableau.append("<tr><td></td><td>Énergie</td><td>Mines</td><td>Bombes</td><td>Tirs</td></tr>");
        for (FabriqueCombattant type : types) {
            tableau.append(ligne(type.profil()));
        }
        tableau.append("</table></html>");

        JTextField champNom = new JTextField(nomPropose, 16);
        JPanel ligneNom = new JPanel(new BorderLayout(8, 0));
        ligneNom.add(new JLabel("Ton nom :"), BorderLayout.WEST);
        ligneNom.add(champNom, BorderLayout.CENTER);
        JPanel contenu = new JPanel(new BorderLayout(0, 12));
        contenu.add(ligneNom, BorderLayout.NORTH);
        contenu.add(new JLabel(tableau.toString()), BorderLayout.CENTER);
        contenu.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JOptionPane panneau = new JOptionPane(contenu, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION,
                null, noms, noms[0]);
        JDialog fenetre = panneau.createDialog("Bastion — ton combattant");
        fenetre.setLocationRelativeTo(null);              // au milieu de l'écran
        fenetre.setVisible(true);
        fenetre.dispose();
        int choix = Arrays.asList(noms).indexOf(panneau.getValue());
        return choix >= 0 ? Optional.of(new Choix(champNom.getText(), types.get(choix))) : Optional.empty();
    }

    /**
     * Une ligne du tableau des types.
     *
     * @param p le profil d'un type
     * @return la ligne HTML
     */
    static String ligne(ProfilCombattant p) {
        return "<tr><td><b>" + p.nomType() + "</b></td><td>" + p.energie() + "</td><td>" + p.mines() + "</td><td>"
                + p.bombes() + "</td><td>" + p.tirs() + "</td></tr>";
    }
}
