#!/usr/bin/env bash
# Configures the GitHub repo idempotently with gh; safe to re-run.
# Needs `gh auth login` as an admin of the org. Push trunk first, the default branch and ruleset need it.
# The ci-ok check is required on trunk; REQUIRE_CI_OK=0 drops it (e.g. a fresh repo before CI has run).
set -euo pipefail
repo="${REPO:-VDHSN/fallen-apps}"
apps=(saff iris)
api() { gh api --silent -H "X-GitHub-Api-Version: 2022-11-28" "$@"; }

gh api "repos/$repo/branches/trunk" --silent 2>/dev/null || { echo "trunk is not on GitHub yet: git push -u origin trunk, then re-run" >&2; exit 1; }

echo "repo settings"
api -X PATCH "repos/$repo" --input - <<'JSON'
{
  "visibility": "public",
  "has_issues": true,
  "has_projects": false,
  "has_wiki": false,
  "allow_merge_commit": false,
  "allow_squash_merge": false,
  "allow_rebase_merge": true,
  "allow_auto_merge": true,
  "delete_branch_on_merge": true,
  "pull_request_creation_policy": "collaborators_only",
  "default_branch": "trunk"
}
JSON

echo "GitHub Pages (legacy build from trunk /docs)"
pages='{"build_type":"legacy","source":{"branch":"trunk","path":"/docs"}}'
if gh api "repos/$repo/pages" --silent 2>/dev/null; then api -X PUT "repos/$repo/pages" --input - <<<"$pages"
else api -X POST "repos/$repo/pages" --input - <<<"$pages"; fi

echo "immutable releases, private vulnerability reporting, external contributor approval"
api -X PUT "repos/$repo/immutable-releases"
api -X PUT "repos/$repo/private-vulnerability-reporting"
api -X PUT "repos/$repo/actions/permissions/fork-pr-contributor-approval" -f approval_policy=all_external_contributors

echo "trunk ruleset"
status_check=""
[ "${REQUIRE_CI_OK:-1}" != 1 ] || status_check=',{"type":"required_status_checks","parameters":{"strict_required_status_checks_policy":false,"required_status_checks":[{"context":"ci-ok"}]}}'
ruleset=$(cat <<JSON
{
  "name": "trunk",
  "target": "branch",
  "enforcement": "active",
  "conditions": {"ref_name": {"include": ["~DEFAULT_BRANCH"], "exclude": []}},
  "rules": [
    {"type": "deletion"},
    {"type": "non_fast_forward"},
    {"type": "required_linear_history"},
    {"type": "pull_request", "parameters": {
      "required_approving_review_count": 0,
      "dismiss_stale_reviews_on_push": false,
      "require_code_owner_review": false,
      "require_last_push_approval": false,
      "required_review_thread_resolution": false,
      "allowed_merge_methods": ["rebase"]
    }}$status_check
  ]
}
JSON
)
id=$(gh api "repos/$repo/rulesets" --jq '.[] | select(.name == "trunk") | .id')
if [ -n "$id" ]; then api -X PUT "repos/$repo/rulesets/$id" --input - <<<"$ruleset"
else api -X POST "repos/$repo/rulesets" --input - <<<"$ruleset"; fi

for app in "${apps[@]}"; do
  env="release-$app"
  echo "environment $env (trunk only)"
  api -X PUT "repos/$repo/environments/$env" --input - <<<'{"deployment_branch_policy":{"protected_branches":false,"custom_branch_policies":true}}'
  policies="repos/$repo/environments/$env/deployment-branch-policies"
  [ -n "$(gh api "$policies" --jq '.branch_policies[] | select(.name == "trunk" and .type == "branch") | .id')" ] ||
    api -X POST "$policies" -f name=trunk -f type=branch
done
echo "done: $repo"
