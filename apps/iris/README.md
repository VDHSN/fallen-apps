# Iris

**A plain video camera for Android with the look of Super 8 and 16mm film.**

[![CI](https://img.shields.io/github/actions/workflow/status/VDHSN/fallen-apps/ci.yml?branch=trunk)](https://github.com/VDHSN/fallen-apps/actions/workflows/ci.yml)
[![License: GPLv3](https://img.shields.io/badge/license-GPLv3-blue.svg)](../../LICENSE)
![Min SDK](https://img.shields.io/badge/min%20SDK-29-green)

Pick a format and a film stock, record, and each clip is saved to your gallery right away. The viewfinder and the recording use the same rendered frame, so what you see is what you get. Iris is free, with no ads and no in-app purchases.

## Features

- **Two formats**: Super 8 (18 fps, 1/40 s shutter, coarser grain, stronger softness, weave and fade) and 16mm (24 fps, 1/50 s shutter, finer and subtler)
- **Seven film stocks**: Vision3 50D, 200T, 250D and 500T, Ektachrome 100D, Tri-X (black and white) and Kodachrome-inspired, each an in-house 3D LUT with its own grain and halation, built from Kodak's published datasheet curves (Kodachrome-inspired excepted)
- **Film effects**, rendered every frame in one OpenGL ES 3.0 shader: moving grain, halation, gate weave, flicker, vignette, exposure drift, colour fringing, lens flare, light leaks, edge fog, hairs in the gate (switchable), dust, and a faded print tone
- **Optional film gate overlay** with sprocket hole and neighbouring frames, off by default
- **Camera-style controls**: automatic exposure on a fixed film shutter with an f-stop needle, AE lock, Backlight +1, 85 filter (Daylight or Tungsten), power zoom, manual focus with a split-image aid, and fade in and out
- **Sound** from the microphone, recorded as AAC alongside the video
- **720p, 4:3 H.264 MP4**, saved to `Movies/Iris`
- **Standby** after two minutes without a touch, to save battery

The full list of looks and behaviours is in the [product requirements](docs/iris-prd.md).

## Privacy

Iris requests the camera and microphone permissions. It has no internet permission, no accounts, no ads, no analytics and no crash reporting. Clips are written to your device and nothing leaves it. See the [privacy policy](https://vdhsn.github.io/fallen-apps/iris/privacy).

## Install

Download the latest APK from [GitHub Releases](https://github.com/VDHSN/fallen-apps/releases) and install it. Requires Android 10 or newer and a device with OpenGL ES 3.0. Google Play preparation is covered in the [Play Store guide](docs/play-store/README.md).

## Development

Iris lives in the [fallen-apps](../../README.md) monorepo. Run the one-time `./bootstrap.sh` at the repository root, then:

```sh
mise run build iris        # debug APK
mise run check iris        # workflow lint, Android lint, architecture tests and debug build
mise run install iris      # install the debug APK on a connected device
```

Tasks that take an app: `build`, `build:release`, `bundle:release`, `check`, `check:full`, `lint`, `screenshot:record`, `screenshot:verify` (design-system goldens), `install` and `keys:release`. See the [root README](../../README.md) for the full list.

The debug build installs next to the release app as "Iris debug" (`com.vdhsn.iris.debug`).

## Tech stack

Kotlin and Jetpack Compose, CameraX with Camera2 interop for manual exposure and focus, an OpenGL ES 3.0 film pipeline, and MediaCodec and MediaMuxer for encoding. State changes use MVI-style pure reducers (`(State, Event) -> State`); Android APIs and other stateful work sit behind service interfaces, such as `ClipStore` for saving clips.

## Design system

The `:designsystem` module owns the Iris tokens (colours, typography, spacing, sizes) and the components, layered as `atoms`, `molecules` and `organisms` with an `I` prefix. App screens compose those only: no material3 and no hard-coded colours or sizes. Custom Android lint rules and Konsist architecture tests enforce this. Each component has a `<Name>States` preview, and the golden screenshots live in `designsystem/src/test/screenshots`. In a debug build, the "Iris catalog" launcher entry browses every component.

## Project structure

```
app/             camera, film renderer, recorder, state reducer and screen
designsystem/    UI tokens and reusable components
lint-rules/      custom Android lint rules
konsist/         architecture tests
assets/          stock LUTs (assets/luts) and grain texture (assets/grain)
tools/           lutgen and graingen asset generators
docs/            product requirements, Play Store guide
```

## Tools

Run them from `apps/iris`.

- [`tools/lutgen`](tools/lutgen/README.md) generates the stock LUTs (33³ `.cube`) from parameter files with a physical negative and print model.
- [`tools/graingen`](tools/graingen/README.md) generates the tileable film grain texture.

Both are Python 3 with the standard library only.

## Releasing

A releasable Conventional Commit on `trunk` publishes a signed pre-release `iris-v<version>` (APK and AAB, with a changelog) to GitHub Releases and Play closed testing. See [RELEASING.md](RELEASING.md) and the [monorepo guide](../../RELEASING.md).

## Contributing

Use [Conventional Commits](https://www.conventionalcommits.org/) with the `iris` scope (`feat(iris): ...`), rebase onto `trunk`, and PRs are rebase-merged. See [AGENTS.md](AGENTS.md) and the root [AGENTS.md](../../AGENTS.md) for the project principles.

## Trademarks

Vision3, Ektachrome, Tri-X and Kodachrome are Kodak trademarks, used here only to describe the look each stock is modelled on. Iris is not affiliated with Kodak.
