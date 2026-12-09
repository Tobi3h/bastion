package bastion.modele.combattant;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Sapeur.
 *
 * <p>Avec les réglages par défaut, le Sapeur est le spécialiste des explosifs : 6 mines, 5 bombes, peu de tirs (3),
 * 95 PE et une armure légère (10 %).
 */
public final class FabriqueSapeur extends FabriqueCombattant {

    /** Fabrique aux caractéristiques par défaut. */
    public FabriqueSapeur() {
        super();
    }

    /**
     * Fabrique qui lit les caractéristiques du type dans la configuration.
     *
     * @param configuration les paramètres de la partie
     */
    public FabriqueSapeur(ConfigurationJeu configuration) {
        super(configuration);
    }

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, profil());
    }

    @Override
    public String identifiantType() {
        return ConfigurationJeu.SAPEUR;
    }

    @Override
    public String nomType() {
        return "Sapeur";
    }

    @Override
    public String description() {
        return "Spécialiste des mines et des bombes, peu de tirs.";
    }
}
