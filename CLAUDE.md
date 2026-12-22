# Toroid (ex-Conway)

Game of Life on a wrapping grid. Ships as **Toroid** on the App Store (ASC 6806324937) and at toroid.jaybulb.com. The bundle id and the Cloudflare Pages project keep the conway name (`conway`, deploy with `scripts/deploy.sh`).

- `life.js` + `index.html` / `play.html` web, `ios/`, `macos/`, `watchos/` (standalone companion), `kmp/` for Android and desktop, `functions/` for /api and /mcp
- No accounts, no network, no saved boards. Do not add any. The only things kept are the picked rule and colour
- Toroid Pro (Apple apps, from 1.1.0): `AppPro.swift` is the same file in every app, `ToroidPro.swift` has this app's words, colours and the Options sheet. The rules are in `Life.swift` and `life.js` (keep them the same; free on the web). Keep `ios/UITests/Toroid.storekit` the same as App Store Connect. Money: `MONEY.md`
- Ship: `asc workflow run ship-ios VERSION:x.y.z`. Metadata in `metadata/`
- `asc versions list --app 6806324937` is the truth on versions
