package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.partie.ProxyPlateauJoueur;
import bastion.modele.plateau.Plateau;
import java.awt.Color;
import java.util.Optional;

/**
 * Le grand message affiché sur le plateau quand la partie se termine, ou quand le joueur de cette
 * fenêtre est éliminé.
 *
 * <p>L'arbitre voit le vainqueur ; chaque joueur voit son propre résultat : « Victoire ! »,
 * « Défaite » ou « Éliminé ». On reconnaît la fenêtre d'un joueur à son proxy.
 *
 * @param titre     le grand texte
 * @param sousTitre la ligne en dessous
 * @param couleur   la couleur du titre
 * @param finDePartie vrai si la partie est terminée (le plateau est alors assombri)
 */
public record MessageFin(String titre, String sousTitre, Color couleur, boolean finDePartie) {

    /**
     * Le message à afficher sur ce plateau, s'il y en a un.
     *
     * @param plateau la partie (arbitre) ou le proxy d'un joueur
     * @return le message, ou vide pendant la partie
     */
    public static Optional<MessageFin> pour(Plateau plateau) {
        Optional<EtatCombattant> moi = plateau instanceof ProxyPlateauJoueur proxy
                ? plateau.combattants().stream().filter(c -> c.identifiant() == proxy.identifiantJoueur()).findFirst()
                : Optional.empty();
        String tours = "Partie terminée au tour " + plateau.numeroTour();
        if (plateau.estTerminee()) {
            Optional<EtatCombattant> vainqueur = plateau.vainqueur();
            if (vainqueur.isEmpty()) {
                return Optional.of(new MessageFin("Égalité", tours, Theme.TEXTE, true));
            }
            EtatCombattant gagnant = vainqueur.get();
            if (moi.isEmpty()) {           // l'arbitre
                return Optional.of(new MessageFin("Victoire de " + gagnant.nom(), tours,
                        Theme.couleurJoueur(gagnant.identifiant()), true));
            }
            return Optional.of(moi.get().identifiant() == gagnant.identifiant()
                    ? new MessageFin("Victoire !", "Tu es le dernier debout · " + tours, Theme.VERT, true)
                    : new MessageFin("Défaite", "Victoire de " + gagnant.nom(), Theme.DANGER, true));
        }
        boolean elimine = moi.map(c -> !c.estVivant() || c.energie() <= 0).orElse(false);
        return elimine
                ? Optional.of(new MessageFin("Éliminé", "La partie continue sans toi", Theme.DANGER, false))
                : Optional.empty();
    }
}
