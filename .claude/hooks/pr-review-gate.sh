#!/usr/bin/env bash
# PreToolUse(Bash): bloqueia "gh pr create" sem o selo de review do HEAD atual.
# O selo (.git/review-ok com o SHA do HEAD) só é gravado pela skill abrir-pr.
set -uo pipefail
entrada=$(cat)
comando=$(printf '%s' "$entrada" | sed -n 's/.*"command"[[:space:]]*:[[:space:]]*"\(.*\)".*/\1/p' | head -1)
case "$comando" in
  *"gh pr create"*|*"gh api"*"/pulls"*"-X POST"*|*"gh api -X POST"*"/pulls"*) ;;
  *) exit 0 ;;
esac
gitdir=$(git rev-parse --git-dir 2>/dev/null) || exit 0
head=$(git rev-parse HEAD 2>/dev/null) || exit 0
if [ -f "$gitdir/review-ok" ] && [ "$(cat "$gitdir/review-ok")" = "$head" ]; then
  exit 0
fi
echo "Bloqueado: falta o review do HEAD ($head). Rode a skill abrir-pr, que revisa o diff e grava o selo." >&2
exit 2
