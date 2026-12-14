# Agent principles

- Write everything as a pure function.
- When calling an API or something stateful (like a data store), always wrap it in a service and depend on an interface abstraction from the pure functions.
- Do not write unit tests unless explicitly asked for them.
- Write the minimal amount of code. Do not cover edge cases without consent; always present the potential edge cases to the user. Do cover common, obvious defensive programming techniques.
- Always use the Question tool to ask questions. Never leave open questions unanswered; proactively ask them.
- Act as a design partner: proactively offer different approaches when one seems better, unless told otherwise.
- Always prefer sub agents, using Sonnet or a small task model, for all work, so the main thread stays open for discussion and rapid follow-ups.
- Use the Conventional Commits (enforced by `.githooks/commit-msg`, installed by `./bootstrap.sh`) format for every commit message, scoped to the app it changes (e.g. `feat(saff): ...`, `fix(iris): ...`). Changes to shared build files (`gradle/`, `build-logic/`, `mise.toml`, root Gradle files) and to the repo itself use `chore:`, `build:` or `ci:` without an app scope.
- Commit early and often. Every commit must build and run.
- Merge PRs with rebase merge, so every Conventional Commit lands on trunk and shows in the release changelog.
- Eagerly delete dead code without asking.
- Always prefer reusing existing functions over writing new ones.
- Never write migration code (database, settings, data formats) unless explicitly asked; call it out and ask for guidance first.
- Update branches by rebasing onto trunk, never by merging trunk in, so rebase merges stay clean.

## Monorepo

One Gradle build for every app. Apps live in `apps/<app>/` with modules `app`, `designsystem`, `lint-rules` and `konsist` (Gradle paths `:apps:<app>:<module>`). Shared build logic is in `build-logic/` (convention plugins `fallen.*`) and versions are in `gradle/libs.versions.toml`.

| App | Application ID | Guide |
| --- | --- | --- |
| saff | `com.vdhsn.saff.launcher` | [apps/saff/AGENTS.md](apps/saff/AGENTS.md) |
| iris | `com.vdhsn.iris` | [apps/iris/AGENTS.md](apps/iris/AGENTS.md) |

Each app keeps its own design system (`S` prefix in saff, `I` prefix in iris); nothing is shared between them yet. Read the app's guide before changing it.

## Tooling
- The project uses mise for tools and tasks; run `./bootstrap.sh` once.
- Use `mise run <task> <app>` (`build`, `check`, `check:full`, `lint`, `screenshot:verify`, `screenshot:record`, `install`, `keys:release`) with `saff` or `iris` instead of direct gradlew/sdkmanager/keytool calls unless no task covers it. `setup`, `lint:ci`, `keys:debug` and `clean` take no app.
- Public sites and privacy policies live in `docs/<app>/` at the repo root (GitHub Pages, https://vdhsn.github.io/fallen-apps/); internal docs stay in `apps/<app>/docs/`. Docs-only changes build no app.
- CI builds only the apps whose files (or the shared build files) changed. Releases are per app: tags `<app>-v<semver>`, see [RELEASING.md](RELEASING.md).

## Architecture note
- Purity is strict everywhere, including UI: state changes go through pure reducers (`(State, Event) -> State`, MVI-style). Activities, ViewModels and Composables only wire events to reducers and services.

## Design system
- UI components come from the app's `:designsystem` (tokens, then `atoms`, `molecules`, `organisms`). Screens in `:app` compose those only: no material3, and no hard-coded `Color`, `dp` or `sp`. Lint and the Konsist tests enforce this.
- New components: the app's prefix, in the package for their level. Lower levels never import higher ones. Give each a `<Name>States` `@Preview` + `@ShowkaseComposable` (or `@PreviewedBy("<Name>States")` when a preview can't call it directly, e.g. dialogs).
- Check with `mise run check <app>` (builds, lint, Konsist) and `mise run screenshot:verify <app>`. After an intended visual change, run `mise run screenshot:record <app>` and commit the goldens.
- Always add the screenshots from verification to the PR for reviewers.

## Git & Workflows

- All worktrees must be created in `.worktrees/` and match the branch name
- Always create worktrees for any editing task unless directed by the user otherwise
- Eagerly clean up local worktrees when they are merged, or you have finished working with them
- Push your work up to the remote often.
- Open PRs in draft first. Move them to ready for review when you are ready for them to be looked at for merge.
