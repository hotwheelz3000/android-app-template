---
name: rust-core
description: Use when adding or changing Rust code in this app's rust/ folder (the app_core library called from Kotlin), adding a Rust crate, or sharing logic with the iPhone version of the app.
---

# Rust core (rust/ -> com.hotwheelz3000.core)

`rust/` is a Rust library (`app_core`) linked into the app as an arm64 .so. UniFFI writes the Kotlin bindings, so Kotlin calls Rust like normal Kotlin. The iOS template (my-ios-app-template) has the same `rust/` folder; the Android and iPhone versions of one app share logic by copying `rust/` between their repos.

## How it builds (Build APK workflow, only once code in app/src/main uses `RustCore` or imports from `com.hotwheelz3000.core`)
1. `cargo clippy -- -D warnings` and `cargo test`: a Rust mistake fails here.
2. `cargo ndk -t arm64-v8a --platform 26 rustc --release --crate-type cdylib` -> `libapp_core.so`, copied to `app/build/rust/jniLibs/arm64-v8a/`.
3. `uniffi-bindgen generate --library <that .so> --language kotlin` -> `app/build/rust/kotlin/com/hotwheelz3000/core/app_core.kt` (build output, never edit or commit it).
4. `app/build.gradle.kts` adds those folders, `src/rust/java` and the JNA dependency only when they exist; otherwise it uses `src/norust/java`. Code that must work both ways goes through `RustCore` (one copy in each of those folders, same functions).
5. arm64 only: real phones and Andarium. Add `-t x86_64` (and copy that .so too) only if an x86 emulator is needed.

## Adding a function
```rust
#[uniffi::export]
pub fn parse_tracklist(text: String) -> Vec<Track> { ... }

#[derive(uniffi::Record)]
pub struct Track { pub artist: String, pub title: String, pub seconds: u32 }
```
Kotlin: `import com.hotwheelz3000.core.parseTracklist` then `parseTracklist(s)`. snake_case becomes camelCase.

- Types: numbers, bool, String, Vec, Option, HashMap, `uniffi::Record` structs, `uniffi::Enum` enums, `uniffi::Object` (Arc-held classes with methods).
- Errors: `#[derive(Debug, thiserror::Error, uniffi::Error)]` enum (`cargo add thiserror` first), return `Result<T, MyError>`; Kotlin gets an exception to catch. Never let Rust panic for normal failures: `panic = "abort"` crashes the app.
- Long work: call it off the main thread (a background thread or coroutine) so the UI doesn't freeze. Async Rust needs kotlinx-coroutines added to app/build.gradle.kts.
- Add a `#[test]` for each new function in `src/lib.rs` (or a `tests` module); CI runs them.

## Adding a crate
- `cargo add <crate>` in `rust/` (or edit Cargo.toml), then commit `Cargo.lock` (CI builds with `--locked`).
- Pure-Rust crates just work. Crates that build C code usually work through the NDK; crates needing system libraries (OpenSSL etc.) don't: pick a rustls / pure-Rust option.

## Checking locally (cloud workspace has cargo, no Android SDK)
```bash
cd rust
cargo clippy --all-targets -- -D warnings && cargo test
cargo build --release --lib
cargo run --bin uniffi-bindgen -- generate --library target/release/libapp_core.so --language kotlin --no-format --out-dir /tmp/gen
```
Read `/tmp/gen/com/hotwheelz3000/core/app_core.kt` to see the exact Kotlin names before writing Kotlin that calls them. The real check is the Actions build going green.

## Keep in mind
- Release profile uses LTO and `panic = "abort"`: small and fast. Keep `strip = "debuginfo"`: uniffi-bindgen reads its metadata from the library's symbols.
- The module names (AppCore / AppCoreFFI, Kotlin package com.hotwheelz3000.core) come from `rust/uniffi.toml`; changing the Kotlin package means changing `RustCore.kt` imports too.
- The Rust steps turn on by themselves when code in app/src/main uses `RustCore.` or `com.hotwheelz3000.core`.
