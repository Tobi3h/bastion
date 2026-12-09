package bastion.modele.engin;

import bastion.modele.grille.Position;

/**
 * Une mine ou une bombe posée sur la grille.
 *
 * <p>Une mine explose quand un combattant se place dessus. Une bombe explose au bout de son
 * délai, ou si l'on se place dessus. Un engin public est vu par tous, un engin caché
 * seulement par celui qui l'a posé.
 */
public final class Engin implements EtatEngin {

    private final Position position;
    private final int identifiantProprietaire;
    private final boolean bombe;
    private final boolean visiblePourTous;
    private int toursRestants;

    /**
     * Crée un engin.
     *
     * @param position                case occupée
     * @param identifiantProprietaire combattant qui l'a posé
     * @param bombe                   vrai pour une bombe, faux pour une mine
     * @param visiblePourTous         vrai si tous le voient, faux si seul le poseur le voit
     * @param delai                   nombre de tours avant explosion (ignoré pour une mine)
     */
    public Engin(Position position, int identifiantProprietaire, boolean bombe,
                 boolean visiblePourTous, int delai) {
        this.position = position;
        this.identifiantProprietaire = identifiantProprietaire;
        this.bombe = bombe;
        this.visiblePourTous = visiblePourTous;
        this.toursRestants = delai;
    }

    @Override
    public Position position() {
        return position;
    }

    @Override
    public int identifiantProprietaire() {
        return identifiantProprietaire;
    }

    @Override
    public boolean estBombe() {
        return bombe;
    }

    @Override
    public boolean estVisiblePar(int identifiantCombattant) {
        return visiblePourTous || identifiantCombattant == identifiantProprietaire;
    }

    /**
     * Nombre de tours avant l'explosion d'une bombe.
     *
     * @return les tours restants
     */
    @Override
    public boolean estCache() {
        return !visiblePourTous;
    }

    @Override
    public int toursRestants() {
        return toursRestants;
    }

    /**
     * Fait avancer le compte à rebours d'un tour.
     *
     * @return vrai si la bombe doit exploser maintenant
     */
    public boolean decompter() {
        toursRestants--;
        return toursRestants <= 0;
    }
}