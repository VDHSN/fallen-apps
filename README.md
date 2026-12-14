# fallen-apps

Android apps built in one Gradle build.

| App | What it is | Application ID |
| --- | --- | --- |
| [Saffron](apps/saff/README.md) (`saff`) | A minimal, fast Android launcher | `com.vdhsn.saff.launcher` |
| [Iris](apps/iris/README.md) (`iris`) | A plain video camera with the look of Super 8 and 16mm film | `com.vdhsn.iris` |

The public sites and privacy policies are at <https://vdhsn.github.io/fallen-apps/>, served by GitHub Pages from `docs/` on trunk (`docs/<app>/`).

## Development

```sh
./bootstrap.sh          # once: installs mise, JDK 21 and the Android SDK
mise run build saff     # debug APK of an app (saff or iris)
mise run check iris     # debug build, Android lint, architecture tests and workflow lint
```

Every task that acts on an app takes its name as the argument.

| Task | What it does |
| --- | --- |
| `setup`, `setup:sdk` | Install the pinned Android SDK and prepare a fresh checkout |
| `build <app>` | Build the debug APK |
| `build:release <app>`, `bundle:release <app>` | Build the release APK or AAB (signed when `KEYSTORE_*` variables are set) |
| `check <app>` | Debug build, Android lint, Konsist architecture tests and workflow lint |
| `check:full <app>` | `check` plus the release build (R8); run by CI |
| `lint <app>` | Android lint alone |
| `lint:ci` | Lint the GitHub workflows with actionlint |
| `screenshot:record <app>`, `screenshot:verify <app>` | Record or verify the screenshot goldens |
| `install <app>` | Build and install the debug APK on a connected device |
| `clean` | Remove build outputs |
| `keys:release <app>`, `keys:debug` | Generate signing keystores and print their base64 |

## Project structure

```
apps/<app>/        app, designsystem, lint-rules and konsist modules (:apps:<app>:<module>)
build-logic/       convention plugins (fallen.*)
gradle/            version catalog and wrapper
.github/           CI, release and promote workflows, release scripts, repo-setup.sh (gh repo settings)
mise.toml          tools and tasks
```

Each app keeps its own design system; nothing is shared between apps yet.

## CI and releases

CI builds only the apps whose files, or the shared build files, changed; the `ci-ok` job is the required check. Releases are per app, versioned from Conventional Commits and tagged `<app>-v<semver>`. See [RELEASING.md](RELEASING.md).

## Contributing

Use [Conventional Commits](https://www.conventionalcommits.org/) scoped to the app (`feat(saff): ...`), rebase onto `trunk`, and PRs are rebase-merged. See [AGENTS.md](AGENTS.md) for the project principles.

## License

[GPLv3](LICENSE)
