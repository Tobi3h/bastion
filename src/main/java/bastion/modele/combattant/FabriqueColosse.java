package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Colosse.
 *
 * <p>Le Colosse dispose d'une réserve de points d'énergie très élevée (150 PE)
 * mais d'un arsenal d'armes restreint (1 mine, 1 bombe, 5 tirs).
 */
public final class FabriqueColosse extends FabriqueCombattant {

    public static final ProfilCombattant PROFIL = new ProfilCombattant("Colosse", 150, 1, 1, 5);

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, PROFIL);
    }

    @Override
    public ProfilCombattant profil() {
        return PROFIL;
    }
}
