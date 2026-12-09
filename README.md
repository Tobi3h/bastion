# Bastion

Jeu de stratégie au tour par tour sur grille, de 2 à n combattants.
Projet de CC de Génie Logiciel (L3 Info, SINFL5A1, Université de Caen).

**Équipe** : Boris AMOUSSOU · Kotchikpa AKPO · Corentin JAYET · Tobi OLADIKPIKPO (coordination)

---

## Le jeu

Combat de 2 à 8 combattants (ou plus en ligne de commande) sur une arène paramétrable : déplacements,
mines, bombes à retardement, tirs horizontaux et verticaux, boucliers, pastilles d'énergie. Un engin peut
être visible de tous ou du seul poseur. Le dernier survivant gagne ; à la limite de tours, ou quand plus
personne ne peut attaquer, le plus énergique l'emporte.

| Type | Énergie | Mines | Bombes | Tirs | Portée | Armure |
|---|---|---|---|---|---|---|
| Colosse (`colosse`) | 150 | 1 | 1 | 5 | 4 | 25 % |
| Soldat (`soldat`) | 110 | 3 | 2 | 9 | 5 | — |
| Tireur d'élite (`tireur`) | 85 | 1 | 1 | 16 | 8 | — |
| Sapeur (`sapeur`) | 95 | 6 | 5 | 3 | 4 | 10 % |

Pilotes : `humain`, ou les robots `aleatoire`, `chasseur` (règles de priorité), `tactique` et
`tacticien` (fonction d'utilité). Arènes : `symetrique` (équitable), `aleatoire` ou `caverne`.
Les explosions peuvent se propager d'engin en engin.

---

## Installation

Prérequis : JDK 21 ou plus, Maven 3.9 ou plus, Git. Sous Windows, utiliser Git Bash.

```bash
git clone https://github.com/Tobi3h/bastion.git
cd bastion
sh scripts/installer-hooks.sh     # à faire une fois après le clone
mvn verify                        # doit finir sur BUILD SUCCESS
java -jar target/bastion.jar      # lance le programme
```

### Lancer le jeu

```bash
java -jar target/bastion.jar                          # interface graphique (partie entre robots)
java -jar target/bastion.jar --humain                 # le premier joueur est piloté par vous
java -jar target/bastion.jar --humain --type tireur --nom Tobi
java -jar target/bastion.jar 42                       # graine : la même graine rejoue la même partie
java -jar target/bastion.jar --console                # partie en mode texte
java -jar target/bastion.jar --tournoi 300 chasseur,tacticien   # statistiques entre stratégies
java -jar target/bastion.jar --config autre.properties          # autre fichier de paramétrage
java -jar target/bastion.jar --ecrire-config modele.properties  # copie commentée des réglages
```

Le fichier `bastion.properties` du dossier courant (ou celui posé à côté du jar) est lu au lancement :
joueurs au format `nom:type:pilote`, arène, coûts, dégâts, explosions et caractéristiques de chaque type.

### L'interface graphique

- **Fenêtre principale** (vue de l'arbitre) : toute la partie, engins cachés compris (estompés, avec un
  œil barré), table des combattants et journal de combat. La liste « Point de vue » montre la partie
  avec les yeux d'un joueur.
- **Suivant** (Espace) : le combattant suivant joue. **Tour** (Entrée) : termine le tour.
  **Auto** (Ctrl+Espace) : lecture automatique, vitesse réglable.
- **Vues joueurs** : une fenêtre par joueur, qui ne montre que ce que ce joueur voit.
- **Paramètres** : arène, règles et combattants (type, pilote humain ou robot), ou chargement d'un fichier.
- **Joueur humain** : il joue depuis sa fenêtre. Flèches pour se déplacer, `H` / `V` pour tirer,
  `M` / `B` puis clic sur une case voisine pour poser une mine ou une bombe, `C` pour un engin caché
  ou visible, `X` pour le bouclier, Espace pour attendre. Seules les actions permises sont proposées.

---

## Structure du dépôt

```
.
├── pom.xml
├── README.md
├── config/
│   └── checkstyle.xml
├── .githooks/
│   ├── pre-commit
│   ├── pre-merge-commit
│   └── verifier-index.sh
├── scripts/
│   └── installer-hooks.sh
├── src/
│   ├── main/
│   │   ├── java/bastion/    ← code du jeu
│   │   └── resources/       ← bastion.properties, polices Inter et Orbitron (licence SIL OFL)
│   └── test/
│       └── java/bastion/    ← tests JUnit, dans les mêmes packages que le code testé
├── livraison/
│   ├── rapport/             ← versionné
│   ├── doc/                 ← généré par mvn -P livraison package (ignoré par Git)
│   ├── src/                 ← généré (ignoré par Git)
│   └── dist/                ← généré (ignoré par Git)
├── target/                  ← généré par Maven (ignoré par Git)
├── .gitignore
├── .gitattributes
└── .editorconfig
```

### Les packages

| Package | Rôle |
|---|---|
| `bastion.config` | Lecture et validation des réglages |
| `bastion.modele.grille` | Terrain : positions, directions, murs, pastilles |
| `bastion.modele.combattant` | Combattants et leur création |
| `bastion.modele.engin` | Mines, bombes, visibilité |
| `bastion.modele.plateau` | Interface de lecture du plateau |
| `bastion.modele.action` | Les coups possibles |
| `bastion.modele.evenement` | Événements de la partie et écouteurs |
| `bastion.modele.partie` | Moteur des tours, vue partielle par joueur |
| `bastion.modele.generation` | Remplissage initial de la grille |
| `bastion.ia` | Décisions des robots |
| `bastion.match` | Qui joue (robot ou humain), tournois |
| `bastion.vue` | Interface Swing : thème, icônes, fenêtres |
| `bastion.vue.plateau` | Plateau graphique : dessins vectoriels et animations |
| `bastion.vue.panneaux` | Bandeau, table des combattants, journal, commandes |
| `bastion.vue.dialogues` | Préparation d'une partie |
| `bastion.controleur` | Transmission des gestes de l'utilisateur au match |
| `bastion.console` | Mode console |

Sens des dépendances : `vue / controleur / console` → `match` → `ia` → `modele` → `config`.
Le modèle (`bastion.modele` et ses sous-packages) n'importe jamais `vue`, `controleur`, `console` ni Swing.

Patterns : **Factory Method** (types de combattants), **Strategy** (robots, ordre de passage, génération
de l'arène), **Proxy** (vue partielle de chaque joueur), **Observer** (événements de la partie),
**Command** (actions), **Adapter** (modèle de la table Swing).
