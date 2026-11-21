package bastion.match;

import bastion.config.ConfigurationJeu;
import bastion.modele.combattant.CombattantBase;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.generation.GenerateurAleatoire;
import bastion.modele.generation.GridGenerator;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Organise et exécute un tournoi opposant plusieurs stratégies de robots sur un grand nombre de
 * parties sans affichage graphique.
 *
 * <p>À chaque partie, les positions de départ sont décalées circulairement afin que l'ordre de
 * passage du premier tour ne favorise pas toujours le même concurrent.
 */
public final class Tournoi {

    private static final int TOURS_MAX_DEFAUT = 100;
    private static final int MURS_DEFAUT = 10;
    private static final int PASTILLES_DEFAUT = 6;
    private static final int ENERGIE_PASTILLE_DEFAUT = 5;
    private static final int DISTANCE_DEPARTS_DEFAUT = 3;
    private static final int MINES_DEFAUT = 2;
    private static final int BOMBES_DEFAUT = 2;
    private static final int TIRS_DEFAUT = 5;

    private final ConfigurationJeu configuration;
    private final GridGenerator generateurGrille;
    private final int toursMax;

    /**
     * Crée un tournoi avec les paramètres par défaut de génération de carte.
     *
     * @param configuration configuration des règles du jeu
     */
    public Tournoi(ConfigurationJeu configuration) {
        this(configuration,
                new GenerateurAleatoire(
                        MURS_DEFAUT, PASTILLES_DEFAUT, ENERGIE_PASTILLE_DEFAUT, DISTANCE_DEPARTS_DEFAUT),
                TOURS_MAX_DEFAUT);
    }

    /**
     * Crée un tournoi entièrement paramétré.
     *
     * @param configuration    configuration des règles du jeu
     * @param generateurGrille stratégie de remplissage initial de la grille
     * @param toursMax         nombre maximal de tours par partie
     */
    public Tournoi(ConfigurationJeu configuration, GridGenerator generateurGrille, int toursMax) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.generateurGrille = Objects.requireNonNull(generateurGrille, "generateurGrille");
        if (toursMax <= 0) {
            throw new IllegalArgumentException("toursMax doit être strictement positif");
        }
        this.toursMax = toursMax;
    }

    /**
     * Fait s'affronter les participants sur {@code nombreParties} parties successives.
     *
     * @param participants   liste d'au moins 2 concurrents
     * @param nombreParties  nombre de parties à simuler (strictement positif)
     * @param graineInitiale graine permettant de reproduire exactement le tournoi
     * @return le bilan statistique du tournoi
     */
    public ResultatTournoi jouer(List<ParticipantTournoi> participants, int nombreParties, long graineInitiale) {
        Objects.requireNonNull(participants, "participants");
        if (participants.size() < 2) {
            throw new IllegalArgumentException("il faut au moins 2 participants pour un tournoi");
        }
        if (nombreParties <= 0) {
            throw new IllegalArgumentException("nombreParties doit être strictement positif");
        }

        Map<String, Integer> victoires = new LinkedHashMap<>();
        for (ParticipantTournoi participant : participants) {
            if (victoires.putIfAbsent(participant.nom(), 0) != null) {
                throw new IllegalArgumentException("nom de participant en double : " + participant.nom());
            }
        }

        int matchsNuls = 0;
        Random hasardTournoi = new Random(graineInitiale);

        for (int numeroPartie = 0; numeroPartie < nombreParties; numeroPartie++) {
            long grainePartie = hasardTournoi.nextLong();
            Optional<String> nomVainqueur = jouerUnePartie(participants, numeroPartie, grainePartie);
            if (nomVainqueur.isPresent()) {
                String gagnant = nomVainqueur.get();
                victoires.put(gagnant, victoires.get(gagnant) + 1);
            } else {
                matchsNuls++;
            }
        }

        return new ResultatTournoi(nombreParties, victoires, matchsNuls);
    }

    private Optional<String> jouerUnePartie(List<ParticipantTournoi> participants, int decalage, long grainePartie) {
        Random hasardPartie = new Random(grainePartie);
        Grille grille = new Grille(configuration.getHauteurGrille(), configuration.getLargeurGrille());
        int nbJoueurs = participants.size();
        List<Position> departs = generateurGrille.generer(grille, nbJoueurs, hasardPartie);

        List<CombattantBase> combattants = new ArrayList<>(nbJoueurs);
        Map<Integer, Pilote> pilotes = new HashMap<>();
        Map<Integer, String> nomsParId = new HashMap<>();

        for (int place = 0; place < nbJoueurs; place++) {
            ParticipantTournoi participant = participants.get((place + decalage) % nbJoueurs);
            int identifiant = place + 1;
            CombattantBase combattant = new CombattantBase(
                    identifiant,
                    participant.nom(),
                    departs.get(place),
                    configuration.getEnergieInitiale(),
                    MINES_DEFAUT,
                    BOMBES_DEFAUT,
                    TIRS_DEFAUT);
            combattants.add(combattant);
            nomsParId.put(identifiant, participant.nom());
            pilotes.put(identifiant, new PiloteRobot(
                    participant.fabriqueStrategie().get(),
                    new Random(hasardPartie.nextLong())));
        }

        Partie partie = new Partie(grille, combattants, new OrdreFixe(), toursMax, configuration);
        partie.demarrer();
        Match match = new Match(partie, pilotes);

        Optional<EtatCombattant> vainqueur = match.jouerJusquALaFin();
        return vainqueur.map(c -> nomsParId.get(c.identifiant()));
    }
}