# android-app-template

Android version of my-ios-app-template. No Android Studio needed: push to `main`, GitHub Actions builds a signed APK and attaches it to a release.

## New app

1. **Use this template** on GitHub to make a new repo.
2. Edit the settings block at the top of `app/build.gradle.kts`:
   - `appName` - name under the icon
   - `appId` - unique ID, e.g. `com.hotwheelz3000.soulection`
   - `startUrl` - site the app opens
   - `appVersion` - bump for a new version
3. Put page tweaks in `app/src/main/assets/inject.js` (runs on every page, like the iOS injected JS).
4. Push. The direct APK link shows in the Actions run summary.
5. In this README, replace `REPO` in the Obtainium link below with the new repo's name.

## Claude skills

`.claude/skills/` has design and accessibility skills: `design-brief`, `information-architecture`, `design-tokens`, `ui-ux-pro-max` (palettes, fonts, UX rules), `web-design-guidelines` (UI review), `mobile-app-ui-design`, the `accessibility-*` skills, `rust-core` (Rust in this app), `rust-recipes` (waveform, visualizer, artwork colors, search in Rust), `app-theme` (a style as app code and injected CSS), `webview-wrapper` (make a wrapped site feel like an app), plus `humanizer` (de-AI text) and `handoff` (carry a long chat into a new one). Sources and licenses: `.claude/skills/THIRD_PARTY_SKILLS.md`.

## Builds

- Any branch: syntax-checks `inject.js`, builds and lints, no release. The APK is in the run's **test-apk** artifact.
- `main`: publishes the APK its branch already built and tested, as a new release (old ones stay up). Push to a branch first, then fast-forward `main` to it (`git merge --ff-only <branch>`). A push straight to `main`, or a merge that makes a new commit, is built on `main` instead.

## Rust core (rust/)

`rust/` is a Rust library the app can call for fast or shared logic. iPhone apps from `my-ios-app-template` have the same `rust/` folder, so the Android and iPhone versions of an app can share one copy: copy `rust/` between the two repos to keep them in sync.

Add a function in `rust/src/lib.rs`:

```rust
#[uniffi::export]
pub fn add(a: i32, b: i32) -> i32 {
    a + b
}
```

Then call it from Kotlin:

```kotlin
import com.hotwheelz3000.core.add

val sum = add(2, 3)
```

The Rust steps are skipped until code in `app/src/main` uses `RustCore` or imports from `com.hotwheelz3000.core`, so an app that doesn't use Rust doesn't wait for it. After that, the workflow runs the Rust tests and Clippy, builds the arm64 `.so` and writes the Kotlin bindings into `app/build/rust` (not committed). Rust packages go in `rust/Cargo.toml`. An app that doesn't need Rust can delete `rust/`; it then builds without it (`app/src/norust`). The Claude skill `.claude/skills/rust-core` has the details.

## Build speed

Gradle, Rust and their downloads are cached, so later builds only recompile what changed. Pushes that only change a README or `.claude/` don't build, and Dependabot (`.github/dependabot.yml`) opens weekly pull requests for Actions, Gradle and Rust updates. New branches start from `main`'s caches; if they get slow after an update, run the workflow by hand on `main` (**Actions → Build APK → Run workflow**) to refresh them.

## What it does

- Full-screen WebView with JS, local storage and file uploads
- Links to other sites open in the browser
- Back button goes back a page
- Pull down to refresh
- `window.Android.postMessage("text")` from JS shows a toast

## APK names

- First build of a version: `MyApp-1.0.apk`
- Later builds: `MyApp-1.0-12.apk` (12 = build number, which goes up with every build, including branch builds)

## Installing

Open the APK link on the phone and allow installs from your browser. Every build uses the same key (`keystore/sideload.jks`), so new versions install over old ones and keep your data. This key is for sideloading only, not the Play Store.

## Updates

- **In the app:** on launch it checks the latest release's `update.json` and offers to download a newer build.
- **Obtainium:** with [Obtainium](https://github.com/ImranR98/Obtainium) installed, open this link on the phone:

```
obtainium://add/https://github.com/hotwheelz3000/REPO
```
