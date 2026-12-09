package bastion.modele.combattant;

import bastion.config.CaracteristiquesType;

/**
 * Caractéristiques chiffrées d'un type de combattant.
 *
 * @param nomType  nom affiché du type (ex. Colosse, Soldat)
 * @param energie  énergie initiale
 * @param mines    nombre initial de mines
 * @param bombes   nombre initial de bombes
 * @param tirs     nombre initial de tirs
 * @param portee   portée du tir, ou 0 pour celle de la configuration de la partie
 * @param armure   pourcentage des dégâts absorbés (0 à 90)
 */
public record ProfilCombattant(String nomType, int energie, int mines, int bombes, int tirs, int portee,
                               int armure) {

    /**
     * Valide la cohérence des caractéristiques du profil.
     *
     * @param nomType  nom du type
     * @param energie  énergie initiale (strictement positive)
     * @param mines    nombre de mines (positif ou nul)
     * @param bombes   nombre de bombes (positif ou nul)
     * @param tirs     nombre de tirs (positif ou nul)
     * @param portee   portée du tir (0 pour celle de la configuration)
     * @param armure   armure en pourcentage
     */
    public ProfilCombattant {
        if (nomType == null || nomType.isBlank()) {
            throw new IllegalArgumentException("le nom du type ne peut pas être vide");
        }
        if (energie <= 0) {
            throw new IllegalArgumentException("l'énergie initiale doit être strictement positive : " + energie);
        }
        if (mines < 0 || bombes < 0 || tirs < 0) {
            throw new IllegalArgumentException("les munitions ne peuvent pas être négatives");
        }
        if (portee < 0) {
            throw new IllegalArgumentException("la portée ne peut pas être négative : " + portee);
        }
        if (armure < 0 || armure > CaracteristiquesType.ARMURE_MAX) {
            throw new IllegalArgumentException("armure hors limites : " + armure);
        }
    }

    /**
     * Un profil sans armure, qui tire à la portée fixée par la configuration de la partie.
     *
     * @param nomType  nom du type
     * @param energie  énergie initiale
     * @param mines    nombre de mines
     * @param bombes   nombre de bombes
     * @param tirs     nombre de tirs
     */
    public ProfilCombattant(String nomType, int energie, int mines, int bombes, int tirs) {
        this(nomType, energie, mines, bombes, tirs, 0, 0);
    }

    /**
     * Le profil d'un type d'après les caractéristiques du paramétrage.
     *
     * @param nomType          nom affiché du type
     * @param caracteristiques caractéristiques lues dans la configuration
     * @return le profil
     */
    public static ProfilCombattant depuis(String nomType, CaracteristiquesType caracteristiques) {
        return new ProfilCombattant(nomType, caracteristiques.energie(), caracteristiques.mines(),
                caracteristiques.bombes(), caracteristiques.tirs(), caracteristiques.portee(),
                caracteristiques.armure());
    }
}
