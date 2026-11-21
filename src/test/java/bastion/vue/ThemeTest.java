package bastion.vue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import org.junit.jupiter.api.Test;

/** La police de l'interface est embarquée dans le .jar : elle est la même sur toutes les machines. */
class ThemeTest {

    @Test
    void laPoliceEstUbuntuChargeeDepuisLeJar() {
        Font police = Theme.police(Font.PLAIN, 13f);

        assertEquals("Ubuntu", police.getFamily());
        assertEquals(13f, police.getSize2D());
    }

    @Test
    void lesTitresSontEnGras() {
        Font titre = Theme.police(Font.BOLD, 20f);

        assertEquals("Ubuntu", titre.getFamily());
        assertTrue(titre.isBold());
    }
}
