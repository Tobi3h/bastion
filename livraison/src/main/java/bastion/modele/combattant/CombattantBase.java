package bastion.modele.combattant;

import bastion.modele.grille.Position;
import java.util.Objects;

/**
 * Implémentation standard d'un combattant modifiable par le moteur de jeu.
 */
public final class CombattantBase implements Combattant {

    private final int identifiant;
    private final String nom;
    private final ProfilCombattant profil;
    private Position position;
    private int energie;
    private boolean bouclierActif;
    private int mines;
    private int bombes;
    private int tirs;

    /**
     * Crée un combattant à partir d'un profil de caractéristiques.
     *
     * @param identifiant identifiant unique
     * @param nom         nom affiché
     * @param position    position initiale sur le plateau
     * @param profil      profil chiffré du type de combattant
     */
    public CombattantBase(int identifiant, String nom, Position position, ProfilCombattant profil) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("le nom ne peut pas être vide");
        }
        this.identifiant = identifiant;
        this.nom = nom;
        this.position = Objects.requireNonNull(position, "position");
        this.profil = Objects.requireNonNull(profil, "profil");
        this.energie = profil.energie();
        this.mines = profil.mines();
        this.bombes = profil.bombes();
        this.tirs = profil.tirs();
    }

    /**
     * Crée un combattant avec des caractéristiques libres.
     *
     * @param identifiant identifiant unique
     * @param nom         nom affiché
     * @param position    position initiale sur le plateau
     * @param energie     énergie initiale
     * @param mines       mines disponibles
     * @param bombes      bombes disponibles
     * @param tirs        tirs disponibles
     */
    public CombattantBase(int identifiant, String nom, Position position, int energie,
                          int mines, int bombes, int tirs) {
        this(identifiant, nom, position, new ProfilCombattant("Personnalisé", energie, mines, bombes, tirs));
    }

    @Override
    public int identifiant() {
        return identifiant;
    }

    @Override
    public String nom() {
        return nom;
    }

    @Override
    public int energie() {
        return energie;
    }

    @Override
    public Position position() {
        return position;
    }

    @Override
    public boolean estVivant() {
        return energie > 0;
    }

    @Override
    public boolean aBouclier() {
        return bouclierActif;
    }

    @Override
    public int mines() {
        return mines;
    }

    @Override
    public int bombes() {
        return bombes;
    }

    @Override
    public int tirs() {
        return tirs;
    }

    @Override
    public ProfilCombattant profil() {
        return profil;
    }

    @Override
    public void retirerEnergie(int valeur) {
        if (valeur < 0) {
            throw new IllegalArgumentException("énergie à retirer négative : " + valeur);
        }
        energie -= valeur;
    }

    @Override
    public void soignerEnergie(int valeur) {
        if (valeur < 0) {
            throw new IllegalArgumentException("énergie à soigner négative : " + valeur);
        }
        energie += valeur;
    }

    @Override
    public void deplacerVers(Position nouvellePosition) {
        this.position = Objects.requireNonNull(nouvellePosition, "nouvellePosition");
    }

    @Override
    public void activerBouclier() {
        this.bouclierActif = true;
    }

    @Override
    public void desactiverBouclier() {
        this.bouclierActif = false;
    }

    @Override
    public void consommerTir() {
        if (tirs <= 0) {
            throw new IllegalStateException(nom + " n'a plus de tir");
        }
        tirs--;
    }

    @Override
    public void consommerMine() {
        if (mines <= 0) {
            throw new IllegalStateException(nom + " n'a plus de mine");
        }
        mines--;
    }

    @Override
    public void consommerBombe() {
        if (bombes <= 0) {
            throw new IllegalStateException(nom + " n'a plus de bombe");
        }
        bombes--;
    }

    @Override
    public String type() {
        return profil.nomType();
    }

    @Override
    public int energieInitiale() {
        return profil.energie();
    }

    @Override
    public int portee() {
        return profil.portee();
    }

    @Override
    public int armure() {
        return profil.armure();
    }
}
