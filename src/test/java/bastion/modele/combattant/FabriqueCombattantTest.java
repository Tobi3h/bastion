package bastion.modele.combattant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bastion.modele.grille.Position;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires validant le patron Factory Method et les types de combattants.
 */
class FabriqueCombattantTest {

    private final Position positionDepart = new Position(2, 3);

    @Test
    void testRecrutementColosse() {
        FabriqueCombattant fabrique = new FabriqueColosse();
        Combattant colosse = fabrique.recruter(1, "Atlas", positionDepart);

        assertNotNull(colosse);
        assertEquals(1, colosse.identifiant());
        assertEquals("Atlas", colosse.nom());
        assertEquals(positionDepart, colosse.position());
        assertEquals(150, colosse.energie());
        assertEquals(25, colosse.armure());
        assertEquals(4, colosse.portee());
        assertEquals(1, colosse.mines());
        assertEquals(1, colosse.bombes());
        assertEquals(5, colosse.tirs());
        assertEquals("Colosse", colosse.profil().nomType());
        assertTrue(colosse.estVivant());
        assertFalse(colosse.aBouclier());
    }

    @Test
    void testRecrutementSoldat() {
        FabriqueCombattant fabrique = new FabriqueSoldat();
        Combattant soldat = fabrique.recruter(2, "Lyra", positionDepart);

        assertNotNull(soldat);
        assertEquals(2, soldat.identifiant());
        assertEquals("Lyra", soldat.nom());
        assertEquals(110, soldat.energie());
        assertEquals(5, soldat.portee());
        assertEquals(3, soldat.mines());
        assertEquals(2, soldat.bombes());
        assertEquals(9, soldat.tirs());
        assertEquals("Soldat", soldat.profil().nomType());
    }

    @Test
    void testRecrutementTireurElite() {
        FabriqueCombattant fabrique = new FabriqueTireurElite();
        Combattant tireur = fabrique.recruter(3, "Nova", positionDepart);

        assertNotNull(tireur);
        assertEquals(3, tireur.identifiant());
        assertEquals("Nova", tireur.nom());
        assertEquals(85, tireur.energie());
        assertEquals(8, tireur.portee());
        assertEquals(1, tireur.mines());
        assertEquals(1, tireur.bombes());
        assertEquals(16, tireur.tirs());
        assertEquals("Tireur d'élite", tireur.profil().nomType());
    }

    @Test
    void testRecrutementSapeur() {
        FabriqueCombattant fabrique = new FabriqueSapeur();
        Combattant sapeur = fabrique.recruter(4, "Orion", positionDepart);

        assertNotNull(sapeur);
        assertEquals(4, sapeur.identifiant());
        assertEquals("Orion", sapeur.nom());
        assertEquals(95, sapeur.energie());
        assertEquals(10, sapeur.armure());
        assertEquals(6, sapeur.mines());
        assertEquals(5, sapeur.bombes());
        assertEquals(3, sapeur.tirs());
        assertEquals("Sapeur", sapeur.profil().nomType());
    }

    @Test
    void testValidationNomInvalide() {
        FabriqueCombattant fabrique = new FabriqueSoldat();

        assertThrows(IllegalArgumentException.class, () -> fabrique.recruter(1, null, positionDepart));
        assertThrows(IllegalArgumentException.class, () -> fabrique.recruter(1, "   ", positionDepart));
    }

    @Test
    void testValidationPositionNulle() {
        FabriqueCombattant fabrique = new FabriqueColosse();

        assertThrows(NullPointerException.class, () -> fabrique.recruter(1, "Atlas", null));
    }

    @Test
    void testProfilInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new ProfilCombattant("", 100, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new ProfilCombattant("Test", 0, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new ProfilCombattant("Test", 100, -1, 1, 1));
    }
}
