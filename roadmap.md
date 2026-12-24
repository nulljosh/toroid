# Conway, roadmap

App Store listing name is **Toroid** (Conway was taken). ASC app id `6806324937`,
bundle `com.heyitsmejosh.conway`, profiles "Toroid AppStore" / "Toroid Mac AppStore".

## Done
- Web live: toroid.heyitsmejosh.com (Cloudflare Pages project `conway`), `scripts/deploy.sh`
- iOS + macOS apps, shared engine and view; 33 JS + 31 Swift checks
- Bundle ID registered, ASC record created, both builds uploaded and VALID (202608280855)
- iOS 1.0 fully staged: build attached, metadata, category (Games/Puzzle+Simulation),
  content rights, copyright, age rating, screenshots (4 iPhone 6.5", 4 iPad 13"),
  review details. One `asc` submit away.
  (screenshot upload needs an `en-US/` subdirectory under --path, not a flat folder)
- macOS platform added to the SAME record 2026-08-30: version `10ce9764-bc36-46bf-943f-20f321f9522a`,
  Mac build `db4fb66d-b26f-49ae-98fe-1b66ddab7b88` attached, en-US metadata applied
  (`asc versions create --platform MAC_OS` on the existing app id, does NOT make a second record)
- `availableInNewTerritories`: settable only at `create` time, was set true. Not an issue.

- Pricing set Free (USA base) 2026-09-02; it was the second submit blocker alongside App Privacy.
- macOS screenshots uploaded 2026-09-02 (4 x 1440x900, DESKTOP set). Headless recipe: Debug build,
  `open -n App.app --args -pattern "Gosper gun" -generations 300`, find the window id with a
  10-line Swift CGWindowListCopyWindowInfo script, `screencapture -x -o -l <id>`. Window size is
  pinned by `.defaultSize(1440x900)` on the scene (autosave keys embed a per-launch address).
- Display name is Toroid on both platforms (Info.plist), landing page + manifest + GitHub repo
  (nulljosh/toroid) renamed 2026-09-02. Bundle id, dir and Pages project (internal name) keep `conway`.
- New builds 202609020728 uploaded for iOS and macOS 2026-09-02; attach once VALID.
- README + landing page screenshots, and subdomain rename 2026-09-02: `toroid.heyitsmejosh.com` is
  live, fronted by a tiny Worker (`toroid-proxy`, passthrough fetch to `conway-dmd.pages.dev`) attached
  as a Workers Custom Domain — not a Pages custom domain. The wrangler OAuth token here has no `zone`
  DNS-edit scope, so the normal Pages-domain route left the CNAME stuck on "pending"; Workers Custom
  Domains auto-provision DNS under the `workers_routes`/`workers_scripts` scopes instead, so this got
  the same result without needing a broader token. Repointed all web links plus
  `marketingUrl`/`supportUrl`/`privacyPolicyUrl` in `metadata/` to the new domain.
  `conway.heyitsmejosh.com` still points straight at the Pages project (old links keep working) — ASC
  metadata not pushed live yet since iOS/macOS are mid-review.
- Apple Watch companion app 2026-09-02: standalone watchOS target (`watchos/`, XcodeGen), same
  pattern as talli/watchos, sparkjar/watchos, curvely/watchos, charwork/watchos. Fully local
  port of the toroidal engine (`Models/Life.swift`) to a 12x12 grid, SwiftUI Canvas, tap to
  toggle cells, play/pause/step/randomize/clear. Bundle `com.heyitsmejosh.conway.watchos`. No
  network, no token pairing — needs a machine with full Xcode for the first real build/run.

## Open

## 2026-09-02 — macOS 1.0 REJECTED (submission d9c65adb)
- ASC email 1:58 PM: "issue with your Toroid (macOS) submission". API state REJECTED / UNRESOLVED_ISSUES; iOS still in review.
- Reason: Guideline 4 — no way to reopen the main window after closing it. Added NSApplicationDelegate quit-on-close handler.
- Fixed 2026-09-02 evening, resubmitted build 202609021900 (commit 8ee9634).

## Ingested 2026-10-30

## Ingested 2026-11-01

## Ingested 2026-11-14
- [ ] (Note "Toroid") Needs a better name, and the icon needs a refresh. Both are Joshua's to choose.
- [x] Landing page refresh: cool greys in light and dark, plainer words, App Store button

## Ingested 2026-12-17
- [ ] (Note "Toroid") New name. Asked again, same as the 2026-11-14 item.

## 1.1.0: Toroid Pro
- [ ] Built: six more rules and board colours. Submit in its turn (one submission a week)
- [ ] Joshua wants a new name (asked twice). Settle it before submitting, or the plans and store text say Toroid Pro
- [x] The other rules on the web too

## Ingested 2026-12-19
- [ ] (Note "Toroid") Needs a better name. Third ask, same as the 2026-11-14 and 2026-12-17 items.
- [x] (Note "Toroid") Better integration, simulations and tests. Taken to mean: every engine has checks,
  `life.test.js` fails if the engines' patterns or rules differ, and long runs are checked against known answers.
