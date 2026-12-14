# Releasing Saffron

Releases follow the monorepo flow in [RELEASING.md](../../RELEASING.md): tags `saff-v<semver>`, environment `release-saff`, Play package `com.vdhsn.saff.launcher`.

- Pull requests build a debug APK (`com.vdhsn.saff.launcher.debug`, "Saffron debug"), which installs next to the release app.
- Releases publish `saff-<version>.apk` and `saff-<version>.aab` as a pre-release `saff-v<version>`. Promote it to stable to move it to the Play production track as a draft.
