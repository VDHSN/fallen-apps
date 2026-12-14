# Iris (apps/iris)

The shared rules in the root [AGENTS.md](../../AGENTS.md) apply. Gradle modules: `:apps:iris:app`, `:apps:iris:designsystem`, `:apps:iris:lint-rules`, `:apps:iris:konsist`. Commit scope: `iris`.

## Tooling
- `mise run check iris` runs workflow lint, Android lint, the Konsist tests and the debug build; `mise run lint iris` runs Android lint alone. Screenshots: `screenshot:verify iris`, `screenshot:record iris`.
- The asset generators in `tools/` (`lutgen`, `graingen`) are plain Python 3; run them from `apps/iris`.

## Design system
- Use `Iris.colors/typography/spacing/sizes`. New components use the `I` prefix. Screen composables live in `app.iris.ui`.
- Icons are hand-drawn vectors named `iris_ic_*` in `:apps:iris:designsystem`.
- Browse components in a debug build: launch the "Iris catalog" launcher entry.
