package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Fabrique concrète créant des combattants de type Soldat.
 *
 * <p>Le Soldat est un combattant polyvalent et équilibré : énergie intermédiaire (110 PE)
 * et armement standard (3 mines, 2 bombes, 9 tirs).
 */
public final class FabriqueSoldat extends FabriqueCombattant {

    public static final ProfilCombattant PROFIL = new ProfilCombattant("Soldat", 110, 3, 2, 9);

    @Override
    protected Combattant creerCombattant(int identifiant, String nom, Position position) {
        return new CombattantBase(identifiant, nom, position, PROFIL);
    }

    @Override
    public ProfilCombattant profil() {
        return PROFIL;
    }
}
