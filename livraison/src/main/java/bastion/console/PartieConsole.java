package bastion.console;

import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.modele.action.Action;
import bastion.modele.action.ActiverBouclier;
import bastion.modele.action.Deplacer;
import bastion.modele.action.Passer;
import bastion.modele.action.PoserEngin;
import bastion.modele.action.Tirer;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.evenement.ActionImpossible;
import bastion.modele.evenement.BouclierActive;
import bastion.modele.evenement.BouclierExpire;
import bastion.modele.evenement.CombattantAPasse;
import bastion.modele.evenement.CombattantDeplace;
import bastion.modele.evenement.CombattantElimine;
import bastion.modele.evenement.CombattantTouche;
import bastion.modele.evenement.EcouteurPartie;
import bastion.modele.evenement.EnginPose;
import bastion.modele.evenement.Evenement;
import bastion.modele.evenement.Explosion;
import bastion.modele.evenement.MunitionsEpuisees;
import bastion.modele.evenement.PartieTerminee;
import bastion.modele.evenement.PastilleRamassee;
import bastion.modele.evenement.TirEffectue;
import bastion.modele.evenement.TourCommence;
import bastion.modele.evenement.TourDuCombattant;
import bastion.modele.grille.Direction;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

/**
 * Le mode console (US23) : <b>la même partie et les mêmes robots</b> que la fenêtre, affichés en
 * texte. C'est la preuve que le modèle ne dépend pas de Swing.
 *
 * <p>Sans humain, on fait avancer les robots (s = coup suivant, t = tour, f = fin). Avec un humain,
 * il pilote le combattant n° 1 et tape ses coups ; il voit la partie à travers son proxy, donc sans
 * les engins cachés des autres.
 */
public final class PartieConsole implements EcouteurPartie {

    /** Le combattant piloté par l'humain, comme dans la fenêtre. */
    public static final int IDENTIFIANT_HUMAIN = 1;

    private static final String AIDE_HUMAIN = "haut | bas | gauche | droite | tir h | tir v | mine C4 [visible] | "
            + "bombe C4 [visible] | bouclier | passer | q";

    private final Match match;
    private final HumanPilot humain;
    private final Plateau vue;
    private final Scanner scanner;
    private final PrintStream sortie;

    /**
     * Prépare la console.
     *
     * @param match  la partie, déjà démarrée (celle de {@code Main.creerMatch})
     * @param humain le pilote du joueur humain (combattant n° 1), ou {@code null} pour n'avoir que des robots
     * @param entree d'où viennent les commandes
     * @param sortie où écrire
     */
    public PartieConsole(Match match, HumanPilot humain, InputStream entree, PrintStream sortie) {
        this.match = Objects.requireNonNull(match, "match");
        this.humain = humain;
        this.scanner = new Scanner(Objects.requireNonNull(entree, "entree"), "UTF-8");
        this.sortie = Objects.requireNonNull(sortie, "sortie");
        // l'humain ne voit que ce que son combattant a le droit de voir (proxy) ; sinon, on voit tout
        this.vue = humain != null ? match.vueDe(IDENTIFIANT_HUMAIN) : match.plateau();
        this.vue.ajouterEcouteur(this);
    }

    /** Joue la partie jusqu'au bout, ou jusqu'à la commande q. */
    public void lancer() {
        sortie.println("· La bataille commence !");
        afficherGrille();
        while (!match.estTerminee()) {
            boolean continuer = tourDeLHumain() ? demanderCoupHumain() : demanderCommandeRobots();
            if (!continuer) {
                sortie.println("Partie interrompue.");
                return;
            }
        }
    }

    private boolean tourDeLHumain() {
        return humain != null && match.plateau().combattantCourant()
                .map(c -> c.identifiant() == IDENTIFIANT_HUMAIN).orElse(false);
    }

    /** Les robots jouent : s = coup suivant, t = tour complet, f = jusqu'à la fin (ou au tour de l'humain). */
    private boolean demanderCommandeRobots() {
        sortie.print("> (s = coup suivant, t = tour, f = fin, q = quitter) : ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String commande = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
        switch (commande) {
            case "q", "quitter" -> {
                return false;
            }
            case "f", "fin" -> {
                while (!tourDeLHumain() && match.etape()) {
                    // chaque passage joue un coup
                }
            }
            case "t", "tour" -> {
                int tour = match.plateau().numeroTour();
                while (!tourDeLHumain() && match.plateau().numeroTour() == tour && match.etape()) {
                    // chaque passage joue un coup
                }
            }
            default -> match.etape();
        }
        afficherGrille();
        return true;
    }

    /** L'humain tape son coup ; il est vérifié sur sa vue, puis joué. */
    private boolean demanderCoupHumain() {
        EtatCombattant moi = match.plateau().combattantCourant().orElseThrow();
        sortie.print(moi.nom() + " > (" + AIDE_HUMAIN + ") : ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String ligne = scanner.nextLine().trim();
        if (ligne.equalsIgnoreCase("q") || ligne.equalsIgnoreCase("quitter")) {
            return false;
        }
        Optional<Action> coup = lireCoup(ligne);
        if (coup.isEmpty()) {
            sortie.println("Commande inconnue.");
        } else if (!coup.get().estPermise(vue, moi)) {
            sortie.println("Coup impossible : " + coup.get().decrire());
        } else {
            humain.proposer(coup.get());
            match.etape();                           // le coup de l'humain
            while (!match.estTerminee() && !tourDeLHumain() && match.etape()) {
                // puis les robots jouent jusqu'à ce que la main revienne à l'humain
            }
            afficherGrille();
        }
        return true;
    }

    private void afficherGrille() {
        sortie.println();
        sortie.print(RenduGrilleTexte.afficher(vue));
    }

    /**
     * Traduit une commande tapée en coup. Une mine ou une bombe est cachée, sauf si l'on ajoute
     * « visible ».
     *
     * @param ligne la commande, par exemple « tir h » ou « mine C4 visible »
     * @return le coup, ou vide si la commande n'est pas comprise
     */
    static Optional<Action> lireCoup(String ligne) {
        String[] mots = ligne.trim().toLowerCase(Locale.ROOT).split("\\s+");
        try {
            return Optional.of(switch (mots[0]) {
                case "haut" -> new Deplacer(Direction.HAUT);
                case "bas" -> new Deplacer(Direction.BAS);
                case "gauche" -> new Deplacer(Direction.GAUCHE);
                case "droite" -> new Deplacer(Direction.DROITE);
                case "tir" -> new Tirer(mots[1].startsWith("h"));
                case "mine", "bombe" -> new PoserEngin(lireCase(mots[1]), mots[0].equals("bombe"),
                        mots.length > 2 && mots[2].startsWith("vis"));
                case "bouclier" -> new ActiverBouclier();
                case "passer" -> new Passer();
                default -> throw new IllegalArgumentException(mots[0]);
            });
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    /** Lit une case écrite comme sur la grille : C4 = colonne C, ligne 4. */
    static Position lireCase(String texte) {
        String s = texte.toUpperCase(Locale.ROOT);
        int i = 0;
        int colonne = 0;
        while (i < s.length() && Character.isLetter(s.charAt(i))) {
            colonne = colonne * 26 + (s.charAt(i++) - 'A' + 1);
        }
        return new Position(Integer.parseInt(s.substring(i)) - 1, colonne - 1);
    }

    @Override
    public void evenementSurvenu(Evenement e) {
        String phrase = switch (e) {
            case TourCommence t -> "— Tour " + t.numero() + " —";
            case TourDuCombattant t -> "Au tour de " + t.combattant().nom();
            case CombattantDeplace d -> d.combattant().nom() + " se déplace en " + d.arrivee().libelle();
            case PastilleRamassee p -> p.combattant().nom() + " ramasse une pastille (+" + p.energie() + " PE)";
            case TirEffectue t -> t.tireur().nom() + " tire " + (t.horizontal() ? "à l'horizontale" : "à la verticale")
                    + (t.touches().isEmpty() ? " dans le vide" : "");
            case CombattantTouche t -> t.combattant().nom() + " perd " + t.degats() + " PE";
            case EnginPose p -> p.poseur().nom() + " pose " + (p.engin().estBombe() ? "une bombe" : "une mine")
                    + " en " + p.engin().position().libelle();
            case Explosion x -> (x.engin().estBombe() ? "Une bombe" : "Une mine") + " explose en "
                    + x.engin().position().libelle();
            case BouclierActive b -> b.combattant().nom() + " active son bouclier";
            case BouclierExpire b -> "Le bouclier de " + b.combattant().nom() + " expire";
            case CombattantAPasse p -> p.combattant().nom() + " attend";
            case CombattantElimine el -> el.combattant().nom() + " est éliminé !";
            case ActionImpossible a -> a.raison();
            case MunitionsEpuisees m -> m.combattant().nom() + " n'a plus de " + m.arme();
            case PartieTerminee f -> "Fin de partie au tour " + f.nombreTours() + " : "
                    + f.vainqueur().map(v -> "victoire de " + v.nom() + " !").orElse("match nul.");
            default -> null;
        };
        if (phrase != null) {
            sortie.println("· " + phrase);
        }
    }
}
