package bastion.vue;

import bastion.modele.combattant.EtatCombattant;
import bastion.modele.engin.EtatEngin;
import bastion.modele.grille.Grille;
import bastion.modele.grille.Position;
import bastion.modele.partie.OrdreFixe;
import bastion.modele.partie.Partie;
import bastion.modele.plateau.Plateau;
import java.lang.reflect.Proxy;
import java.util.List;

/** Outils de test : une petite partie à 2 combattants et un plateau qui contient une mine. */
public final class PartieDeTest {

    /** Faux combattant immobile. */
    public record Faux(int identifiant, String nom, Position position) implements EtatCombattant {
        @Override public int energie() { return 10; }
        @Override public boolean estVivant() { return true; }
        @Override public boolean aBouclier() { return false; }
        @Override public int mines() { return 1; }
        @Override public int bombes() { return 1; }
        @Override public int tirs() { return 1; }
    }

    /** Mine visible seulement de son propriétaire. */
    public record Mine(Position position, int identifiantProprietaire) implements EtatEngin {
        @Override public boolean estBombe() { return false; }
        @Override public boolean estVisiblePar(int id) { return id == identifiantProprietaire; }
    }

    private PartieDeTest() {
    }

    /** Crée une partie 5x5 non démarrée, avec Alice (1) en (0,0) et Bob (2) en (4,4), mur en (2,2). */
    public static Partie creer(int toursMax) {
        Grille grille = new Grille(5, 5);
        grille.placerMur(new Position(2, 2));
        return new Partie(grille, List.of(new Faux(1, "Alice", new Position(0, 0)),
                new Faux(2, "Bob", new Position(4, 4))), new OrdreFixe(), toursMax);
    }

    /** Enveloppe la partie pour que engins() renvoie la liste donnée (le reste est délégué). */
    public static Plateau avecEngins(Plateau base, List<EtatEngin> engins) {
        return (Plateau) Proxy.newProxyInstance(Plateau.class.getClassLoader(), new Class<?>[] {Plateau.class},
                (proxy, methode, args) -> {
                    if (methode.getName().equals("engins")) {
                        return engins;
                    }
                    return methode.invoke(base, args);
                });
    }
}
