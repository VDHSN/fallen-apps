# Releasing Iris

Releases follow the monorepo flow in [RELEASING.md](../../RELEASING.md): tags `iris-v<semver>`, environment `release-iris`, Play package `com.vdhsn.iris`.

- Pull requests build a debug APK (`com.vdhsn.iris.debug`, "Iris debug"), uploaded as the `iris-debug-apk` artifact. It installs next to the release app.
- A releasable commit on `trunk` publishes `iris-<version>.apk` and `iris-<version>.aab` as a pre-release `iris-v<version>` and uploads the AAB to Play closed testing. Promote it to stable to move it to the Play production track as a draft. Pre-1.0 releases start at `0.1.0`.
- The release keystore is also the Google Play **upload key**. Play App Signing holds the app signing key, so register the upload key's certificate in the Play Console when creating the app.

## Application ID

The application ID is `com.vdhsn.iris` (the Kotlin namespace stays `app.iris`). It replaced `app.iris`, so a phone with an older build must uninstall it once before installing a new one.
