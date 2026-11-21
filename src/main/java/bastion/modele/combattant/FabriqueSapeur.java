package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Sapeur.
 *
 * <p>Le Sapeur est spécialisé dans le génie militaire et le piégeage de terrain :
 * réserve importante d'engins explosifs (6 mines, 5 bombes, 3 tirs) et 95 PE.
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
