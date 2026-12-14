#!/usr/bin/env bash
# Usage: next-version.sh <app>  -> next semver for the app from the Conventional Commits since its last
# <app>-v* tag, or nothing when no commit is releasable. Only commits touching the app or shared build files count.
set -euo pipefail
app=$1
. "$(dirname "$0")/app.sh" "$app"
last=$(git describe --tags --abbrev=0 --match "$app-v*" 2>/dev/null || true)
range=${last:+$last..}HEAD
base=${last#"$app"-v}; base=${base:-0.0.0}
IFS=. read -r maj min pat <<< "$base"
subjects=$(git log --no-merges --format=%s "$range" -- "${scope[@]}")
bodies=$(git log --no-merges --format=%B "$range" -- "${scope[@]}")
bump=none
if grep -qE '^[a-z]+(\([^)]*\))?!:' <<< "$subjects" || grep -q '^BREAKING[ -]CHANGE' <<< "$bodies"; then bump=major
elif grep -qE '^feat(\([^)]*\))?:' <<< "$subjects"; then bump=minor
elif grep -qE '^(fix|perf)(\([^)]*\))?:' <<< "$subjects"; then bump=patch
fi
[ "$bump" != none ] || exit 0
if [ -z "$last" ]; then maj=0; min=1; pat=0
else
  [ "$bump" = major ] && [ "$maj" = 0 ] && bump=minor
  case $bump in
    major) maj=$((maj+1)); min=0; pat=0;;
    minor) min=$((min+1)); pat=0;;
    patch) pat=$((pat+1));;
  esac
fi
echo "$maj.$min.$pat"
