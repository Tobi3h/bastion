package bastion.modele.combattant;

import bastion.modele.grille.Position;

/**
 * Un combattant simple, avec son énergie et ses munitions.
 *
 * <p>Les types de combattants (US04) pourront être créés à partir de cette classe.
 */
public final class CombattantBase implements Combattant {

    private final int identifiant;
    private final String nom;
    private final Position position;
    private int energie;
    private int mines;
    private int bombes;
    private int tirs;

    /**
     * Crée un combattant.
     *
     * @param identifiant identifiant unique
     * @param nom         nom affiché
     * @param position    case de départ
     * @param energie     énergie initiale
     * @param mines       mines disponibles
     * @param bombes      bombes disponibles
     * @param tirs        tirs disponibles
     */
    public CombattantBase(int identifiant, String nom, Position position, int energie,
                          int mines, int bombes, int tirs) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.position = position;
        this.energie = energie;
        this.mines = mines;
        this.bombes = bombes;
        this.tirs = tirs;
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
        return false; // US09 : bouclier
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
    public void retirerEnergie(int valeur) {
        if (valeur < 0) {
            throw new IllegalArgumentException("énergie à retirer négative : " + valeur);
        }
        energie -= valeur;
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
}