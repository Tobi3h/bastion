package bastion.modele.combattant;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Colosse.
 *
 * <p>Avec les réglages par défaut,
 * le Colosse encaisse : beaucoup d'énergie (150 PE) et une armure qui absorbe 25 % des dégâts,
 * mais un arsenal restreint (1 mine, 1 bombe, 5 tirs).
 */
public final class FabriqueColosse extends FabriqueCombattant {

    /** Fabrique aux caractéristiques par défaut. */
    public FabriqueColosse() {
        super();
    }

    /**
     * Fabrique qui lit les caractéristiques du type dans la configuration.
     *
     * @param configuration les paramètres de la partie
     */
    public FabriqueColosse(ConfigurationJeu configuration) {
        super(configuration);
    }

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, profil());
    }

    @Override
    public String identifiantType() {
        return ConfigurationJeu.COLOSSE;
    }

    @Override
    public String nomType() {
        return "Colosse";
    }

    @Override
    public String description() {
        return "Beaucoup d'énergie et une armure, mais peu d'armes.";
    }
}
