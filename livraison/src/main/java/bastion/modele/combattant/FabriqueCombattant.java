package bastion.modele.combattant;

import bastion.config.ConfigurationJeu;
import bastion.modele.grille.Position;
import java.util.Objects;

/**
 * Créateur abstrait du patron Factory Method pour les types de combattants.
 *
 * <p>La méthode {@link #recruter(int, String, Position)} fixe le procédé commun
 * de recrutement et valide la cohérence des paramètres, tandis que la factory method
 * {@link #creerCombattant(int, String, Position)} délègue l'instanciation aux fabriques concrètes.
 *
 * <p>Les caractéristiques chiffrées de chaque type (énergie, munitions, portée, armure) viennent de la
 * configuration : on les change dans {@code bastion.properties} sans toucher au code.
 */
public abstract class FabriqueCombattant {

    private final ConfigurationJeu configuration;

    /** Fabrique qui utilise les caractéristiques par défaut. */
    protected FabriqueCombattant() {
        this(ConfigurationJeu.creerParDefaut());
    }

    /**
     * Fabrique qui lit les caractéristiques de son type dans une configuration.
     *
     * @param configuration les paramètres de la partie
     */
    protected FabriqueCombattant(ConfigurationJeu configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
    }

    /**
     * Les quatre types de combattants, dans l'ordre de la rotation : Colosse, Tireur d'élite, Sapeur, Soldat.
     *
     * @param configuration les paramètres de la partie, d'où viennent les caractéristiques de chaque type
     * @return une fabrique par type
     */
    public static java.util.List<FabriqueCombattant> toutes(ConfigurationJeu configuration) {
        return java.util.List.of(new FabriqueColosse(configuration), new FabriqueTireurElite(configuration),
                new FabriqueSapeur(configuration), new FabriqueSoldat(configuration));
    }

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
     * Identifiant du type, utilisé dans le fichier de paramétrage (par exemple {@code colosse}).
     *
     * @return l'identifiant
     */
    public abstract String identifiantType();

    /**
     * Nom affiché du type.
     *
     * @return le nom (par exemple « Colosse »)
     */
    public abstract String nomType();

    /**
     * Courte description de la spécificité du type, pour l'interface.
     *
     * @return une phrase
     */
    public abstract String description();

    /**
     * Renvoie le profil caractéristique de ce type de combattant, lu dans la configuration.
     *
     * @return profil chiffré
     */
    public ProfilCombattant profil() {
        return ProfilCombattant.depuis(nomType(), configuration.caracteristiques(identifiantType()));
    }
}
