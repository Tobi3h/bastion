package bastion.config;

/**
 * Caractéristiques chiffrées d'un type de combattant, telles que les règle le fichier de paramétrage.
 *
 * @param energie énergie initiale (strictement positive)
 * @param mines   nombre initial de mines
 * @param bombes  nombre initial de bombes
 * @param tirs    nombre initial de tirs
 * @param portee  portée d du tir : seules les cases à distance strictement inférieure sont touchées (au moins 2)
 * @param armure  pourcentage des dégâts absorbés, de 0 à 90
 */
public record CaracteristiquesType(int energie, int mines, int bombes, int tirs, int portee, int armure) {

    /** Portée minimale d'un tir (une portée de 1 ne toucherait aucune case). */
    public static final int PORTEE_MIN = 2;
    /** Armure maximale, en pourcentage : un combattant ne peut pas être invulnérable. */
    public static final int ARMURE_MAX = 90;

    /**
     * Vérifie la cohérence des valeurs.
     *
     * @param energie énergie initiale
     * @param mines   mines
     * @param bombes  bombes
     * @param tirs    tirs
     * @param portee  portée du tir
     * @param armure  armure en pourcentage
     */
    public CaracteristiquesType {
        if (energie <= 0) {
            throw new IllegalArgumentException("l'énergie initiale doit être strictement positive : " + energie);
        }
        if (mines < 0 || bombes < 0 || tirs < 0) {
            throw new IllegalArgumentException("les munitions ne peuvent pas être négatives");
        }
        if (portee < PORTEE_MIN) {
            throw new IllegalArgumentException("portée de tir trop courte : " + portee);
        }
        if (armure < 0 || armure > ARMURE_MAX) {
            throw new IllegalArgumentException("armure hors de [0, " + ARMURE_MAX + "] : " + armure);
        }
    }
}
