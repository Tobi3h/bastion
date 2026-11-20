package bastion;

import bastion.console.PartieConsole;

/**
 * Point d'entrée de l'application.
 *
 * <p>Lance l'application en mode console si l'argument {@code --console} est présent,
 * ou affiche le message d'accueil.
 */
public final class Main {

    /** Nom affiché de l'application. */
    public static final String NOM_APPLICATION = "Bastion";

    private Main() {
        // Classe utilitaire : on ne l'instancie pas.
    }

    /**
     * Construit le message d'accueil affiché au lancement.
     *
     * @return le message d'accueil
     */
    public static String messageAccueil() {
        return NOM_APPLICATION + " : le squelette du projet fonctionne.";
    }

    /**
     * Lance l'application.
     *
     * @param args arguments de la ligne de commande (--console pour le mode texte)
     */
    public static void main(String[] args) {
        if (args != null && args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            PartieConsole console = PartieConsole.creerPartieParDefaut();
            console.lancer();
            return;
        }
        System.out.println(messageAccueil());
    }
}
