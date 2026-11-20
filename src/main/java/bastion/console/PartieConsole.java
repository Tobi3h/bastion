package bastion.console;

import bastion.config.ChargeurConfiguration;
import bastion.config.ConfigurationJeu;
import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.combattant.Combattant;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.combattant.FabriqueColosse;
import bastion.modele.combattant.FabriqueSoldat;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.BouclierExpire;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.PartieCommencee;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TourCommence;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Moteur d'exécution en mode console (US23).
 *
 * <p>Permet d'exécuter et d'observer une partie complète en ligne de commande,
 * avec affichage textuel de la grille et gestion des commandes (suivante, tour, fin).
 * N'utilise aucune classe Swing.
 */
public final class PartieConsole implements EcouteurPartie {

    private final Partie partie;
    private final Scanner scanner;
    private final PrintStream sortie;

    /**
     * Crée une session console branchée sur l'entrée et la sortie standard.
     *
     * @param partie la partie de jeu à piloter
     */
    public PartieConsole(Partie partie) {
        this(partie, System.in, System.out);
    }

    /**
     * Crée une session console en injectant les flux d'entrée et de sortie (idéal pour les tests).
     *
     * @param partie la partie à piloter
     * @param entree flux d'entrée utilisateur
     * @param sortie flux de sortie texte
     */
    public PartieConsole(Partie partie, InputStream entree, PrintStream sortie) {
        this.partie = Objects.requireNonNull(partie, "partie");
        this.scanner = new Scanner(Objects.requireNonNull(entree, "entree"));
        this.sortie = Objects.requireNonNull(sortie, "sortie");
        this.partie.ajouterEcouteur(this);
    }

    /**
     * Crée une partie par défaut prête à jouer pour le mode console.
     *
     * @return instance configurée de PartieConsole
     */
    public static PartieConsole creerPartieParDefaut() {
        ConfigurationJeu config = ChargeurConfiguration.charger();
        Grille grille = new Grille(config.getHauteurGrille(), config.getLargeurGrille());

        // Quelques murs et pastilles
        grille.placerMur(new Position(2, 3));
        grille.placerMur(new Position(3, 3));
        grille.placerMur(new Position(4, 5));
        grille.ajouterPastille(new Position(1, 4), 10);
        grille.ajouterPastille(new Position(5, 2), 10);

        Combattant c1 = new FabriqueColosse().recruter(1, "Atlas", new Position(0, 0));
        Combattant c2 = new FabriqueSoldat().recruter(2, "Lyra",
                new Position(grille.nombreLignes() - 1, grille.nombreColonnes() - 1));

        Partie partie = new Partie(grille, List.of(c1, c2), new OrdreFixe(),
                                   config.getNombreToursMax(), config);
        return new PartieConsole(partie);
    }

    /**
     * Lance la boucle interactive du mode console.
     */
    public void lancer() {
        partie.demarrer();
        afficherGrille();

        while (!partie.estTerminee()) {
            sortie.print("> (s=suivante, t=tour, f=fin, q=quitter) : ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String commande = scanner.nextLine().trim().toLowerCase();

            if ("q".equals(commande) || "quitter".equals(commande)) {
                sortie.println("Partie interrompue par l'utilisateur.");
                break;
            } else if ("f".equals(commande) || "fin".equals(commande)) {
                jouerJusquALaFin();
                break;
            } else if ("t".equals(commande) || "tour".equals(commande)) {
                jouerTourComplet();
                afficherGrille();
            } else {
                // Par défaut : action suivante ('s', 'suivante', ou entrée)
                jouerActionSuivante();
                afficherGrille();
            }
        }
    }

    /**
     * Joue l'action du combattant qui a la main.
     *
     * @return vrai si une action a pu être jouée
     */
    public boolean jouerActionSuivante() {
        if (partie.estTerminee()) {
            return false;
        }
        var acteurOpt = partie.combattantCourant();
        if (acteurOpt.isEmpty()) {
            return false;
        }
        EtatCombattant acteur = acteurOpt.get();
        Action coup = choisirCoup(acteur);
        return partie.jouer(coup);
    }

    /**
     * Joue toutes les actions nécessaires pour finir le tour en cours.
     */
    public void jouerTourComplet() {
        int tourInitial = partie.numeroTour();
        while (!partie.estTerminee() && partie.numeroTour() == tourInitial) {
            jouerActionSuivante();
        }
    }

    /**
     * Avance automatiquement toutes les actions jusqu'à la fin de la partie.
     */
    public void jouerJusquALaFin() {
        while (!partie.estTerminee()) {
            jouerActionSuivante();
        }
    }

    /**
     * Affiche l'état courant de la grille et des combattants.
     */
    public void afficherGrille() {
        sortie.println();
        sortie.print(RenduGrilleTexte.afficher(partie));
    }

    private Action choisirCoup(EtatCombattant acteur) {
        // Tente de se déplacer vers une case libre
        for (Direction d : Direction.values()) {
            Deplacer coup = new Deplacer(d);
            if (coup.estPermise(partie, acteur)) {
                return coup;
            }
        }
        // Sinon tente d'activer son bouclier
        ActiverBouclier bouclier = new ActiverBouclier();
        if (bouclier.estPermise(partie, acteur)) {
            return bouclier;
        }
        // Sinon attend
        return new Passer();
    }

    @Override
    public void evenementSurvenu(Evenement evenement) {
        if (evenement instanceof TourCommence tc) {
            sortie.println("· — Tour " + tc.numero() + " —");
        } else if (evenement instanceof TourDuCombattant tdc) {
            sortie.println("· Au tour de " + tdc.combattant().nom());
        } else if (evenement instanceof CombattantDeplace cd) {
            sortie.println("· " + cd.combattant().nom() + " se déplace en " + cd.arrivee().libelle());
        } else if (evenement instanceof PastilleRamassee pr) {
            sortie.println("· " + pr.combattant().nom() + " ramasse une pastille en "
                    + pr.position().libelle() + " (+" + pr.energie() + " PE)");
        } else if (evenement instanceof BouclierActive ba) {
            sortie.println("· " + ba.combattant().nom() + " active son bouclier");
        } else if (evenement instanceof BouclierExpire be) {
            sortie.println("· Le bouclier de " + be.combattant().nom() + " expire");
        } else if (evenement instanceof CombattantAPasse cp) {
            sortie.println("· " + cp.combattant().nom() + " attend");
        } else if (evenement instanceof CombattantElimine ce) {
            sortie.println("· " + ce.combattant().nom() + " est éliminé !");
        } else if (evenement instanceof ActionImpossible ai) {
            sortie.println("· " + ai.combattant().nom() + " : action impossible");
        } else if (evenement instanceof PartieTerminee pt) {
            sortie.println("· Fin de partie au tour " + pt.nombreTours() + " !");
            if (pt.vainqueur().isPresent()) {
                sortie.println("· Victoire de " + pt.vainqueur().get().nom() + " !");
            } else {
                sortie.println("· Match nul !");
            }
        } else if (evenement instanceof PartieCommencee) {
            sortie.println("· La bataille commence !");
        }
    }
}
