#!/usr/bin/env bash
# Usage: changelog.sh <app> [git-range]  -> grouped Conventional Commit subjects touching the app on stdout
set -euo pipefail
. "$(dirname "$0")/app.sh" "$1"
shift
subjects=$(mktemp)
git log --no-merges --format=%s "$@" -- "${scope[@]}" > "$subjects"
section() { # title, regex
  local out; out=$(grep -E "$2" "$subjects" | sed 's/^/- /' || true)
  [ -n "$out" ] && printf '## %s\n%s\n\n' "$1" "$out"
  return 0
}
section Features '^feat(\(.+\))?!?:'
section Fixes '^fix(\(.+\))?!?:'
out=$(grep -vE '^(feat|fix)(\(.+\))?!?:' "$subjects" | sed 's/^/- /' || true)
[ -n "$out" ] && printf '## Other\n%s\n' "$out"
rm -f "$subjects"
