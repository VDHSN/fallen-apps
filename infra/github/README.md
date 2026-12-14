# infra/github

Manages the `fallen-apps` repository, its ruleset and `release-<app>` environments.

State is local (`terraform.tfstate`, gitignored). Never commit it.

## Apply

1. Export a token with repo + admin rights: `export GITHUB_TOKEN=...`
2. `terraform init`
3. Push history first, since the repo already exists (empty) and the default branch needs `trunk`:
   `git remote add origin git@github.com:VDHSN/fallen-apps.git && git push -u origin trunk`
4. `terraform apply` (imports the existing repo, then sets its settings, trunk as default branch, ruleset, environments).

Secrets (per `release-<app>` environment, and repo-level `DEBUG_KEYSTORE_BASE64`) are set manually.

## Manual settings (not supported by provider 6.13)

Set in the GitHub UI after the first apply:

- Settings > General > Releases: enable **Immutable releases**.
- Settings > General > Pull Requests: restrict PR creation to **collaborators only**.
- Settings > Actions > General: **Require approval for all external contributors** (fork pull request workflows).
- Settings > Advanced Security: enable **Private vulnerability reporting**.
