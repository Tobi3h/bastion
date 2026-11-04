package bastion;

/**
 * Point d'entrée de l'application.
 *
 * <p>Pour l'instant, cette classe sert seulement à vérifier que la chaîne
 * compilation → tests → .jar fonctionne chez tout le monde. Elle lancera
 * plus tard la fenêtre principale (US15) ou le mode console (US23).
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
     * @param args arguments de la ligne de commande (inutilisés pour l'instant)
     */
    public static void main(String[] args) {
        System.out.println(messageAccueil());
    }
}
