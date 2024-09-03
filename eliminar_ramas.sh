#!/bin/bash

# Lista de ramas a eliminar
branches=(
  "1024-error-inicializar-datos-ias-pasadas"
  "1061-el-filtro-de-autenticacion-mediante-token-bloquea-la-ruta-principal-en-pre"
  "1064-seccion-mantenimiento-rentabilidad"
  # Agrega más ramas según sea necesario
)

# Eliminar ramas locales si existen
for branch in "${branches[@]}"; do
  if git show-ref --verify --quiet refs/heads/"$branch"; then
    git branch -d "$branch"
  else
    echo "Branch '$branch' not found locally"
  fi
done

# Eliminar ramas remotas si existen
for branch in "${branches[@]}"; do
  if git ls-remote --exit-code --heads origin "$branch"; then
    git push origin --delete "$branch"
  else
    echo "Branch '$branch' not found remotely"
  fi
done