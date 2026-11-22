package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Sapeur.
 *
 * <p>Le Sapeur est le spécialiste des explosifs : beaucoup d'engins (6 mines, 5 bombes),
 * peu de tirs (3) et 19 PE.
 */
public final class FabriqueSapeur extends FabriqueCombattant {

    public static final ProfilCombattant PROFIL = new ProfilCombattant("Sapeur", 19, 6, 5, 3);

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, PROFIL);
    }

    @Override
    public ProfilCombattant profil() {
        return PROFIL;
    }
}
