package bastion.modele.combattant;

import bastion.modele.grille.Position;
import java.util.Objects;

/**
 * Créateur abstrait du patron Factory Method pour les types de combattants.
 *
 * <p>La méthode {@link #recruter(int, String, Position)} fixe le procédé commun
 * de recrutement et valide la cohérence des paramètres, tandis que la factory method
 * {@link #creerCombattant(int, String, Position)} délègue l'instanciation aux fabriques concrètes.
 */
public abstract class FabriqueCombattant {

    /**
     * Recrute et initialise un combattant selon le procédé commun du patron Factory Method.
     *
     * @param identifiant identifiant unique du combattant
     * @param nom         nom du combattant
     * @param position    position initiale sur la grille
     * @return le combattant initialisé
     */
    public final Combattant recruter(int identifiant, String nom, Position position) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("le nom du combattant ne peut pas être vide");
        }
        Objects.requireNonNull(position, "la position ne peut pas être nulle");

        Combattant combattant = creerCombattant(identifiant, nom.trim(), position);
        if (combattant == null) {
            throw new IllegalStateException("la fabrique a produit un combattant nul");
        }
        if (combattant.identifiant() != identifiant) {
            throw new IllegalStateException("l'identifiant du combattant produit est incohérent");
        }
        return combattant;
    }

    /**
     * Méthode de fabrication concrète à implémenter par chaque type de combattant.
     *
     * @param identifiant identifiant unique
     * @param nom         nom du combattant
     * @param position    position initiale
     * @return nouveau combattant du type concerné
     */
    protected abstract Combattant creerCombattant(int identifiant, String nom, Position position);

    /**
     * Renvoie le profil caractéristique de ce type de combattant.
     *
     * @return profil chiffré
     */
    public abstract ProfilCombattant profil();
}
