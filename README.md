<img src="icon.svg" width="80">

![version](https://img.shields.io/badge/version-v1.0.0-blue) ![license](https://img.shields.io/badge/license-MIT-green)


**Live:** https://toroid.jaybulb.com

Toroid is Conway's Game of Life on a wrapping board. Web, iOS, macOS, and a standalone watchOS companion. App Store name and domain are Toroid; the bundle id keeps the conway name.

No accounts. No network. No storage. Just the rules, and a grid that wraps.

| Surface | Where |
|---------|-------|
| Web | `index.html` (landing, live board behind the hero) + `play.html` |
| Engine (web) | `life.js`. `node life.test.js` checks the rules |
| iOS | `ios/`, xcodegen, SwiftUI |
| macOS | `macos/`, same sources: `../ios/Conway/Life.swift` and `ContentView.swift` |
| watchOS | `watchos/`, xcodegen, standalone, its own 12x12 port of the engine, fully local |
| Engine (Swift) | `ios/Conway/Life.swift` |

<img src="progress.svg" width="460">

## Build

```sh
node life.test.js                                    # web engine check
swiftc ios/Conway/Life.swift ios/Checks/main.swift -o /tmp/c && /tmp/c   # swift engine check
swiftc watchos/Models/Life.swift watchos/Checks/main.swift -o /tmp/w && /tmp/w   # watch engine check
(cd ios && xcodegen generate && xcodebuild -scheme Conway -destination 'generic/platform=iOS Simulator' build)
(cd macos && xcodegen generate && xcodebuild -scheme Conway build)
(cd watchos && xcodegen generate && xcodebuild -scheme ToroidWatch -destination 'generic/platform=watchOS' build)
```

The grid is a torus. Patterns wrap at the edges. The engine exists more than once, because a
browser, SwiftUI and Compose share no runtime. The web engine is checked by `life.test.js`. The
iOS and macOS engine is checked by `ios/Checks/main.swift`, which runs the same cases plus its own. The watch engine is checked by `watchos/Checks/main.swift`, and the Kotlin engine in
`kmp/` is checked by `kmp/shared/src/commonTest`, run with `./gradlew :shared:jvmTest` in `kmp/`. `life.test.js` also reads the Swift and Kotlin sources and fails if their patterns, or the iOS and macOS rules, differ from the web ones.

## Screenshots

<p>
<img src="screenshots/mac-gun.png" width="270" alt="Toroid on Mac, a Gosper gun firing gliders">
<img src="screenshots/ipad13-pulsar.png" width="270" alt="Toroid on iPad, a pulsar">
<img src="screenshots/iphone65-gun.png" width="180" alt="Toroid on iPhone, a Gosper gun">
</p>

## Architecture

<img src="architecture.svg" width="600">

## Step performance

`step()` works out the wrap once per row and once per column instead of calling
`idx()`, two modulos, on each of the eight neighbour reads. The rule is unchanged,
including the odd 1×n and n×1 boards where a cell is its own neighbour. On a 400×400
board, 200 generations dropped from 600 ms to 136 ms. That is what keeps a
full-screen grid at 60 fps.
