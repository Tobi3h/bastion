#!/bin/sh
# Utilitaire partagé par les hooks (ce n'est pas un hook lui-même).
# Usage : sh .githooks/verifier-index.sh <étapes maven...>
#
# On vérifie une COPIE EXACTE de ce qui va être commité (l'index Git), pas les
# fichiers du disque : un fichier corrigé mais pas « git add » ne doit pas
# passer, et un brouillon non ajouté ne doit pas bloquer le commit.
# En cas d'échec, seules les lignes utiles ([WARN] fichier:ligne, [ERROR]) sont affichées.

copie=$(mktemp -d)
trap 'rm -rf "$copie"' EXIT
git checkout-index -a --prefix="$copie/"

if mvn -B -f "$copie/pom.xml" "$@" > "$copie/.mvn.log" 2>&1; then
    exit 0
fi

grep -E '^\[(WARN|ERROR)\]' "$copie/.mvn.log" \
    | grep -vE 'Help 1|-e switch|-X switch|For more information|Failed to execute goal|^\[ERROR\] *$' \
    | sed "s|$copie/||g"
exit 1
