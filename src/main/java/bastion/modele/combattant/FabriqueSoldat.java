package bastion.modele.combattant;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Soldat.
 *
 * <p>Avec les réglages par défaut,
 * le Soldat est polyvalent et équilibré : 110 PE, 3 mines, 2 bombes, 9 tirs et une portée de 5.
 */
public final class FabriqueSoldat extends FabriqueCombattant {

    /** Fabrique aux caractéristiques par défaut. */
    public FabriqueSoldat() {
        super();
    }

    /**
     * Fabrique qui lit les caractéristiques du type dans la configuration.
     *
     * @param configuration les paramètres de la partie
     */
    public FabriqueSoldat(ConfigurationJeu configuration) {
        super(configuration);
    }

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, profil());
    }

    @Override
    public String identifiantType() {
        return ConfigurationJeu.SOLDAT;
    }

    @Override
    public String nomType() {
        return "Soldat";
    }

    @Override
    public String description() {
        return "Polyvalent : un peu de tout, une bonne portée de tir.";
    }
}
