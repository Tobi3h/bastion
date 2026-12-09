package bastion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.config.ConfigurationJeu;
import bastion.config.JoueurConfigure;
import bastion.match.HumanPilot;
import bastion.match.Match;
import bastion.modele.combattant.EtatCombattant;
import bastion.modele.combattant.FabriqueColosse;
import bastion.modele.combattant.FabriqueSapeur;
import bastion.modele.grille.Position;
import bastion.modele.plateau.Plateau;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Exemple de test JUnit 5 : il sert de modèle pour écrire les autres.
 *
 * <p>Un test suit toujours le même schéma : préparer, agir, vérifier.
 */
class MainTest {

    private static final ConfigurationJeu CONFIG = ConfigurationJeu.creerParDefaut();

    @Test
    void leMessageAccueilContientLeNomDuJeu() {
        // Agir
        String message = Main.messageAccueil();

        // Vérifier
        assertTrue(message.contains("Bastion"), "Le message doit citer le nom du jeu");
    }

    @Test
    void lePlateauALaTailleDeLaConfiguration() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();

        assertEquals(CONFIG.getHauteurGrille(), plateau.nombreLignes());
        assertEquals(CONFIG.getLargeurGrille(), plateau.nombreColonnes());
    }

    @Test
    void lesCombattantsSontPlacesSurDesCasesLibresDifferentes() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();
        List<EtatCombattant> combattants = plateau.combattants();

        assertEquals(CONFIG.getNombreJoueurs(), combattants.size());
        Set<Position> cases = new HashSet<>();
        for (EtatCombattant combattant : combattants) {
            assertFalse(plateau.estMur(combattant.position()), combattant.nom() + " est sur un mur");
            assertTrue(cases.add(combattant.position()), "deux combattants sur la même case");
        }
    }

    @Test
    void laPartieEstDemarreeEtUnCombattantALaMain() {
        Plateau plateau = Main.creerMatch(CONFIG, 1).plateau();

        assertTrue(plateau.combattantCourant().isPresent());
    }

    @Test
    void laMemeGraineDonneLaMemeCarte() {
        Plateau a = Main.creerMatch(CONFIG, 42).plateau();
        Plateau b = Main.creerMatch(CONFIG, 42).plateau();

        for (int ligne = 0; ligne < a.nombreLignes(); ligne++) {
            for (int colonne = 0; colonne < a.nombreColonnes(); colonne++) {
                Position p = new Position(ligne, colonne);
                assertEquals(a.estMur(p), b.estMur(p));
                assertEquals(a.aPastille(p), b.aPastille(p));
            }
        }
        assertEquals(a.combattants().stream().map(EtatCombattant::position).toList(),
                b.combattants().stream().map(EtatCombattant::position).toList());
    }

    @Test
    void lesRobotsJouentLaPartieJusquAuBout() {
        Match match = Main.creerMatch(CONFIG, 7);

        match.jouerJusquALaFin();

        assertTrue(match.estTerminee());
    }

    @Test
    void leNombreDeJoueursVientDeLaConfigurationEtChacunALaSienneDeCase() {
        for (int nombre : new int[] {2, 6, 8, 12}) {
            Plateau plateau = Main.creerMatch(CONFIG.avecNombreJoueurs(nombre), 3).plateau();
            List<EtatCombattant> combattants = plateau.combattants();

            assertEquals(nombre, combattants.size());
            Set<Position> cases = new HashSet<>();
            for (EtatCombattant c : combattants) {
                assertFalse(plateau.estMur(c.position()), c.nom() + " est sur un mur");
                assertTrue(cases.add(c.position()), "deux combattants sur la même case");
            }
        }
    }

    @Test
    void unePartieAHuitJoueursVaJusquAuBout() {
        Match match = Main.creerMatch(CONFIG.avecNombreJoueurs(8), 11);

        match.jouerJusquALaFin();

        assertTrue(match.estTerminee());
    }

    @Test
    void lesCombattantsSontRecrutesParLesFabriquesATourDeRole() {
        List<String> types = Main.creerMatch(CONFIG.avecNombreJoueurs(5), 3).plateau().combattants().stream()
                .map(EtatCombattant::type).toList();

        assertEquals(List.of("Colosse", "Tireur d'élite", "Sapeur", "Soldat", "Colosse"), types);
    }

    /** Une configuration par défaut avec une autre taille de grille. */
    private static ConfigurationJeu grille(int largeur, int hauteur) {
        ConfigurationJeu d = CONFIG;
        return new ConfigurationJeu(largeur, hauteur, d.getNombreToursMax(), d.getCoutDeplacement(),
                d.getCoutBouclier(), d.getDegatsTir(), d.getPorteeTir(), d.getDegatsBombe(), d.getDelaiBombe(),
                d.getDegatsMine(), d.getEnergieInitiale(), d.getMinesInitiales(), d.getBombesInitiales(),
                d.getTirsInitiaux());
    }

    @Test
    void uneGrillePetitePourLeNombreDeJoueursNeFaitPasPlanterLeJeu() {
        int[][] cas = {{8, 8, 8}, {8, 6, 6}, {4, 3, 3}, {2, 2, 2}, {8, 4, 4}};
        for (int[] c : cas) {
            for (long graine = 0; graine < 20; graine++) {
                Plateau plateau = Main.creerMatch(grille(c[1], c[2]).avecNombreJoueurs(c[0]), graine).plateau();

                assertEquals(c[0], plateau.combattants().size(), c[0] + " joueurs sur " + c[1] + "x" + c[2]);
                Set<Position> cases = new HashSet<>();
                for (EtatCombattant combattant : plateau.combattants()) {
                    assertFalse(plateau.estMur(combattant.position()));
                    assertTrue(cases.add(combattant.position()));
                }
            }
        }
    }

    @Test
    void auDelaDeHuitJoueursChacunGardeUnNomDifferent() {
        List<String> noms = Main.creerMatch(CONFIG.avecNombreJoueurs(12), 5).plateau().combattants().stream()
                .map(EtatCombattant::nom).toList();

        assertEquals(12, new HashSet<>(noms).size(), noms.toString());
    }

    @Test
    void leJoueurHumainChoisitSonTypeLesRobotsGardentLeurRotation() {
        Plateau plateau = Main.creerMatch(CONFIG, 3, new HumanPilot(), new FabriqueSapeur()).plateau();
        List<String> types = plateau.combattants().stream().map(EtatCombattant::type).toList();

        assertEquals(List.of("Sapeur", "Tireur d'élite", "Sapeur", "Soldat"), types);
    }

    @Test
    void lesTypesSeLisentParLeurNom() {
        assertEquals("Sapeur", Main.fabriqueNommee("sapeur").orElseThrow().profil().nomType());
        assertEquals("Tireur d'élite", Main.fabriqueNommee("tireur").orElseThrow().profil().nomType());
        assertTrue(Main.fabriqueNommee("dragon").isEmpty());
    }

    @Test
    void leMessageDAccueilDitSiUnHumainJoue() {
        assertTrue(Main.messageAccueil(true).contains("contre les robots"));
        assertTrue(Main.messageAccueil(false).contains("entre robots"));
    }

    @Test
    void leJoueurHumainJoueSousLeNomQuIlAChoisi() {
        Plateau plateau = Main.creerMatch(CONFIG, 3, new HumanPilot(), new FabriqueColosse(), "Tobi").plateau();

        assertEquals("Tobi", plateau.combattants().get(0).nom());
        assertEquals("Nova", plateau.combattants().get(1).nom());
    }

    @Test
    void unNomVideTropLongOuDejaPrisEstCorrige() {
        assertEquals("Atlas", Main.nomDuJoueur("   "));
        assertEquals("Atlas", Main.nomDuJoueur(null));
        assertTrue(Main.nomDuJoueur("Un nom vraiment beaucoup trop long").length() <= 16);
        assertEquals("Nova (toi)", Main.nomDuJoueur("Nova"));
        assertEquals("Tobi", Main.nomDuJoueur("  Tobi "));
    }

    @Test
    void lOptionTournoiAfficheLesResultatsDesStrategiesChoisies() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        PrintStream avant = System.out;
        System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));
        try {
            Main.main(new String[] {"--tournoi", "4", "chasseur,aleatoire", "7"});
        } finally {
            System.setOut(avant);
        }
        String texte = sortie.toString(StandardCharsets.UTF_8);
        assertTrue(texte.contains("(4 parties)"), texte);
        assertTrue(texte.contains("Chasseur"), texte);
        assertTrue(texte.contains("Aleatoire"), texte);
    }

    /** L'ordre de passage des combattants pendant les premiers tours d'un match. */
    private static List<String> ordreDesCoups(ConfigurationJeu config, long graine) {
        Match match = Main.creerMatch(config, graine);
        List<String> ordre = new java.util.ArrayList<>();
        match.plateau().ajouterEcouteur(e -> {
            if (e instanceof bastion.modele.evenement.TourDuCombattant t) {
                ordre.add(t.combattant().nom());
            }
        });
        for (int coup = 0; coup < 24 && !match.estTerminee(); coup++) {
            match.etape();
        }
        return ordre;
    }

    @Test
    void enOrdreFixeLesCombattantsJouentToujoursDansLeMemeOrdre() {
        List<String> ordre = ordreDesCoups(CONFIG, 4);

        assertEquals(List.of("Nova", "Orion", "Lyra", "Atlas"), ordre.subList(0, 4));
        assertEquals(ordre.subList(0, 4), ordre.subList(4, 8));
    }

    @Test
    void enOrdreAleatoireLOrdreChangeDUnTourALAutreEtResteRejouable() {
        ConfigurationJeu aleatoire = CONFIG.avecOrdreAleatoire(true);
        List<String> ordre = ordreDesCoups(aleatoire, 4);

        Set<List<String>> ordresDesTours = new HashSet<>();
        for (int debut = 0; debut + 4 <= 20; debut += 4) {
            ordresDesTours.add(ordre.subList(debut, debut + 4));
        }
        assertTrue(ordresDesTours.size() > 1, "l'ordre doit varier : " + ordre);
        assertEquals(ordre, ordreDesCoups(aleatoire, 4), "même graine, même partie");
    }

    @Test
    void lesJoueursDuParametrageGardentLeurNomTypeEtPilote() {
        ConfigurationJeu config = CONFIG.avecJoueurs(List.of(
                new JoueurConfigure("Ada", "tireur", "chasseur"),
                new JoueurConfigure("Linus", "colosse", "humain"),
                new JoueurConfigure("Grace", "sapeur", "aleatoire")));
        Match match = Main.creerMatch(config, 5);

        List<String> noms = match.plateau().combattants().stream().map(EtatCombattant::nom).toList();
        List<String> types = match.plateau().combattants().stream().map(EtatCombattant::type).toList();
        assertEquals(List.of("Ada", "Linus", "Grace"), noms);
        assertEquals(List.of("Tireur d'élite", "Colosse", "Sapeur"), types);
        assertTrue(match.pilote(2) instanceof HumanPilot);
        assertFalse(match.pilote(1) instanceof HumanPilot);
    }

    @Test
    void sansHumainsChaqueHumainDevientUnRobot() {
        ConfigurationJeu config = CONFIG.avecJoueurs(List.of(
                new JoueurConfigure("Ada", "tireur", "humain"),
                new JoueurConfigure("Grace", "sapeur", "aleatoire")));
        assertTrue(Main.sansHumains(config).getJoueurs().stream().noneMatch(JoueurConfigure::estHumain));
    }

    @Test
    void lesStrategiesSeLisentParLeurNom() {
        assertTrue(Main.strategieNommee("Chasseur", CONFIG).isPresent());
        assertTrue(Main.strategieNommee("tacticien", CONFIG).isPresent());
        assertTrue(Main.strategieNommee("humain", CONFIG).isEmpty());
    }
}
