"""Génère, à partir du code Java, les diagrammes de classes détaillés des annexes du rapport.

Chaque classe y apparaît avec ses attributs et ses méthodes (signatures simplifiées), sans
associations : les classes sont simplement rangées en grille, paquet par paquet.

Usage : python3 generer_annexes.py <dossier src/main/java> <dossier de sortie>
"""
import os
import re
import sys

SOURCES, SORTIE = sys.argv[1], sys.argv[2]

ANNEXES = [
    ("annexe-partie", "La classe Partie et l'interface Plateau",
     ["modele/partie", "modele/plateau"], 2, {"Partie", "Plateau"}),
    ("annexe-partie-suite", "Le reste du paquet modele.partie",
     ["modele/partie"], 3, "sauf Partie"),
    ("annexe-action", "Paquet modele.action", ["modele/action"], 2),
    ("annexe-combattant", "Paquet modele.combattant", ["modele/combattant"], 3),
    ("annexe-grille", "Paquets modele.grille, modele.engin et modele.generation",
     ["modele/grille", "modele/engin", "modele/generation"], 3),
    ("annexe-evenement", "Paquet modele.evenement", ["modele/evenement"], 4),
]

STYLE = """!pragma layout smetana
skinparam dpi 200
skinparam shadowing false
skinparam defaultFontName DejaVu Sans
skinparam defaultFontSize 13
skinparam classAttributeIconSize 0
skinparam classBackgroundColor #FFFFFF
skinparam classBorderColor #1A365D
skinparam classBorderThickness 1.2
skinparam classHeaderBackgroundColor #E8EEF6
skinparam arrowColor #1A365D
hide circle
"""

DECL = re.compile(r"^public\s+(?:final\s+|abstract\s+|sealed\s+)*(class|interface|record|enum)\s+(\w+)"
                  r"(?:<[^>]*>)?\s*(\(([^)]*)\))?")
CHAMP = re.compile(r"^    (?=\S)(private|protected|public)\s+(static\s+)?(final\s+)?(transient\s+)?([\w<>\[\], ?]+?)\s+(\w+)\s*(=|;)")
METHODE = re.compile(r"^    (?=\S)(?:@\w+\s+)?((?:(?:public|protected|private|static|default|abstract|final|synchronized)\s+)*)"
                     r"(<[^>]+>\s+)?([\w<>\[\], ?.]+?\s+)?(\w+)\s*\(([^)]*)\)\s*(throws [\w, .]+)?\s*[{;]")
VISIBILITE = {"public": "+", "protected": "#", "private": "-"}


def simplifier_parametres(texte):
    if not texte.strip():
        return ""
    noms = []
    profondeur, courant = 0, ""
    for car in texte:
        profondeur += car == "<"
        profondeur -= car == ">"
        if car == "," and profondeur == 0:
            noms.append(courant)
            courant = ""
        else:
            courant += car
    noms.append(courant)
    resultat = []
    for p in noms:
        morceaux = p.replace("final ", "").strip().split()
        if len(morceaux) >= 2:
            resultat.append(morceaux[-1] + " : " + " ".join(morceaux[:-1]))
    return ", ".join(resultat)


def lire_classe(chemin):
    texte = open(chemin, encoding="utf-8").read()
    texte = re.sub(r"/\*.*?\*/", "", texte, flags=re.S)
    texte = re.sub(r"//[^\n]*", "", texte)
    brutes = texte.split("\n")
    lignes = []                          # une déclaration sur plusieurs lignes est recollée
    i = 0
    while i < len(brutes):
        ligne = brutes[i]
        while ligne.count("(") > ligne.count(")") and i + 1 < len(brutes):
            i += 1
            ligne += " " + brutes[i].strip()
        lignes.append(ligne)
        i += 1
    genre, nom, composants = None, None, ""
    for ligne in lignes:
        m = DECL.match(ligne)
        if m:
            genre, nom, composants = m.group(1), m.group(2), m.group(4) or ""
            break
    if nom is None:
        return None
    attributs, methodes = [], []
    if genre == "enum":                  # les constantes de l'énumération, avant le premier « ; »
        corps = texte[texte.index("{", texte.index("enum " + nom)) + 1:]
        corps = corps[:corps.index(";")]
        attributs += re.findall(r"\b([A-Z][A-Z_]+)\b", corps)
    if genre == "record" and composants:
        for c in simplifier_parametres(composants).split(", "):
            if c:
                attributs.append("- " + c)
    for ligne in lignes:
        m = CHAMP.match(ligne)
        if m:
            statique = "{static} " if m.group(2) else ""
            attributs.append(f"{VISIBILITE[m.group(1)]} {statique}{m.group(6)} : {m.group(5).strip()}")
            continue
        m = METHODE.match(ligne)
        if m and m.group(4).isupper():
            continue                        # constante d'énumération, déjà listée
        if m and m.group(4) not in ("if", "for", "while", "switch", "return", "catch", "new", "else"):
            modificateurs = m.group(1) or ""
            vis = "+"
            for mot, symbole in VISIBILITE.items():
                if mot in modificateurs.split():
                    vis = symbole
            if genre != "interface" and not any(v in modificateurs.split() for v in VISIBILITE):
                vis = "~"
            if vis == "-":
                continue                    # les méthodes privées alourdiraient le diagramme
            type_retour = (m.group(3) or "").strip()
            statique = "{static} " if "static" in modificateurs.split() else ""
            abstraite = "{abstract} " if "abstract" in modificateurs.split() else ""
            signature = f"{m.group(4)}({simplifier_parametres(m.group(5))})"
            if type_retour and m.group(4) != nom:
                signature += " : " + type_retour
            methodes.append(f"{vis} {statique}{abstraite}{signature}")
    return genre, nom, attributs, methodes


def entete(genre, nom, chemin):
    texte = open(chemin, encoding="utf-8").read()
    if genre == "interface":
        return f"interface {nom} <<interface>>"
    if genre == "enum":
        return f"enum {nom} <<enum>>"
    if genre == "record":
        return f'class {nom} <<record>>'
    if re.search(r"public\s+abstract\s+class", texte):
        return f"abstract class {nom} <<abstract>>"
    return f"class {nom}"


for entree in ANNEXES:
    fichier, titre, dossiers, colonnes = entree[:4]
    filtre = entree[4] if len(entree) > 4 else None
    classes = []
    for dossier in dossiers:
        racine = os.path.join(SOURCES, "bastion", dossier)
        for f in sorted(os.listdir(racine)):
            if f.endswith(".java") and f != "package-info.java":
                lue = lire_classe(os.path.join(racine, f))
                if lue and isinstance(filtre, set) and lue[1] not in filtre:
                    continue
                if lue and filtre == "sauf Partie" and lue[1] == "Partie":
                    continue
                if lue:
                    classes.append((lue, os.path.join(racine, f)))
    lignes = ["@startuml", STYLE]
    for (genre, nom, attributs, methodes), chemin in classes:
        lignes.append(entete(genre, nom, chemin) + " {")
        lignes += ["  " + a for a in attributs]
        lignes.append("  --")
        lignes += ["  " + m for m in methodes]
        lignes.append("}")
    noms = [lue[1] for lue, _ in classes]
    for i in range(0, len(noms), colonnes):
        rangee = noms[i:i + colonnes]
        for a, b in zip(rangee, rangee[1:]):
            lignes.append(f"{a} -[hidden]right- {b}")
        if i + colonnes < len(noms):
            lignes.append(f"{noms[i]} -[hidden]down- {noms[i + colonnes]}")
    lignes.append("@enduml")
    open(os.path.join(SORTIE, fichier + ".puml"), "w", encoding="utf-8").write("\n".join(lignes) + "\n")
    print(fichier, ":", len(classes), "classes")
