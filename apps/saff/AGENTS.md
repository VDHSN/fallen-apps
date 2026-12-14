# Saffron (apps/saff)

The shared rules in the root [AGENTS.md](../../AGENTS.md) apply. Gradle modules: `:apps:saff:app`, `:apps:saff:designsystem`, `:apps:saff:lint-rules`, `:apps:saff:konsist`. Commit scope: `saff`.

## Tooling
- `mise run check saff` runs the debug build, Android lint, the Konsist tests and workflow lint; `check:full saff` adds the release build (R8). Screenshots: `screenshot:verify saff`, `screenshot:record saff`.
- Keep the how-to guides in `docs/saff/how-tos/` at the repo root accurate: when a change affects a feature a guide covers (UI labels, steps, settings, limits), update that guide in the same PR. Add a guide, and link it from `docs/saff/how-tos/index.md`, for new user-facing features.

## Design system
- Use `Saffron.colors/typography/spacing/sizes`. New components use the `S` prefix.
- For picking one of a few options, use `SSegmentedControl` (with a caption describing the selected option when labels are short), not radio buttons.
- Icons are hand-drawn vectors named `saffron_ic_*` in `:apps:saff:designsystem`.
- Browse components in any build: Search settings → Developer → Component catalog.
