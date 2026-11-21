package bastion.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires validant le chargement des réglages (US03).
 */
class ChargeurConfigurationTest {

    @Test
    void testLectureProprietes() {
        ConfigurationJeu config = ChargeurConfiguration.charger();

        assertNotNull(config);
        assertEquals(10, config.getLargeurGrille());
        assertEquals(10, config.getHauteurGrille());
        assertEquals(100, config.getNombreToursMax());
        assertEquals(1, config.getCoutDeplacement());
        assertEquals(2, config.getCoutBouclier());
        assertEquals(3, config.getDegatsTir());
        assertEquals(4, config.getPorteeTir());
        assertEquals(5, config.getDegatsBombe());
        assertEquals(3, config.getDelaiBombe());
        assertEquals(4, config.getDegatsMine());
        assertEquals(20, config.getEnergieInitiale());
        assertEquals(2, config.getMinesInitiales());
        assertEquals(2, config.getBombesInitiales());
        assertEquals(5, config.getTirsInitiaux());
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
        assertEquals(ConfigurationJeu.NOMBRE_JOUEURS_DEFAUT, lireTexte("joueurs.nombre=9\n").getNombreJoueurs());
    }
}
