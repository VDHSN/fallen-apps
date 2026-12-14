# Releasing

Each app releases on its own. On every push to `trunk` the release workflow computes, for every app, the next semver from the Conventional Commits since the app's last `<app>-v*` tag, counting only commits that touch `apps/<app>/` or the shared build files (`gradle/`, `build-logic/`, `mise.toml`, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`). `feat` bumps the minor version, `fix` and `perf` the patch version, and `!` or a `BREAKING CHANGE` footer the major version (the minor version while the app is below 1.0). An app with nothing releasable is skipped, and the first release is `0.1.0`.

A release builds a signed, minified APK and AAB (`<app>-<version>.apk`, `<app>-<version>.aab`), publishes them as a pre-release `<app>-v<version>` with a changelog, and uploads the AAB with its R8 mapping to the Play **closed testing (alpha)** track. The versionCode is `VERSION_CODE_OFFSET + run_number * 10 + run_attempt` (repo variable, default 10000, above the codes shipped from the old saff and iris repos), so re-runs get a fresh, higher value. The release notes start with a `<!-- version-code: N -->` line, used by promotion; do not delete it.

Pull requests (and trunk pushes) run CI for the apps they touch and attach a debug APK (`<app>-debug-apk`) to the run. Same-repo PRs get a sticky comment per app with the download link. The `ci-ok` job is the one required status check.

## One-time setup per app: environment secrets

Releases run in the GitHub environment `release-<app>` (created by `infra/github`, limited to `trunk`). Generate the keystore locally (never commit it; `*.jks` is gitignored) and print its base64:

```sh
mise run keys:release saff     # or iris
```

Add these secrets to the environment (Settings -> Environments -> `release-<app>`):

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | the base64 output of the task |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | the app name (or the alias you chose) |
| `KEY_PASSWORD` | key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | service account JSON, see Google Play (optional) |

The release job fails with an error naming the missing secret. Back the keystore and passwords up somewhere safe. Losing them means users can no longer update the app. With Play App Signing the keystore is the upload key.

## Debug signing key

PR debug APKs are signed with one key shared by all apps so a newer PR build installs over an older one. Without it each CI runner generates a fresh debug key and the install fails with a signature mismatch.

```sh
mise run keys:debug
```

Add the base64 output as the **repository** secret `DEBUG_KEYSTORE_BASE64`. Without it (forks, or not yet configured) the build logs a warning and falls back to the default debug key. Phones with an older PR build must uninstall it once, since the old build used a different key.

## Build variables

The convention plugin `fallen.android.signing` reads `VERSION_CODE`, `VERSION_NAME`, `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` and `DEBUG_KEYSTORE_FILE` from the environment, identically for every app. Release builds without `KEYSTORE_FILE` are unsigned.

## Promoting to stable

Edit the pre-release, write a summary above the `<!-- changelog -->` line, untick "Set as a pre-release", and save. The Promote workflow rewrites the notes as your summary, the marker, and a changelog of the app's commits since its previous stable release, then moves the release's versionCode from alpha to the Play **production** track as a **draft**, with the notes (cut at the last whole line under Play's 500 characters) as en-US notes. The AAB is not uploaded again, since Play rejects a duplicate versionCode. Open Play Console, review the draft and send it for review manually.

To promote an app by hand, run the Promote workflow (Actions -> Promote -> Run workflow) with the app and version.

## Google Play

Per app, once:

1. Create the app in Play Console and upload the first release by hand (download `<app>-<version>.aab` from a pre-release). The API cannot create the first release.
2. Enable Play App Signing with a Google-managed key. The release keystore becomes the upload key.
3. In Google Cloud, create a service account and a JSON key for it. Enable the Google Play Android Developer API on that project.
4. In Play Console under Users and permissions, invite the service account's email and grant it release permissions for the app.
5. Add the JSON as `PLAY_SERVICE_ACCOUNT_JSON` in the `release-<app>` environment. Without it the Play steps log a warning and are skipped.

Application IDs: `com.vdhsn.saff.launcher` (saff) and `com.vdhsn.iris` (iris). App specifics are in [apps/saff/RELEASING.md](apps/saff/RELEASING.md) and [apps/iris/RELEASING.md](apps/iris/RELEASING.md).
