#!/bin/sh
# À lancer UNE fois, juste après le clone : sh scripts/installer-hooks.sh
# Branche les hooks versionnés du dossier .githooks/ sur ton dépôt local.

set -e
cd "$(git rev-parse --show-toplevel)"

# 1. Git va chercher les hooks dans .githooks/ (versionné) au lieu de .git/hooks/ (non versionné)
git config core.hooksPath .githooks

# 2. Toujours créer un commit de fusion, sinon le hook pre-merge-commit ne se déclenche pas
git config merge.ff false

# 3. "git pull" rebase au lieu de créer des fusions parasites sur master
git config pull.rebase true

chmod +x .githooks/*

echo "Hooks installés :"
echo "  - pre-commit       : vérifie le style à chaque commit"
echo "  - pre-merge-commit : vérifie style + tests à chaque fusion"
