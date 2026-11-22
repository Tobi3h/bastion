package bastion.vue.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.Timer;

/**
 * Fait vivre les effets : il les garde le temps de leur durée et donne leur progression (0 à 1).
 *
 * <p>Il ne dessine rien et ne connaît aucune règle. Un {@link Timer} Swing demande un redessin
 * environ 60 fois par seconde tant qu'au moins un effet est en cours, puis s'arrête tout seul.
 * Le temps est passé en paramètre pour que le comportement soit testable sans attendre.
 */
public final class MoteurAnimation {

    private static final int PERIODE_MS = 16;

    /**
     * Un effet en cours de lecture.
     *
     * @param effet       l'effet
     * @param progression avancement de 0 (début) à 1 (fin)
     */
    public record EnCours(Effet effet, double progression) {
    }

    private record Actif(Effet effet, long debutMs) {
    }

    private final List<Actif> actifs = new ArrayList<>();
    private final Timer minuteur;
    private final Runnable surImage;

    /**
     * Crée un moteur.
     *
     * @param surImage appelé à chaque image : c'est là qu'on demande un redessin
     * @throws NullPointerException si l'action est nulle
     */
    public MoteurAnimation(Runnable surImage) {
        this.surImage = Objects.requireNonNull(surImage, "surImage");
        this.minuteur = new Timer(PERIODE_MS, e -> image());
    }

    /**
     * Heure courante utilisable avec ce moteur.
     *
     * @return un temps monotone en millisecondes
     */
    public static long maintenant() {
        return System.nanoTime() / 1_000_000L;
    }

    /**
     * Ajoute des effets qui démarrent à l'instant donné et lance le minuteur si besoin.
     *
     * @param effets       les effets à jouer
     * @param maintenantMs l'heure de départ
     */
    public void ajouter(List<Effet> effets, long maintenantMs) {
        for (Effet effet : effets) {
            actifs.add(new Actif(effet, maintenantMs));
        }
        if (!effets.isEmpty() && !minuteur.isRunning()) {
            minuteur.start();
        }
    }

    /**
     * Donne les effets encore en cours et oublie ceux qui sont finis.
     *
     * @param maintenantMs l'heure courante
     * @return les effets avec leur progression
     */
    public List<EnCours> enCours(long maintenantMs) {
        actifs.removeIf(a -> maintenantMs - a.debutMs() >= a.effet().dureeMs());
        List<EnCours> resultat = new ArrayList<>();
        for (Actif a : actifs) {
            double progression = (double) (maintenantMs - a.debutMs()) / a.effet().dureeMs();
            resultat.add(new EnCours(a.effet(), Math.max(0, Math.min(1, progression))));
        }
        return resultat;
    }

    /**
     * Indique si des effets sont encore affichés.
     *
     * @return vrai s'il en reste (hors purge des effets terminés)
     */
    public boolean estActif() {
        return !actifs.isEmpty();
    }

    private void image() {
        boolean fini = enCours(maintenant()).isEmpty();
        if (fini) {
            minuteur.stop();
        }
        surImage.run();
    }
}
