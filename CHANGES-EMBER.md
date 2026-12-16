# Ember pass — cleanyourtv-app (fresh first pass, 2026-12-15)

## Result

No source file was changed. No defect found in this pass clears the bar in
`~/Ember-Plan-Dec15.md` (crash, data loss, security hole, visible wrong
behaviour, broken build or install, or a feature that cannot be reached).
Every test failure in this stripped tree traces to stripped media. The plan
forbids padding, so this pass changes nothing and records why below.

A scan by modification time at the end confirmed that no source file in the
tree was modified by this pass. Build output created during testing was
cleaned. The `third_party/cleanyourtv` submodule directory was restored to
its empty transfer state (see Environment).

## Environment and method

- Workspace tree: `cleanyourtv-app/` (555 Kotlin files, 1562 files total).
- This machine had JDK 17 only. The build needs a JDK 21 toolchain and has
  no toolchain resolver by design. JDK 21.0.13.1 (Temurin) was downloaded to
  `~/jdks/jdk21` and used only through `JAVA_HOME` for test commands.
- Android SDK at `~/Android/Sdk` (platforms android-34, android-36.1,
  android-37, android-37.0; build-tools 34.0.0 and 36.0.0). The build needs
  compileSdk 37, which is present.
- The git submodule `third_party/cleanyourtv` arrived empty. The pinned
  commit is `b06ab21` (`core/spec/build.gradle.kts`). For testing only, the
  upstream repository was cloned to `/tmp/cyt-upstream`, checked out at
  `b06ab21105c49900cb1ed76b24414dba1e21d0db`, and linked into
  `third_party/cleanyourtv`. The link was removed after testing. Without
  the submodule, `:core:spec:convertProfiles` fails because its input
  directory `third_party/cleanyourtv/examples` does not exist.
- No emulator was started. No commit, push, or remote change was made.
  No placeholder media file was created. No reference to missing media
  was deleted.

## Fixes applied

None. See Findings for the evidence behind this result.

## Test and build results (exact)

Kotlin and JVM tests: 3285 tests, 664 failures, 0 errors, 1 skipped.
Every failure is caused by stripped media (see Failure classification).
All other tests pass.

| Module | Task | Tests | Fail | Skip |
| --- | --- | ---: | ---: | ---: |
| adb/session | test | 58 | 0 | 1 |
| adb/wire | test | 65 | 0 | 0 |
| android/platform | testDebugUnitTest | 13 | 0 | 0 |
| app (full) | testFullDebugUnitTest | 53 | 1 | 0 |
| app (play) | testPlayDebugUnitTest | 51 | 1 | 0 |
| build-logic/convention | test | 27 | 0 | 0 |
| core/backup | test | 67 | 0 | 0 |
| core/engine | test | 122 | 0 | 0 |
| core/flows | test | 436 | 21 | 0 |
| core/model | test | 4 | 0 | 0 |
| core/ops | test | 57 | 0 | 0 |
| core/planner | test | 173 | 0 | 0 |
| core/probe | test | 41 | 5 | 0 |
| core/registry | test | 52 | 0 | 0 |
| core/spec | test | 180 | 1 | 0 |
| core/trust | test | 51 | 7 | 0 |
| e2e | test | 7 | 0 | 0 |
| feature/backup | testDebugUnitTest | 67 | 0 | 0 |
| feature/connect | testDebugUnitTest | 161 | 0 | 0 |
| feature/launcher | testDebugUnitTest | 259 | 109 | 0 |
| feature/manage | testDebugUnitTest | 348 | 0 | 0 |
| feature/modules | testDebugUnitTest | 120 | 0 | 0 |
| feature/setup | testDebugUnitTest | 475 | 464 | 0 |
| testing/fake-adbd | test | 15 | 0 | 0 |
| testing/fixtures | test | 21 | 0 | 0 |
| tv/curtain | testDebugUnitTest | 16 | 0 | 0 |
| ui/design | testDebugUnitTest | 346 | 55 | 0 |

Notes on how tests were run:

- `:android:platform`, `:app`, and `:tv:curtain` tests were run with
  `-x :core:trust:verifyLauncherPin -x :core:trust:verifyCurtainPin`.
  Those two tasks fail in this tree because the bundled launcher and
  curtain APK files were stripped in transfer. Excluding that one build
  step is the instructed handling for missing APK media.
- Python tests: `python3 -m unittest discover -s scripts/tests` ran
  53 tests, all passed. `bash scripts/tests/curtain-cues.sh` exited 0.
  All shell scripts pass `bash -n`. All Python scripts pass `py_compile`.
- `./gradlew checkModuleGraph`: passed (28 modules, 102 project edges,
  220 external dependencies, no violations).
- `./gradlew :app:assembleFullDebug` with the two pin tasks excluded:
  BUILD SUCCESSFUL. The APK (43 MB) contains `assets/bundled/index.json`
  and `keys.json` but not the launcher APK, the curtain APK, or the look
  wallpaper JPG files. Those files were stripped, so this APK is a build
  proof only. It is not a usable install.
- Lint: `:app:lintFullDebug` reported 0 errors and 5 warnings.
  `:feature:connect:lintDebug` and `:android:platform:lintDebug` passed.
  The 5 app warnings are 1 Recycle false positive (the stream is closed
  with `use` in `AppRoot.kt`), 2 UnusedResources, and 2 UseKtx style hints.

### Failure classification (all 664 failures)

Each failing test was classified by its failure message and stack trace.

- Missing picture resource (`picture diwali missing from the :core:spec
  resources`): core/flows 12, app 2.
- Missing bundled APK (launcher or curtain, `FileNotFoundException` under
  `android/platform/src/main/assets/bundled/`): core/probe 5, core/trust 7.
- Look wallpaper missing: core/spec 1 (`cinema: a picture exactly when the
  look shows one`). The look JPG files under
  `core/spec/src/main/resources/tv/cleanyour/core/spec/looks/*/wallpaper.jpg`
  and `pictures/*.jpg` are absent in this tree (0 media files in the tree).
- Screenshot fixtures that load those JPG files: feature/launcher 108,
  feature/setup 464, ui/design 55. Root causes seen: `LookFixtures`,
  `SetupShots`, and `TvShots.image` initializers fail on the missing
  picture resources.
- Downstream picture-is-none assertions: core/flows 4.
- Other, read and verified as downstream of the same missing gallery
  pictures: core/flows 5, feature/launcher 1. Examples: the Mountains sky
  row is disabled when its picture is missing; row counts drop from 7 to
  5; the Diwali picture is absent from the offered pictures list. The
  feature/launcher failure is an initializer error whose cause is
  `picture diwali missing from the :core:spec resources`.

These failures are expected in a stripped tree. They are not defects in
the code. No placeholder JPG or APK was created to make them pass.

## TV-safety audit (restated, nothing added)

No component was added to any disable or remove list in this pass. No
list was changed at all.

- `core/ops/.../Denylist.kt` protects, by exact package name, among
  others: `com.google.android.apps.tv.launcherx` is never switched off by
  the generic debloat (stock launcher handling is separate), plus
  `com.google.android.gms`, `com.android.vending` (Play Store),
  `com.android.settings`, `com.android.tv.settings`,
  `com.android.systemui`, `com.android.bluetooth`,
  `com.google.android.tv.btservices`, `com.droidlogic.ble`, vendor setup
  wizards, and vendor home screens. `Denylist.reason` also protects the
  TV's active keyboard (`snapshot.ime`) and active screensaver.
- Profile packages in `profile-meta.json` that contain risky words were
  listed and checked one by one. The Bluetooth, keyboard, and setup
  entries found are ask-first rows (`ask: true`), which means
  `GroupDefault.ASK`: kept on by default, switched off only if the owner
  picks it in Customise. Examples: `com.android.bluetoothmidiservice`
  (nvidia-shield profiles), `com.haier.overseastv.bluetoothspeaker`
  (aqua-matrixtv-ee-50), `org.liskovsoft.androidtv.rukeyboard`
  (skyworth-sw-22sa), `com.google.android.inputmethod.japanese`
  (sony profiles), `com.xiaomi.setupwizard` (xiaomi-mitv-mteq0),
  `com.smartdevice.setupwraith` (skyworth-sw-22sa). The setup entries are
  also denylisted as vendor wizards. The keyboard entries are also
  protected when they are the active IME.
- `com.google.android.play.games` appears with `ask: false` in several
  preloads groups. That is the Play Games preload app, not the Play
  Store. The Store package `com.android.vending` is denylisted. This is
  the upstream lists' intent and was left unchanged.
- Setup wizard packages in the `home` category default to
  `GroupDefault.KEEP` and are handled only by the home screen switch
  under its quirk rules (`ProfileCategories.kt`, `HomeSwitchRisk.kt`).

## Crash and security audit (restated)

The following were read and found guarded. No change was made.

- All `!!` uses in main sources sit behind a checked invariant (for
  example `helperStock != null` before `helperStock!!` in
  `SetupMachine.kt`, `sendsNew` before `photo!!` in
  `HomeScreenMachine.kt`, `attempt { ... error("no restore point yet") }`
  caught in `RestorePointMachine.kt`, and stored-JSON parsing wrapped in
  `runCatching` in `DocumentTvRepository.load()` and
  `IndexRegistry.loadStored()`).
- TV output parsers in `core/probe/.../Parsers.kt` bound every numeric
  conversion by regex length, cap line length, and throw only
  `ProbeException`. `AdbProber.sections` guarantees its map keys before
  any `getValue` call.
- Package and ID grammars are validated in `core/model/.../Model.kt`
  (`PACKAGE_RE`, `TV_ID_RE`, `SHA256_RE`, `CLASS_RE`).
  `FileStore.resolve` in `:android:platform` rejects empty, `.`, and
  `..` path segments and checks the canonical path stays under the root.
- `ShellRenderer` in `:core:ops` builds commands only from constant verb
  words plus validated tokens. App labels from the TV are never
  interpolated into shell lines.
- Backup restore scripts (`core/backup/.../TextSafety.kt`,
  `RestoreScripts.kt`) reduce free text to printable ASCII on one line
  and quote with POSIX sh or PowerShell single quoting.
- `SecretBox` uses AES-256-GCM under an Android Keystore key with a
  12-byte IV read from the cipher and a 16-byte tag. Usage is correct.
- The credential gate prompt is serialized by a mutex in `GateKeeper`,
  so the API 28 confirm-credential result slot cannot be overwritten by
  a second prompt.
- Manifests declare exactly the intended exported components and
  permissions, `allowBackup=false`, and cleartext off. No keystore,
  password file, or private key material was found in the tree. The
  release signing passwords are read from the environment only
  (`ReleaseSigning.kt`).
- `UrlConnectionFetcher` checks every URL and redirect target against
  the allowed-hosts rule before connecting, follows at most 5 redirects
  by hand, and requires HTTPS.

## Found, not fixed (with mechanism)

1. **Brand count in public text: 47 claimed, 48 counted.**
   `README.md` (badge and line 91), `site/index.html` line 104, and
   `fastlane/metadata/android/en-US/full_description.txt` line 35 say
   "173 TV lists from 47 brands". The list count is exact: 173 profiles
   in `profile-meta.json` and in the converted `profiles.json`. The
   brand count by case-insensitive distinct `match.brand` is 48 in both
   files. The extra brand is `SkyworthDigital`, used by one profile
   (`wanbo-x5-pro`). If the owner counts SkyworthDigital as Skyworth,
   47 is the intended number. No counting rule for brands exists in the
   tree (`scripts/tv-list.py` counts a different universe of 185 brands
   for the TV web page, and its only alias is `hidpt hidpt`). Evidence
   cannot prove 47 wrong, so it was not changed. Fix, if the owner
   agrees the count is stale: change 47 to 48 in the three files above.

2. **Two unused strings in `:app`.** Lint reports
   `app_channel_setup_description` and `app_restore_read_failed` in
   `app/src/main/res/values/strings.xml` as unused. The notification
   channel description string is never applied:
   `OperationService.ensureChannel` in `:android:work` creates the
   channel with only the name (wired from
   `app_channel_setup_name` in `CytApplication.kt`). User effect: the
   channel description is blank in system notification settings.
   Cosmetic only, below the bar. The other string is dead text from an
   earlier wording. Removing dead resources is churn, so both were left.

3. **`PlanId` has no format check.** `TvId`, `Sha256`, and `RunToken`
   validate their format in `core/model/.../Model.kt`; `PlanId` does
   not (comment says ULID and generation in `SecureIdGen` produces a
   26-character Crockford ULID). All constructions read from the app's
   own stored documents or its own navigation state, and `FileStore`
   rejects traversal segments, so no user input reaches a file path
   through it. Hardening only; no reachable defect was shown.

4. **`SecretBox.open` rejects an empty plaintext.** The check is
   `sealed.size > 1 + IV_BYTES + TAG_BYTES`, so a sealed empty byte
   array (header plus tag only) would be refused. The only sealed value
   is the software ADB key, which is never empty. Unreachable.

5. **`:adb:pairing` is an empty module by design.** Its build file says
   "0.2 workstream (D9). Empty in 0.1." TLS pairing over
   `_adb-tls-pairing._tcp` is discovered, and a TV seen only through
   pairing or connect services gets the `PairingNeeded` screen with
   steps in `:feature:connect` (`PairingScreen`). Implementing the
   pairing protocol is planned scope, not a defect found by this pass.

6. **Missing bundled pictures fail loudly in code.**
   `BundledThemeSource.gallery` throws `IllegalStateException` when a
   picture JPG is missing from `:core:spec` resources, and
   `BundledThemeSource.themes` yields `wallpaper = null` for a look
   whose JPG is missing. In the real repository the JPG files exist.
   In this stripped tree that behaviour is the root cause of most test
   failures above. It was not softened: a missing file in a real build
   is a packaging error that should fail loudly, and missing media in
   this tree is not a defect.

## Unverified (plainly)

- No emulator, device, or real TV run was done (ordered: no emulator).
  Instrumented tests, the `:e2e` emulator scenarios, and on-TV behaviour
  of the curtain, the home switch, and ADB pairing are unverified here.
- Release signing, the F-Droid build, the forge/docker scripts, and the
  Play upload script were not run. Their Python unit tests pass (above).
- The assembled debug APK was not installed or upgraded on a device.
  It also lacks the stripped bundled APK and picture assets, so it must
  not be shipped from this tree.
- The 6 downstream flows/launcher failures classified as
  missing-picture effects were verified by reading the tests and stack
  traces. They were not re-run green, because the picture files do not
  exist in this tree and creating placeholders is forbidden.
- The public web pages (`site/`) were syntax-checked only
  (`node --check` on the extracted script in `site/tvs/index.html`
  passes). No browser rendering check was done. Site image and font
  assets are stripped in this tree.
- Gradle printed deprecation warnings for its own APIs (Gradle 9.6/9.7
  task and lint report APIs in `app/build.gradle.kts`,
  `core/planner/build.gradle.kts`, `core/spec/build.gradle.kts`,
  `ui/design/build.gradle.kts`). These are build-script warnings for a
  future Gradle 10, not user defects. They were left unchanged.

---

# Ember Pass 2 — cleanyourtv-app (fresh eyes, 2026-12-15)

## Result

One defect cleared the bar and was fixed with a regression test: the dock
editor could crash with `NoSuchElementException` when the app being dragged
left the dock list mid-drag. Everything else Pass 2 read was already
guarded. Two files changed (`DockEditor.kt`, `DockEditorStateTest.kt`)
plus this section. No list gained a safety-critical package; no media was
created; no commit or push was made.

## Environment and method

- Same tree and stripped-media state as Pass 1. JDK 21.0.13.1 from Pass 1
  (`~/jdks/jdk21`) reused; no download. Android SDK via `ANDROID_HOME`
  (no `local.properties` written).
- The `third_party/cleanyourtv` submodule was linked from the Pass 1 clone
  at `/tmp/cyt-upstream` (pinned `b06ab21`) for testing only, then restored
  to its empty transfer state. Without it `:core:spec:convertProfiles`
  fails (Pass 1, same cause).
- This machine's `/tmp` quota for the user is exhausted: Robolectric's
  native extraction (`libconscrypt_*.so`, `nativeruntime`) fails with
  "Disk quota exceeded" even though `/tmp` shows free space (other users'
  files), so every Robolectric test dies in setup. Workaround used for all
  test runs below: `TMPDIR=~/pass2-tmp` plus
  `JAVA_TOOL_OPTIONS=-Djava.io.tmpdir=~/pass2-tmp` (test workers ignore
  `TMPDIR` alone). One intermediate run without it produced 1,819 setup
  failures across the Android modules; those runs were discarded and
  re-run. The temporary directory was removed afterwards.
- No emulator was started. `scripts/__pycache__` created by the Python
  tests and all Gradle build output were cleaned afterwards.

## Fix applied

**Dock drag crashes when the dragged app leaves the list mid-drag.**
In `:ui:design`, `DockItem` renders the dragged row at alpha 0 — invisible,
but its Take out button (48 dp target) and the TalkBack "Take out" action
stay live, and "Remove row" stays tappable. A second touch can therefore
take the dragged app out (or remove its row) while the drag gesture is
live. `DockEditorState.remove`, `removeRow` and `restore` left
`dragging` pointing at a key no longer in `apps`, and `dragBy` then reads
`state.apps.first()` / `last()` for its clamp — an empty list (one-app
dock, its only app taken out) throws `NoSuchElementException` inside the
gesture handler. Fix: `remove`, `removeRow` and `restore` now end the
drag when its app is gone (`endDragIfGone` in `DockEditorState`), which
restores the invariant `dragBy` already assumed (`move` also guards its
index). Evidence before the fix: two new tests in `DockEditorStateTest`
failed with `dragging` still set (`com.example.app0`); after the fix both
pass. No behaviour changes when the dragged app stays in the list.

## Test and build results (exact, Pass 2)

Kotlin and JVM tests: 3287 tests, 664 failures, 0 errors, 1 skipped.
The 664 failures are the same stripped-media failures Pass 1 classified
(identical per-module counts), plus 2 new passing tests in `:ui:design`
(348 tests there, vs 346 in Pass 1). The pin tasks
`:core:trust:verifyLauncherPin` / `verifyCurtainPin` were excluded for
`:android:platform`, `:app` and `:tv:curtain` as in Pass 1.

| Module | Task | Tests | Fail | Skip |
| --- | --- | ---: | ---: | ---: |
| adb/session | test | 58 | 0 | 1 |
| adb/wire | test | 65 | 0 | 0 |
| android/platform | testDebugUnitTest | 13 | 0 | 0 |
| app (full) | testFullDebugUnitTest | 53 | 1 | 0 |
| app (play) | testPlayDebugUnitTest | 51 | 1 | 0 |
| build-logic/convention | test | 27 | 0 | 0 |
| core/backup | test | 67 | 0 | 0 |
| core/engine | test | 122 | 0 | 0 |
| core/flows | test | 436 | 21 | 0 |
| core/model | test | 4 | 0 | 0 |
| core/ops | test | 57 | 0 | 0 |
| core/planner | test | 173 | 0 | 0 |
| core/probe | test | 41 | 5 | 0 |
| core/registry | test | 52 | 0 | 0 |
| core/spec | test | 180 | 1 | 0 |
| core/trust | test | 51 | 7 | 0 |
| e2e | test | 7 | 0 | 0 |
| feature/backup | testDebugUnitTest | 67 | 0 | 0 |
| feature/connect | testDebugUnitTest | 161 | 0 | 0 |
| feature/launcher | testDebugUnitTest | 259 | 109 | 0 |
| feature/manage | testDebugUnitTest | 348 | 0 | 0 |
| feature/modules | testDebugUnitTest | 120 | 0 | 0 |
| feature/setup | testDebugUnitTest | 475 | 464 | 0 |
| testing/fake-adbd | test | 15 | 0 | 0 |
| testing/fixtures | test | 21 | 0 | 0 |
| tv/curtain | testDebugUnitTest | 16 | 0 | 0 |
| ui/design | testDebugUnitTest | 348 | 55 | 0 |

- `./gradlew checkModuleGraph`: passed.
- `./gradlew :app:assembleFullDebug` with the two pin tasks excluded:
  BUILD SUCCESSFUL. Same caveat as Pass 1: the APK lacks the stripped
  launcher/curtain APKs and picture JPGs and must not ship from this tree.
- `./gradlew :ui:design:lintDebug` (the touched module): BUILD SUCCESSFUL,
  0 errors.
- Python: `python3 -m unittest discover -s scripts/tests` ran 53 tests,
  all passed. `bash scripts/tests/curtain-cues.sh` exited 0. `bash -n`
  passes on every `scripts/*.sh`. `node --check` on the extracted script
  of `site/tvs/index.html` passes.

## What Pass 2 read fresh (all already guarded, nothing changed)

- Every `!!` in main sources (18 sites): `DocumentTvRepository` decode
  (wrapped in `runCatching` by `load()`), `OwnVersion.keep` (required
  regex group), `SessionEnd.switchOff` (loop entered only when the host
  is non-null), `HomeScreenMachine` (`sendsNew` guard), `ProblemReports
  .collapseRepeats` (run-length invariant), `UndoOrder.undoOrder`
  (`earliest` only emits records with a target), `DefaultPlanner`
  (`list!!` only when `HelperLines.listed` — false for null),
  `IndexRegistry.loadStored` (try/catch), `ProfileBundle` (brand groups
  are non-empty with non-null brand by construction in `generate`).
- Throwing collection calls in main sources: `first()`/`last()`/
  `subList` in `joinWords` (size ≥ 2 guard), `TvPreview` dock hero
  (`isNotEmpty` guard), `Rows` measure slots (fixed 3-slot contents),
  `Narration` overflow (coerced ≥ 0), `SetupScreens` segments (non-empty
  by construction); `getValue` in `AdbProber` (every key is in the
  `sections` expected list, which throws `ProbeException` when missing),
  `RestoreBundleReader` (manifest parse in try/catch), `DefaultPlanner`
  curtain counts (key present by construction), `JournalStepR.
  build`/`helperStepR` (`inside.maxOf` reached only after the arm record
  is found in `inside`); `CurtainActivity.group` (`charAt(0)` after the
  empty check).
- String formatting: all 146 `msg`/`lookMsg` ICU call sites cross-checked
  against their `strings.xml` definitions (every flag was an ICU plural
  branch, an apostrophe, or a `String.format` at the show site — e.g.
  `cyt_dock_row_removed` is formatted with `row + 1` where shown).
  Positional `%` sites take matching types; both `<plurals>` callers pass
  quantity and argument. No mismatch found.
- Manual address entry: `isHomeAddress` (length, digit, ≤255 and RFC 1918
  / link-local checks) behind the field's 3-dot enable rule.
- Cold start: `CytApplication` → `AppGraph` (signer deferred off the main
  thread) → `load()` guarded decode → `resolveStart` over the CRC-checked
  journal. `FileJournal.parse` drops torn tails; `PlanId` reaches file
  paths only from the app's own ids (Pass 1 item 3 stands).
- `OperationService`: background `startForegroundService` wrapped in
  `runCatching`; a failed start self-heals on the next run (the notice
  returns to null between runs). `CytLog` is bounded (2,000-line ring,
  5 × 1 MB files). `SecretBox`/`KeystoreAdbSigner`: load failure (incl.
  invalidated key) falls back to re-provisioning with self-tests.
  `Redactor` has no feeding call site that logs SSIDs or serials raw;
  `Scrub` additionally masks IPv6 and MACs.
- TV curtain: `Cue.parse` drops malformed cues (token regex, enum words,
  0–999 range matching the planner's `CUE_MAX`); `Progress` guards
  totals ≤ 0; both entry points require `WRITE_SECURE_SETTINGS`.
- Manifests: exactly one exported activity in `:app`, its service and the
  curtain's entries gated as Pass 1 recorded. Version 0.4.8 / code 30
  agrees with `fastlane/metadata/android/en-US/changelogs/30.txt`.
- Site: `site/tvs/tvs.json` is internally consistent (status counts match
  the 540 TVs, every status/reason/soon id resolves, required arrays
  present); the page script's unguarded field reads (`android`,
  `codenames`, `models`) hold for all 540 entries.
- TV-safety sweep (automated, against `Denylist` exact + prefix sets):
  every `ask: false` profile package matching launcher / keyboard /
  inputmethod / bluetooth / setup / systemui / hdmi / remote / wifi /
  screensaver words was listed (46 hits). Each is either denylisted,
  protected as the active IME/screensaver at plan time, a first-run-only
  initializer, or upstream-curated data with no evidence of harm (e.g.
  `com.amazon.wifilocker`, `com.google.android.partnersetup`). No entry
  was changed and none was added to any list.

## Found, not fixed

1. **`RestoreBundleReader` has no production caller in this tree.** The
   zip writer is wired (`ZipRestoreBundleWriter` via `AppGraph`); the
   reader is exercised only by `:core:backup` tests. Importing a restore
   zip on the phone appears to be unimplemented scope, not a reachable
   defect: no screen offers it. Left as is.
2. **Pass 1 items 1–5 stand unchanged.** Brand count wording (47 vs 48,
   no counting rule in tree), two unused strings (blank channel
   description, cosmetic), `PlanId` format check (no external input
   reaches it), `SecretBox.open` empty-plaintext refusal (sealed key is
   never empty), `:adb:pairing` empty by design. Pass 2 found no new
   evidence against any of those dispositions.

## Unverified (plainly)

- No emulator, device or real-TV run (ordered). The dock-drag fix is
  pinned by unit tests at the state level; the gesture itself (second
  finger on the invisible row) was traced in code, not driven on a
  device.
- The 664 media failures were not re-run green; the picture/APK files do
  not exist in this tree and creating placeholders is forbidden.
- Release signing, the F-Droid build and the Play upload were not run.
  Their Python unit tests pass (above).
- App downgrade with a saved Navigation 3 back stack from a newer
  version was reasoned about (destinations carry only validated ids from
  disk state) but not exercised; no emulator run was made to test it.
- Site pages were checked as data and by `node --check` only; no browser
  rendering check was done.
