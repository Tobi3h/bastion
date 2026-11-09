package bastion.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
        assertEquals(1, config.getCoutDeplacement());
        assertEquals(2, config.getCoutBouclier());
        assertEquals(3, config.getDegatsTir());
        assertEquals(4, config.getPorteeTir());
        assertEquals(5, config.getDegatsBombe());
        assertEquals(3, config.getDelaiBombe());
        assertEquals(4, config.getDegatsMine());
        assertEquals(20, config.getEnergieInitiale());
    }

    @Test
    void testValeursParDefaut() {
        ConfigurationJeu defaut = ConfigurationJeu.creerParDefaut();

        assertNotNull(defaut);
        assertEquals(ConfigurationJeu.LARGEUR_DEFAUT, defaut.getLargeurGrille());
        assertEquals(ConfigurationJeu.HAUTEUR_DEFAUT, defaut.getHauteurGrille());
    }
}