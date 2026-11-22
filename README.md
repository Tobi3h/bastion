# Bastion

Jeu de stratégie au tour par tour sur grille, de 2 à n combattants.
Projet de CC de Génie Logiciel (L3 Info, SINFL5A1, Université de Caen).

**Équipe** : Boris AMOUSSOU · Kotchikpa AKPO · Corentin JAYET · Tobi OLADIKPIKPO (coordination)

---

## Installation

Prérequis : JDK 21 ou plus, Maven 3.9 ou plus, Git. Sous Windows, utiliser Git Bash.

```bash
git clone https://redmine-etu.unicaen.fr/git/genie-logiciel-akpo-amoussou-jayet-oladikpikpo
cd genie-logiciel-akpo-amoussou-jayet-oladikpikpo
sh scripts/installer-hooks.sh     # à faire une fois après le clone
mvn verify                        # doit finir sur BUILD SUCCESS
java -jar target/bastion.jar      # lance le programme
```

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
│   │   └── resources/       ← bastion.properties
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
| `bastion.vue` | Interface Swing |
| `bastion.controleur` | Transmission des actions du joueur au modèle |
| `bastion.console` | Mode console |

Sens des dépendances : `vue / controleur / console` → `match` → `ia` → `modele` → `config`.
Le modèle (`bastion.modele` et ses sous-packages) n'importe jamais `vue`, `controleur`, `console` ni Swing.
