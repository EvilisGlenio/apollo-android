#!/usr/bin/env bash
# Conta as linhas alteradas em relação à base (padrão: origin/main), sem os
# arquivos de controle do harness. Sai com 1 acima do limite (padrão 400).
set -euo pipefail
base="${1:-origin/main}"
limite="${LIMITE_PR:-400}"
git fetch -q origin "${base#origin/}" 2>/dev/null || true
linhas=$(git diff --numstat "$base"...HEAD -- . ':(exclude)features.json' ':(exclude)progress.md' ':(exclude)gradle/wrapper/*' \
  | awk '$1 != "-" { s += $1 + $2 } END { print s + 0 }')
echo "Linhas alteradas: $linhas (limite $limite)"
if [ "$linhas" -gt "$limite" ]; then
  echo "PR grande demais: divida em PRs menores." >&2
  exit 1
fi
