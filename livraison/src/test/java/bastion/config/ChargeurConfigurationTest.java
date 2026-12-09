package bastion.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests unitaires validant le chargement des réglages.
 */
class ChargeurConfigurationTest {

    @Test
    void testLectureProprietes() {
        ConfigurationJeu config = ChargeurConfiguration.charger();

        assertNotNull(config);
        assertEquals(15, config.getLargeurGrille());
        assertEquals(11, config.getHauteurGrille());
        assertEquals(150, config.getNombreToursMax());
        assertEquals(1, config.getCoutDeplacement());
        assertEquals(4, config.getCoutBouclier());
        assertEquals(18, config.getDegatsTir());
        assertEquals(5, config.getPorteeTir());
        assertEquals(35, config.getDegatsBombe());
        assertEquals(3, config.getDelaiBombe());
        assertEquals(30, config.getDegatsMine());
        assertEquals(110, config.getEnergieInitiale());
        assertEquals(3, config.getMinesInitiales());
        assertEquals(2, config.getBombesInitiales());
        assertEquals(9, config.getTirsInitiaux());
    }

    @Test
    void testValeursParDefaut() {
        ConfigurationJeu defaut = ConfigurationJeu.creerParDefaut();

        assertNotNull(defaut);
        assertEquals(ConfigurationJeu.LARGEUR_DEFAUT, defaut.getLargeurGrille());
        assertEquals(ConfigurationJeu.HAUTEUR_DEFAUT, defaut.getHauteurGrille());
        assertEquals(ConfigurationJeu.TOURS_MAX_DEFAUT, defaut.getNombreToursMax());
        assertEquals(ConfigurationJeu.MINES_INITIALES_DEFAUT, defaut.getMinesInitiales());
        assertEquals(ConfigurationJeu.BOMBES_INITIALES_DEFAUT, defaut.getBombesInitiales());
        assertEquals(ConfigurationJeu.TIRS_INITIAUX_DEFAUT, defaut.getTirsInitiaux());
    }

    @Test
    void testChargementAvecValeursInvalidesTexte() {
        String propertiesInvalides = """
            grille.largeur=abc
            tours.max=invalide
            combattant.energie_initiale=cent
            """;
        InputStream flux = new ByteArrayInputStream(propertiesInvalides.getBytes(StandardCharsets.UTF_8));
        ConfigurationJeu config = ChargeurConfiguration.charger(flux);

        assertNotNull(config);
        assertEquals(ConfigurationJeu.LARGEUR_DEFAUT, config.getLargeurGrille());
        assertEquals(ConfigurationJeu.TOURS_MAX_DEFAUT, config.getNombreToursMax());
        assertEquals(ConfigurationJeu.ENERGIE_DEFAUT, config.getEnergieInitiale());
    }

    @Test
    void testChargementAvecValeursNegativesOuTropBasses() {
        String propertiesInvalides = """
            grille.largeur=-5
            grille.hauteur=0
            tours.max=-10
            cout.deplacement=-1
            tir.portee=0
            combattant.energie_initiale=-20
            """;
        InputStream flux = new ByteArrayInputStream(propertiesInvalides.getBytes(StandardCharsets.UTF_8));
        ConfigurationJeu config = ChargeurConfiguration.charger(flux);

        assertNotNull(config);
        assertEquals(ConfigurationJeu.LARGEUR_DEFAUT, config.getLargeurGrille());
        assertEquals(ConfigurationJeu.HAUTEUR_DEFAUT, config.getHauteurGrille());
        assertEquals(ConfigurationJeu.TOURS_MAX_DEFAUT, config.getNombreToursMax());
        assertEquals(ConfigurationJeu.COUT_DEPLACEMENT_DEFAUT, config.getCoutDeplacement());
        assertEquals(ConfigurationJeu.PORTEE_TIR_DEFAUT, config.getPorteeTir());
        assertEquals(ConfigurationJeu.ENERGIE_DEFAUT, config.getEnergieInitiale());
    }

    @Test
    void testChargementFluxNul() {
        ConfigurationJeu config = ChargeurConfiguration.charger(null);

        assertNotNull(config);
        assertEquals(ConfigurationJeu.LARGEUR_DEFAUT, config.getLargeurGrille());
        assertEquals(ConfigurationJeu.HAUTEUR_DEFAUT, config.getHauteurGrille());
    }

    private static ConfigurationJeu lireTexte(String texte) {
        return ChargeurConfiguration.charger(new ByteArrayInputStream(texte.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void leNombreDeJoueursSeLitDansLeFichier() {
        assertEquals(6, lireTexte("joueurs.nombre=6\n").getNombreJoueurs());
    }

    @Test
    void sansLaCleIlYAQuatreJoueurs() {
        assertEquals(ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT, lireTexte("").getNombreJoueurs());
    }

    @Test
    void unNombreDeJoueursHorsLimitesEstRemplaceParLaValeurParDefaut() {
        assertEquals(ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT, lireTexte("joueurs.nombre=1\n").getNombreJoueurs());
        assertEquals(ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT, lireTexte("joueurs.nombre=0\n").getNombreJoueurs());
    }

    // ----- fichier posé à côté de l'application (sans recompiler) -----

    @Test
    void unFichierExterneLEmporteSurCeluiDuJar(@TempDir Path dossier) throws IOException {
        Files.writeString(dossier.resolve("bastion.properties"), "joueurs.nombre=6\ngrille.largeur=14\n");

        ConfigurationJeu config = ChargeurConfiguration.chargerDepuis(List.of(dossier));

        assertEquals(6, config.getNombreJoueurs());
        assertEquals(14, config.getLargeurGrille());
    }

    @Test
    void lePremierDossierQuiContientLeFichierEstUtilise(@TempDir Path vide, @TempDir Path rempli) throws IOException {
        Files.writeString(rempli.resolve("bastion.properties"), "joueurs.nombre=3\n");

        assertEquals(3, ChargeurConfiguration.chargerDepuis(List.of(vide, rempli)).getNombreJoueurs());
    }

    @Test
    void sansFichierExterneOnLitCeluiDuJar(@TempDir Path vide) {
        assertEquals(ChargeurConfiguration.chargerDepuis(List.of()).getLargeurGrille(),
                ChargeurConfiguration.chargerDepuis(List.of(vide)).getLargeurGrille());
    }

    @Test
    void ilNePeutPasYAvoirPlusDeJoueursQueLaMoitieDesCases() {
        assertEquals(4, lireTexte("joueurs.nombre=8\ngrille.largeur=3\ngrille.hauteur=3\n").getNombreJoueurs());
        assertEquals(2, lireTexte("joueurs.nombre=6\ngrille.largeur=2\ngrille.hauteur=2\n").getNombreJoueurs());
        assertEquals(8, lireTexte("joueurs.nombre=8\ngrille.largeur=4\ngrille.hauteur=4\n").getNombreJoueurs());
    }

    @Test
    void leSujetDitDeDeuxANJoueursSeuleLaGrilleLimite() {
        assertEquals(12, lireTexte("joueurs.nombre=12\n").getNombreJoueurs());
        assertEquals(30, lireTexte("joueurs.nombre=30\ngrille.largeur=12\ngrille.hauteur=10\n").getNombreJoueurs());
    }

    // ----- ordre de jeu fixe ou aléatoire -----

    @Test
    void lOrdreAleatoireSeChoisitDansLeFichier() {
        assertTrue(lireTexte("partie.ordre=aleatoire\n").isOrdreAleatoire());
        assertTrue(lireTexte("partie.ordre=Aléatoire\n").isOrdreAleatoire(), "majuscule et accent acceptés");
    }

    @Test
    void parDefautOuSiLaValeurEstIncompriseLOrdreEstFixe() {
        assertFalse(lireTexte("").isOrdreAleatoire());
        assertFalse(lireTexte("partie.ordre=fixe\n").isOrdreAleatoire());
        assertFalse(lireTexte("partie.ordre=nimporte\n").isOrdreAleatoire());
    }

    @Test
    void changerLeNombreDeJoueursGardeLOrdreChoisi() {
        assertTrue(lireTexte("partie.ordre=aleatoire\n").avecNombreJoueurs(6).isOrdreAleatoire());
    }

    @Test
    void lesJoueursSeDecriventNomTypePilote() {
        ConfigurationJeu config = lireTexte("joueurs=Ada:tireur:humain, Linus:Colosse:Chasseur, Grace:sapeur:tactique\n");
        assertEquals(3, config.getNombreJoueurs());
        assertEquals(new JoueurConfigure("Linus", "colosse", "chasseur"), config.getJoueurs().get(1));
        assertTrue(config.getJoueurs().get(0).estHumain());
    }

    @Test
    void unJoueurMalDecritEstIgnore() {
        ConfigurationJeu config = lireTexte("joueurs=Ada:tireur:humain, Bob:dragon:chasseur, Grace:sapeur\n"
                + "joueurs.nombre=3\n");
        assertEquals(3, config.getNombreJoueurs(), "une liste trop courte est ignorée");
        assertEquals("Atlas", config.getJoueurs().get(0).nom());
    }

    @Test
    void lesReglesDeLAreneEtDesExplosionsSontLues() {
        ConfigurationJeu config = lireTexte("""
                arene.generateur=caverne
                arene.densite_murs=0,3
                pastilles.nombre=4
                pastille.energie=10
                cout.tir=3
                cout.pose=0
                explosion.chaine=non
                bouclier.contre_mines=oui
                partie.graine=42
                type.colosse.armure=40
                type.tireur.portee=10
                """);
        assertEquals(ConfigurationJeu.GENERATEUR_CAVERNE, config.getGenerateur());
        assertEquals(0.3, config.getDensiteMurs(), 1e-9);
        assertEquals(4, config.getNombrePastilles());
        assertEquals(10, config.getEnergiePastille());
        assertEquals(3, config.getCoutTir());
        assertEquals(0, config.getCoutPose());
        assertFalse(config.isReactionEnChaine());
        assertTrue(config.isBouclierContreMines());
        assertEquals(42L, config.getGraine().orElseThrow());
        assertEquals(40, config.caracteristiques(ConfigurationJeu.COLOSSE).armure());
        assertEquals(150, config.caracteristiques(ConfigurationJeu.COLOSSE).energie());
        assertEquals(10, config.caracteristiques(ConfigurationJeu.TIREUR).portee());
    }

    @Test
    void desValeursHorsLimitesGardentLesReglagesParDefaut() {
        ConfigurationJeu config = lireTexte("arene.generateur=labyrinthe\ntype.sapeur.armure=95\n"
                + "explosion.chaine=peut-etre\narene.densite_murs=0.9\n");
        assertEquals(ConfigurationJeu.GENERATEUR_SYMETRIQUE, config.getGenerateur());
        assertEquals(10, config.caracteristiques(ConfigurationJeu.SAPEUR).armure());
        assertTrue(config.isReactionEnChaine());
        assertEquals(ConfigurationJeu.DENSITE_MURS_MAX, config.getDensiteMurs(), 1e-9);
    }

    @Test
    void leModeleEcritPeutEtreRelu(@TempDir Path dossier) {
        Path fichier = dossier.resolve("modele.properties");
        ChargeurConfiguration.ecrireModele(fichier);
        ConfigurationJeu config = ChargeurConfiguration.chargerFichier(fichier);
        assertEquals(List.of("Atlas", "Nova", "Orion", "Lyra"),
                config.getJoueurs().stream().map(JoueurConfigure::nom).toList());
    }
}
