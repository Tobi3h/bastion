package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.plateau.Plateau;

/**
 * Texte de la barre d'état : tour en cours, joueur qui a la main, ou résultat final.
 */
public final class ResumePartie {

    private ResumePartie() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * Décrit l'état de la partie en une ligne.
     *
     * @param plateau la partie (réelle ou vue d'un joueur)
     * @return un texte prêt à afficher
     */
    public static String decrire(Plateau plateau) {
        if (plateau.estTerminee()) {
            String resultat = plateau.vainqueur()
                    .map(v -> "vainqueur : " + v.nom())
                    .orElse("égalité");
            return "Partie terminée (tour " + plateau.numeroTour() + ") — " + resultat;
        }
        String joueur = plateau.combattantCourant().map(EtatCombattant::nom).orElse("personne");
        return "Tour " + plateau.numeroTour() + " — au tour de " + joueur;
    }
}
