package bastion.modele.generation;

import bastion.config.ConfigurationJeu;

/**
 * Choisit le générateur d'arène demandé par la configuration (patron Strategy).
 */
public final class Generateurs {

    private Generateurs() {
    }

    /**
     * Le générateur réglé dans la configuration : arène symétrique, murs aléatoires ou caverne.
     *
     * @param config          les paramètres de la partie (générateur, densité de murs, pastilles)
     * @param distanceDeparts distance minimale entre deux départs, pour le générateur aléatoire
     * @return le générateur
     */
    public static GridGenerator pour(ConfigurationJeu config, int distanceDeparts) {
        int cases = config.getLargeurGrille() * config.getHauteurGrille();
        return switch (config.getGenerateur()) {
            case ConfigurationJeu.GENERATEUR_CAVERNE -> new GenerateurCaverne(config.getDensiteMurs(),
                    config.getNombrePastilles(), config.getEnergiePastille());
            case ConfigurationJeu.GENERATEUR_ALEATOIRE -> new GenerateurAleatoire(
                    (int) (cases * config.getDensiteMurs()), config.getNombrePastilles(),
                    config.getEnergiePastille(), distanceDeparts);
            default -> new GenerateurSymetrique(config.getDensiteMurs(), config.getNombrePastilles(),
                    config.getEnergiePastille());
        };
    }

    /**
     * Le nom affiché d'un générateur.
     *
     * @param identifiant l'un des {@link ConfigurationJeu#GENERATEURS}
     * @return son libellé, par exemple « Arène symétrique »
     */
    public static String libelle(String identifiant) {
        return switch (identifiant) {
            case ConfigurationJeu.GENERATEUR_CAVERNE -> "Caverne";
            case ConfigurationJeu.GENERATEUR_ALEATOIRE -> "Murs aléatoires";
            default -> "Arène symétrique";
        };
    }
}
