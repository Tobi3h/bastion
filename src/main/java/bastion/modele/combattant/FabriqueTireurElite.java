package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Tireur d'élite.
 *
 * <p>Le Tireur d'élite a une constitution fragile (17 PE) mais une réserve de tirs
 * à distance considérable (16 tirs, 1 mine, 1 bombe).
 */
public final class FabriqueTireurElite extends FabriqueCombattant {

    public static final ProfilCombattant PROFIL = new ProfilCombattant("Tireur d'élite", 17, 1, 1, 16);

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, PROFIL);
    }

    @Override
    public ProfilCombattant profil() {
        return PROFIL;
    }
}
