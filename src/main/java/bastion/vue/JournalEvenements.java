package bastion.vue;

import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.MunitionsEpuisees;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.TourCommence;
import bastion.vue.animation.Effet;
import bastion.vue.animation.SuiviPartie;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.text.BadLocationException;

/**
 * Journal de la partie : une ligne par événement ou effet remarquable, la plus récente en bas.
 */
public final class JournalEvenements extends JPanel implements SuiviPartie.Observateur {

    private static final long serialVersionUID = 1L;
    private static final int LIGNES_MAX = 300;

    private final JTextArea texte = new JTextArea();

    /**
     * Crée le journal.
     *
     * @param suivi le suivi de la partie
     * @throws NullPointerException si le suivi est nul
     */
    public JournalEvenements(SuiviPartie suivi) {
        super(new BorderLayout());
        Objects.requireNonNull(suivi, "suivi").abonner(this);
        texte.setEditable(false);
        texte.setFocusable(false);
        texte.setBackground(Theme.CARTE);
        texte.setForeground(Theme.TEXTE);
        texte.setFont(Theme.police(java.awt.Font.PLAIN, 12.5f));
        texte.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane defilement = new JScrollPane(texte);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        defilement.getViewport().setBackground(Theme.CARTE);
        add(defilement, BorderLayout.CENTER);
        setOpaque(false);
        setPreferredSize(new Dimension(270, 200));
    }

    @Override
    public void changement(Evenement evenement, List<Effet> effets) {
        String ligne = decrire(evenement);
        if (!ligne.isEmpty()) {
            ajouter(ligne);
        }
        for (Effet effet : effets) {
            if (!effet.texte().isEmpty()) {
                ajouter("  " + effet.texte());
            }
        }
    }

    private static String decrire(Evenement evenement) {
        return switch (evenement) {
            case PartieCommencee e -> "La partie commence";
            case TourCommence e -> "— Tour " + e.numero() + " —";
            case CombattantAPasse e -> e.combattant().nom() + " attend";
            case ActionImpossible e -> e.raison();
            case MunitionsEpuisees e -> e.combattant().nom() + " n'a plus de " + e.arme();
            case PartieTerminee e -> e.vainqueur().map(v -> "Fin : " + v.nom() + " gagne").orElse("Fin : égalité");
            default -> "";
        };
    }

    private void ajouter(String ligne) {
        texte.append(ligne + "\n");
        if (texte.getLineCount() > LIGNES_MAX) {
            try {
                texte.replaceRange("", 0, texte.getLineEndOffset(texte.getLineCount() - LIGNES_MAX - 1));
            } catch (BadLocationException e) {
                texte.setText("");
            }
        }
        texte.setCaretPosition(texte.getDocument().getLength());
    }
}
