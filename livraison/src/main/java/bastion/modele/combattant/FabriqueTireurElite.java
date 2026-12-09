package bastion.modele.combattant;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Tireur d'élite.
 *
 * <p>Avec les réglages par défaut,
 * le Tireur d'élite est fragile (85 PE) mais tire loin (portée 8) et souvent (16 tirs).
 */
public final class FabriqueTireurElite extends FabriqueCombattant {

    /** Fabrique aux caractéristiques par défaut. */
    public FabriqueTireurElite() {
        super();
    }

    /**
     * Fabrique qui lit les caractéristiques du type dans la configuration.
     *
     * @param configuration les paramètres de la partie
     */
    public FabriqueTireurElite(ConfigurationJeu configuration) {
        super(configuration);
    }

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, profil());
    }

    @Override
    public String identifiantType() {
        return ConfigurationJeu.TIREUR;
    }

    @Override
    public String nomType() {
        return "Tireur d'élite";
    }

    @Override
    public String description() {
        return "Fragile, mais beaucoup de tirs et une très longue portée.";
    }
}
