package bastion.modele.combattant;

/**
 * Caractéristiques chiffrées d'un type de combattant.
 *
 * @param nomType  nom affiché du type (ex. Colosse, Soldat)
 * @param energie  énergie initiale
 * @param mines    nombre initial de mines
 * @param bombes   nombre initial de bombes
 * @param tirs     nombre initial de tirs
 */
public record ProfilCombattant(String nomType, int energie, int mines, int bombes, int tirs) {

    /**
     * Valide la cohérence des caractéristiques du profil.
     *
     * @param nomType  nom du type
     * @param energie  énergie initiale (strictement positive)
     * @param mines    nombre de mines (positif ou nul)
     * @param bombes   nombre de bombes (positif ou nul)
     * @param tirs     nombre de tirs (positif ou nul)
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
    }
}
