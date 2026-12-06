# AGENTS.md

Operating notes for vexlock-app (the VexLock Android app).
Built in Phase 0 by merging android-uniffi-template and
android-jetpack-compose-template; see "Phase 0 merge notes" below.

## Non-negotiables

1. **Plan before code, verify before done.** Nothing is done until
   `just ci` passes: fmt, clippy, tests (unit, integration, doc),
   doc, lint, detekt, ktlint, assemble, 16K check.
2. **The Rust API is the source of truth.** The Kotlin bindings are
   generated from it; the facade adapts them. Never hand-edit
   generated Kotlin, never commit it, never commit a `.so`.
3. **No panics across the FFI boundary.** Rust failures are typed
   `GreetError` variants; Kotlin failures are typed `GreetError`
   subclasses. No `unwrap` / `expect` / `panic!` in production Rust.
4. **Small, reviewable, reversible.** Small diffs, clear naming, no
   file over 350 code lines without a reason.
5. **No secrets in the repo.** Signing and publishing credentials live
   in CI secrets, never in a file.

## 1. Toolchain

- Rust 1.100.1 pinned in `rust-toolchain.toml`; nightly rustfmt only
  (`rustfmt.toml` uses unstable options stable ignores).
- JDK 17, AGP 9.5.3, Gradle 9.9.3, NDK r30 LTS (`30.0.16248370`),
  `cargo-ndk` 4.1.2, targets `aarch64-linux-android` +
  `x86_64-linux-android`.
- AGP 9 has Kotlin built in: never apply
  `org.jetbrains.kotlin.android`. AGP markers and the Compose BOM are
  pinned in `build-logic/convention/build.gradle.kts`, not in the
  version catalog — Dependabot PRs touching only
  `libs.versions.toml` do not change their effective versions.
- `compileSdk` is an `Int` in AGP 9; the minor version is a separate
  property (`compileSdkMinor = 2`, required by Compose 1.13.1).
- detekt / ktlint are applied per-module in each module's
  `build.gradle.kts`, never from a convention plugin or the root build
  file (either breaks configuration with `NoClassDefFoundError`).
  They run on hand-written Kotlin only; generated code lives under
  `build/` and is excluded.

## 2. Rust side

- The Rust core is NOT in this repo. It is the `vexlock-core`
  submodule at `rust/vexlock-core` (its own workspace, `Cargo.lock`,
  `rust-toolchain.toml`, `clippy.toml`, `deny.toml`). Every `cargo`
  command in the justfile and the CI workflows runs there
  (`cd rust/vexlock-core` / `working-directory: rust/vexlock-core`).
  A core bump is a submodule pointer bump + review; never float on
  core `main`. The `:library` Gradle tasks build the core for Android
  from the submodule (`-p vexlock-core`, `.so` is `libvexlock_core.so`).
- `lib.rs` is a facade; one module per feature; typed errors in
  `error.rs` (thiserror 2). The crate is a `cdylib` (the `.so`) plus
  a `lib` (host tests and the bindgen binary can link it).
- `publish = false`: the cdylib is shipped inside an AAR, not on
  crates.io. Never flip this to "fix" a publish problem.
- Workspace lints deny `unwrap_used` / `expect_used` / `panic` /
  `print_*` / `todo` / `unimplemented` / `indexing_slicing`, pedantic
  clippy, and `missing_docs`. `unsafe_code` is `forbid` at the
  workspace level; the UniFFI crate does not override it — the
  scaffolding's `unsafe` lives in macro expansions, not in
  hand-written code. If a future UniFFI version trips `forbid` on
  hand-written code, allow it on the smallest possible item with a
  comment, never crate-wide.
- UniFFI rules, learned the hard way:
  - Pin `uniffi` exactly (`=0.33.0`); runtime and bindgen must match.
  - Proc-macros only (`#[uniffi::export]`), library-mode generation
    from the just-built `.so`. No UDL, no `build.rs`.
  - Never set `[profile.release] strip = true`: stripping removes
    the metadata bindgen reads ("No UniFFI metadata found").
  - FFI payloads use fixed-width integers only: UniFFI has no
    mapping for `usize` (or `isize`).
  - `uniffi.toml` needs `package_name` explicit (0.33 defaults the
    module name to the library name otherwise) and
    `java_8_compatible = true` while `minSdk` is below 28.
  - The experimental JNI bindgen (`uniffi-bindgen-kotlin-jni`) is
    not used in v1; watch it for a later version.
- `deny.toml` / `audit.toml` live in the `vexlock-core` submodule:
  `deny.toml` allows MPL-2.0 for one reason only (`uniffi` is
  MPL-2.0); `audit.toml` ignores `RUSTSEC-2026-0374` (`basic-toml`
  unmaintained, transitive via `uniffi_bindgen`): no fixed upgrade
  exists, so it is documented, not hidden. Re-check both on every
  UniFFI bump.

## 3. Kotlin side

- The generated bindings live in `tech.auricvex.vexlock.internal`
  and are an implementation detail. The public API is the
  hand-written facade in `tech.auricvex.vexlock`, which converts
  generated types to facade-owned types. When the Rust API changes,
  change the facade — the generated file is rewritten on every build.
- Generated sources are registered through the Variant API
  (`androidComponents.onVariants { variant.sources.kotlin!!.
  addGeneratedSourceDirectory(...) }`). AGP 9 rejects a Provider in
  `sourceSets.srcDir`; do not reintroduce that pattern.
- The Gradle tasks use abstract `DefaultTask` classes with injected
  `ExecOperations` (`project.exec` was removed in Gradle 9), declared
  inputs/outputs, and no `project` access at execution time (the
  build runs with the configuration cache enabled).
- JNA is `libs.jna` (`net.java.dev.jna:jna:5.19.1`) with the `@aar`
  artifact — the AAR ships the native lib JNA needs per ABI. (AGP
  lint `UseTomlInstead` fails the build on a hardcoded coordinate
  when a catalog entry exists.)

## 4. Testing

- Rust: unit tests in `src/`, integration tests in `tests/`, doc
  examples that run (never `ignore`). `--all-targets` does not run
  doc tests, so the `test` recipe runs `--doc` explicitly.
- Android: the sample's instrumented test exercises the real FFI
  surface on the x86_64 emulator. It runs locally only, never in CI:
  GitHub Linux runners have no hardware acceleration and the
  emulator never boots there. JVM unit tests against the host
  `.so` are deliberately not in v1: they need a host `.so` plus JNA
  on the JVM and a separate generation step.
- Emulator: stop it when done (`~/stop-emulator.sh` on the dev VM).

## 5. Naming

- Rust: `UpperCamelCase` types, `snake_case` fns/modules,
  kebab-case crates. Kotlin: `UpperCamelCase` types, `camelCase`
  fns, `SCREAMING_SNAKE_CASE` consts. One stem per concept.
- The rename script (`scripts/rename.sh <new-kebab-name>
  <new-package-id>`) renames the Rust crate, the Kotlin package,
  the Gradle coordinates, and the `uniffi.toml` package together.

## 6. Scaling

The workspace starts with one Rust crate and one library module.
Split only on a trigger (~3k LOC in a crate, a proc-macro, a
`no-std` core, a heavy optional dependency, subset reuse, diverging
releases). iOS/Swift bindings from the same Rust core are a future
split, not a v1 feature: they need Xcode/macOS.

## 7. Publishing

- v1: AAR + `publishToMavenLocal` (for external consumers);
  `:app` consumes the library via `project(":library")`.
- Maven Central is a separate step: claim a namespace, add GPG
  signing, wire the Central Portal credentials. The library module
  already emits sources and Javadoc jars for the release variant.
- Version bumps: workspace `Cargo.toml` version + `CHANGELOG.md` +
  a `v<version>` tag in one commit; the Release workflow builds the
  AAR and attaches it to the GitHub Release.

## Definition of done

`just ci` passes; `just licenses` and `just audit` pass; no file
over 350 code lines; the rename script works on a copy; the app
installs and launches on the emulator with no `FATAL`; the 16K
check passes on both release `.so` files; CI is green.

## Phase 0 merge notes (2026-12-06)

This repo is android-uniffi-template MERGED with
android-jetpack-compose-template. Build-logic precedence:

| Module | Convention wins |
|---|---|
| `:library` | android-uniffi-template: `auricvex.android.library` (NDK pin, no Compose plugin) |
| `:app` | android-uniffi-template: `auricvex.android.application` (+ `auricvex.hilt` for the `@HiltAndroidApp` application class) |
| `:core:ui`, `:core:data`, `:feature:auth`, `:feature:vault`, `:feature:settings`, `:feature:generator` | android-jetpack-compose-template: `auricvex.android.library.compose` (Compose plugin + BOM, same Android config) |
| `:core:model` | android-jetpack-compose-template: `auricvex.jvm.library` |
| Hilt everywhere | android-jetpack-compose-template: `auricvex.hilt` |

- Version catalog has two naming styles for the same artifacts
  (`androidx-compose-*` from the UniFFI template, `androidx-*` from
  the Compose template); both are kept, see the catalog header.
- `feature:posts` (the Compose template's deletable offline-first
  demo, JSONPlaceholder) is gone: Phase 2 wave 6 deleted it and
  replaced `:core:data` with the Room groundwork (ciphertext-only
  `VaultItemEntity`, no Retrofit). `core:model` / `core:ui` /
  `core:data` are the real foundations (models, theme, Room).
- `detekt` is not applied to `:core:model` (detekt 1.23.8 cannot run on
  a Kotlin JVM module with Kotlin 2.4.20); ktlint covers it.
- The placeholder `rust/vexlock-app` crate is deleted. The UniFFI
  library IS `vexlock-core`, consumed as a git submodule at
  `rust/vexlock-core/`, pinned to tag `v0.1.0` (Phase 0).

## Phase 2 notes (2026-12-06, review fix 1)

- **Room in Phase 2 is a deliberate, documented scope extension,
  not a bug.** `core/data` provides a real `VexLockDatabase` + DAO
  in main source (`DataModule`) even though the Phase 2 scope says
  no Room queries: spec §6.7 requires the plaintext check against a
  real database, so the entities/DAO + Hilt providers exist to make
  that check meaningful. Nothing injects them (Hilt providers are
  lazy) and no ViewModel or screen touches Room in Phase 2; the
  providers stay unused until Phase 4, when the real repository
  lands. Do not delete them as "dead code".

## Rebuild R1 — shared components + Vault Home / Item Detail / Empty Vault (2026-12-06)

Branch `rebuild/r1-components-home`. Screens 02/03/06 rebuilt to the
Stitch designs; 01/04/05/07/08+ untouched (later waves own them).

### Shared components (`:core:ui`, `core/ui/.../components/`)

- `BottomPillNav` — floating Vault/Settings pill (max 358dp,
  surface-container, outline-variant border); selected tab is a
  primary pill (lavender in dark mode). Takes route-agnostic
  callbacks; the FAB is NOT part of it — screens place their own
  FAB above it (only Vault Home has one; Empty Vault hides it).
- `VexIconButton` — icon in a filled 40dp circular container
  (surface-container-high). Replaces bare `IconButton`s for top-bar
  and copy actions.
- `PasswordStrengthIndicator` — bar + label; "Strong" is success
  green (#55DF94 dark / #006D3F light), NEVER cyan. Built, not yet
  adopted: screens 07/24/30 adopt it in later waves.
- `StepProgressBar` — two-segment setup progress (Stitch 05/24).
  Built, not yet adopted: screens 05/24 adopt it in later waves.
- `WordGrid` — 3-column grid of 24 individual bordered word cards
  (Stitch 05). Built, not yet adopted: screen 05 adopts it in a
  later wave (it currently uses the 2-column `RecoveryWordGrid`).
- `VexPrimaryButton` gained an optional leading icon (screen 06);
  new `VexDestructiveButton` (full-width outlined error button for
  delete, Stitch 03).

### Model / fake data decisions

- `LoginItem.twoFactorEnabled` (new, default false) is the 2FA
  *badge*, not the TOTP secret: the vault can know 2FA is on
  without holding the code-generating secret. Only `totpSecret`
  drives the detail screen's TOTP card.
- Fake vault (both copies, kept mirrored) follows Stitch 02
  literally: favourites GitHub + Proton Mail; 2FA on GitHub /
  Proton / Cloudflare; PayPal has a passkey; usernames
  sam@auricvex.dev / payments@auricvex.dev / ops@auricvex.dev;
  card .... 4821 Exp 09/29, not a favourite. The TOTP secret lives
  on Proton Mail ONLY. Stitch 03 shows the TOTP card on the GitHub
  detail — that is the Stitch file reusing the GitHub item, not the
  data: the verification tour must open the Proton item
  (`tour_route=item/00000000-0000-0000-0000-000000000002`) to see
  the TOTP card. The tour harness itself takes any route via the
  `tour_route` intent extra; nothing in it hardcodes GitHub.

### Stitch-vs-spec discrepancies (Stitch followed)

- Screen 06: spec §6.4 says the empty state has "Add your first
  login + card/note/passkey entries"; Stitch 06 shows only the one
  "Add your first login" button, so the extra buttons are gone.
- Screen 02: the design shows the "Synced" chip in the header AND
  the offline banner below it at the same time; the chip is
  therefore always shown.
- Screen 02 avatar tiles vary per item in Stitch (primary /
  secondary / tertiary containers); rows here use one
  primary-container tile for logins and surface-container-high
  icon tiles for cards/notes. Shape (44dp rounded square) and
  icons match; per-item tint is a known deviation.
- Screen 02 note subtitle is "Secure note · Updated 14 Nov" in
  Stitch; rows here show "Secure note" (the fake
  `updatedAtMs` does not produce 14 Nov).
- Home rows carry no TOTP countdown (Stitch 02 shows none); the
  countdown lives on the detail TOTP card only.

### Detekt / ktlint fixes (post-review, same wave)

- `PasswordStrength` and `BottomPillDestination` live in their
  own files (`PasswordStrength.kt`, `BottomPillDestination.kt`)
  — detekt MatchingDeclarationName forbids two top-level
  declarations sharing a file name.
- `VexIconButton` hardcodes its 40dp size and `DetailRow`
  carries its own 16dp/12dp padding: both stay at 5 params
  (detekt LongParameterList flags 6). `DetailGroup` dividers
  therefore stay edge to edge; the Expiry/CVV row gives each
  half its own padding instead of relying on the group's.
- Long composables are split into focused helpers
  (`SetupBannerHeader`/`SetupBannerFooter`,
  `VaultHomeContent`, `LoginFieldsGroup`/`PasskeyCard`,
  `ItemDetailBody`) — detekt LongMethod is 60 lines.
- `VaultItemRow` rows are `Modifier.clickable` — the bare
  Row lost its tap when the per-row Card was removed, and
  detekt flagged the then-unused `onClick`.
- ktlint 14.2.0 import ordering is plain ASCII sort; the
  home-screen splitter left double blank lines — both fixed
  here, watch for them in later waves' splits.

### Primary-button audit (2026-12-06)

Convention: full-width everywhere the design makes it full-width.
In-scope screens are done (home Edit/Delete full-width; screen 06
button is content-width because Stitch 06 centres it).
Out-of-scope wrap-content primaries left for later waves — check
each against its Stitch screen, do not blanket-convert:
GeneratorScreen (mode toggle, `weight(1f)` — intentional),
LoginForm "Add 2FA" (07), ShowRecoveryCode "Show as encrypted
QR" (17), EncryptedQr "Done" / "Create encrypted QR" (18),
AutofillSetup (09), ChangePassword (15), CsvImport (29),
ImportExportFile (35), RenameDevice (37), RotateRecoveryCode
(16), RotateVaultKeyCodeChoice (22), RotateVaultKeyDone (23),
RotateVaultKey (21), SyncConflictMerge (33), SyncConflict (31).
