#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MAX_LINES=400
FAILED=0

should_skip() {
  local file="$1"
  [[ "$file" == *node_modules* ]] && return 0
  [[ "$file" == *"/build/"* ]] && return 0
  [[ "$file" == *"/dist/"* ]] && return 0
  [[ "$file" == *"/.git/"* ]] && return 0
  [[ "$file" == *package-lock.json ]] && return 0
  [[ "$file" == *generated* ]] && return 0
  [[ "$file" == *.min.js ]] && return 0
  return 1
}

while IFS= read -r -d '' file; do
  should_skip "$file" && continue
  case "$file" in
    *.java|*.js|*.jsx|*.ts|*.tsx) ;;
    *) continue ;;
  esac
  lines=$(wc -l < "$file" | tr -d ' ')
  if [ "$lines" -gt "$MAX_LINES" ]; then
    echo "ERROR: $file has $lines lines (limit: $MAX_LINES)"
    FAILED=1
  fi
done < <(find "$ROOT/backend" "$ROOT/frontend" -type f \( \
  -name '*.java' -o -name '*.js' -o -name '*.jsx' -o -name '*.ts' -o -name '*.tsx' \
  \) -print0 2>/dev/null)

if [ "$FAILED" -eq 1 ]; then
  echo ""
  echo "Line count check failed (max $MAX_LINES lines per source file)."
  exit 1
fi

echo "Line count check passed (max $MAX_LINES lines per source file)."
