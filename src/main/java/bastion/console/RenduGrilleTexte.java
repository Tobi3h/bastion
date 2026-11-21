package bastion.console;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.util.Optional;

/**
 * Générateur de rendu textuel (ASCII) pour afficher la grille et les combattants dans la console (US23).
 */
public final class RenduGrilleTexte {

    private RenduGrilleTexte() {
        // Classe utilitaire : pas d'instanciation
    }

    /**
     * Génère l'affichage textuel complet d'un plateau (grille avec coordonnées et liste des combattants).
     *
     * @param plateau le plateau de jeu à restituer
     * @return chaîne de caractères prête à être affichée dans la console
     */
    public static String afficher(Plateau plateau) {
        StringBuilder sb = new StringBuilder();

        // En-tête des colonnes (lettres A, B, C...)
        sb.append("   ");
        for (int c = 0; c < plateau.nombreColonnes(); c++) {
            sb.append(Position.libelleColonne(c)).append(" ");
        }
        sb.append(System.lineSeparator());

        // Lignes de la grille
        for (int l = 0; l < plateau.nombreLignes(); l++) {
            // Numéro de ligne (1, 2, ..., cadré à droite sur 2 caractères)
            int numeroLigne = l + 1;
            if (numeroLigne < 10) {
                sb.append(" ");
            }
            sb.append(numeroLigne).append(" ");

            // Contenu de chaque case
            for (int c = 0; c < plateau.nombreColonnes(); c++) {
                Position p = new Position(l, c);
                var combattantOpt = plateau.combattantEn(p);

                if (combattantOpt.isPresent()) {
                    sb.append(combattantOpt.get().identifiant()).append(" ");
                } else if (plateau.estMur(p)) {
                    sb.append("# ");
                } else if (enginEn(plateau, p).isPresent()) {
                    // m / b : mine ou bombe cachée ; M / B : visible de tous
                    EtatEngin engin = enginEn(plateau, p).get();
                    char lettre = engin.estBombe() ? 'b' : 'm';
                    sb.append(engin.estVisiblePar(Integer.MIN_VALUE) ? Character.toUpperCase(lettre) : lettre)
                            .append(" ");
                } else if (plateau.aPastille(p)) {
                    sb.append("+ ");
                } else {
                    sb.append(". ");
                }
            }
            sb.append(System.lineSeparator());
        }

        // Liste des combattants sous la grille
        sb.append(System.lineSeparator());
        for (EtatCombattant combattant : plateau.combattants()) {
            sb.append("[").append(combattant.identifiant()).append("] ")
              .append(combattant.nom()).append(" : ")
              .append(combattant.energie()).append(" PE | ")
              .append("mines ").append(combattant.mines()).append(" | ")
              .append("bombes ").append(combattant.bombes()).append(" | ")
              .append("tirs ").append(combattant.tirs());

            if (!combattant.estVivant() || combattant.energie() <= 0) {
                sb.append(" (ÉLIMINÉ)");
            } else if (combattant.aBouclier()) {
                sb.append(" (BOUCLIER ACTIF)");
            }
            sb.append(System.lineSeparator());
        }

        return sb.toString();
    }

    private static Optional<EtatEngin> enginEn(Plateau plateau, Position p) {
        return plateau.engins().stream().filter(e -> e.position().equals(p)).findFirst();
    }
}
