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

---

# Ember Pass 3 — cleanyourtv-app (targeted: buildability, README accuracy, TV-safety, 2026-12-15)

## Result

Two defects cleared the bar and were fixed: the build failed cryptically
without the submodule although CONTRIBUTING promises an actionable message,
and the README's "Check the download" commands named a years-old APK
(`cleanyourtv-0.2.0.apk`) that no current download matches. Everything else
checked under the three themes was verified accurate or already guarded.
Nothing was added to any disable list. Pass 1's dock/media findings and
Pass 2's fix were not redone. Two files changed
(`core/spec/build.gradle.kts`, `README.md`) plus this section.

## Environment and method

- Same stripped tree (media absent; missing images/APKs are not defects and
  no placeholder was created). JDK 21.0.13.1 (`~/jdks/jdk21`) and the Android
  SDK reused from Pass 1 (`JAVA_HOME`/`ANDROID_HOME`, no `local.properties`).
- The `third_party/cleanyourtv` submodule arrived empty and was restored
  empty afterwards. For the positive-path runs only, it was linked to the
  Pass 1 clone at `/tmp/cyt-upstream` (verified at the pinned
  `b06ab21105c49900cb1ed76b24414dba1e21d0db`) and unlinked after. Test
  scratch used `TMPDIR=~/pass3-tmp` per Pass 2 (removed afterwards).
- No emulator, no commit/push/remote change. Build output from this pass
  was cleaned; a final timestamp scan shows only the two files below
  (plus this section) modified after Pass 2.

## Fixes applied

1. **Missing submodule: cryptic build failure where CONTRIBUTING promises
   instructions.** A clone without `--recurse-submodules` (the common
   mistake) failed `:core:spec:convertProfiles` with Gradle's generic
   "Input file does not exist … Make sure the directory exists", while
   CONTRIBUTING.md says "without it the build stops and tells you to run
   `git submodule update --init`". Evidence before the fix: that exact
   validation error from a run with the submodule empty. Fix in
   `:core:spec/build.gradle.kts`:
   - `convertProfiles`: the upstream `examples` input is now a file tree
     (a missing folder is an empty tree, so validation no longer pre-empts
     the check) and a `doFirst` guard throws a `GradleException` naming the
     directory and the fix (`git submodule update --init`, or clone with
     `--recurse-submodules`).
   - `bundleThemes`: the same guard as a new always-run `checkUpstreamThemes`
     task the Sync depends on. A first attempt as a `doFirst` on the Sync
     itself never ran — Gradle skips a Sync with a missing source as
     NO-SOURCE — and capturing a script-scope `Directory` broke the
     configuration cache; the shipped form captures only the path string.
   Verified after the fix, submodule empty: both tasks fail with the
   submodule message, on a stored and on a reused configuration cache with
   no problems. Verified with the pinned submodule linked: both tasks and
   `checkModuleGraph` succeed, both tasks are UP-TO-DATE on re-run (the
   file-tree input still tracks content), `:core:spec:test` is unchanged
   (below). No committed regression test: this repo has no Gradle TestKit
   harness (no `gradleTestKit` dependency in `gradle/libs.versions.toml`;
   the build-logic tests are pure unit tests), and the guard lives in a
   build script, so it is pinned by the direct Gradle runs above, not by a
   unit test. Disclosure: one build-internal task added
   (`checkUpstreamThemes`), one input declaration changed
   (`inputs.dir` → file tree); no user-visible behaviour changes.
2. **README download-check commands name the wrong APK.** `README.md`
   told readers to `sha256sum cleanyourtv-0.2.0.apk`, but the current
   release is 0.4.8 (`versionName` in `app/build.gradle.kts`) and release
   assets are named `cleanyourtv-X.Y.Z.apk` (`scripts/publish-release.sh`,
   CONTRIBUTING), so the commands as written fail on the latest download.
   Changed both lines to `cleanyourtv-0.4.8.apk`. (Touches no code; the
   signer hash beside it already matches
   `docs/release-signer.sha256`.)

## Test and build results (exact, Pass 3)

Targeted runs only — Passes 1–2 ran the full suite (3285/3287 tests, same
664 stripped-media failures) on code this pass did not touch outside
`:core:spec` task wiring and README text.

- Without the submodule: `:core:spec:convertProfiles` and
  `:core:spec:bundleThemes` fail with the new submodule message
  (stored + reused configuration cache, no cache problems).
- With the pinned submodule linked: `:core:spec:convertProfiles`,
  `:core:spec:bundleThemes`, `checkModuleGraph` — BUILD SUCCESSFUL;
  converter log: "173 profiles … sure sets for Amazon, Hisense, Panasonic,
  Philips, Sony, TCL, XGIMI, Xiaomi, …" (see README check below).
- `:core:spec:test`: 180 tests, 1 failure, 0 errors — the same single
  failure Passes 1–2 classified (`LauncherConfigCodecTest` "cinema: a
  picture exactly when the look shows one", the stripped wallpaper JPG).
- `:core:planner:test` (downstream consumer of the generated
  `profiles.json`, outputs deleted to force re-execution): 173 tests,
  0 failures — restored FROM-CACHE on identical inputs.
- `./gradlew assembleDebug --dry-run`: BUILD SUCCESSFUL; `:app:assembleDebug`
  resolves over both flavours, so the README's `./gradlew check
  assembleDebug` command names real tasks (CI runs the same pair).
- Python: `python3 -m unittest discover -s scripts/tests` — 53 tests, OK.

## README accuracy (verified, no change beyond fix 2)

- Counts: 173 profiles in `profile-meta.json`; the detailed per-brand
  numbers are exact (Xiaomi 29, TCL 26, Sony 22). Android 9+ matches
  `MIN_SDK = 28` in build-logic `Support.kt`; the 150-second watchdog
  matches `WATCHDOG_SECONDS = 150` in `DefaultPlanner.kt`; the signer
  SHA-256 matches `docs/release-signer.sha256`; the screen-lock
  requirement is wired (`ScreenLock`/`hasScreenLock()` in `AppGraph`);
  manifest permissions match the Privacy section's list.
- Links/anchors: `docs/history/README.md` exists;
  `CONTRIBUTING.md#propose-a-tv-profile` resolves to a real heading; the
  in-page anchors (#how-it-works, #safe-by-design, #supported-tvs) match
  headings. Image paths under `docs/images/` do not resolve in this
  stripped tree — by instruction, not defects, and no placeholder made.
- "What your TV gets": every named model (MiTV-MZTU1/MOEU1, Strong
  LEAP-S1, Toshiba hamamatsucho, MI MiProjM05) is corroborated by a
  `Graduated` row in `HomeSwitchRisk.kt` with matching makers/SDKs and by
  the 0.4.8 changelog entry. The eight brand-fallback brands named in the
  README are exactly the converter's full sure sets (log above).
- Brand count "47": unchanged. Pass 1 item 1 stands — Pass 3 added data
  both ways (the site data lists `SkyworthDigital` as its own brand row,
  while the upstream profile's marketing brand is Wanbo and its device
  maker is SkyworthDigital), so owner intent still cannot be proved from
  the tree and flipping the number would be a coin toss.

## TV-safety (fresh targeted sweep; no list changed, nothing added)

Re-counted from `profile-meta.json` (173 profiles) against `Denylist`:

- `ask: false` packages containing launcherx, gms, vending, systemui,
  settings (`android.settings`/`tv.settings`), bluetooth, hdmi,
  inputmethod or keyboard: **zero**. The matches under those words are all
  `ask: true` (3 bluetooth, 3 inputmethod, 1 keyboard), and an active
  keyboard/screensaver is additionally protected at plan time
  (`Denylist.reason` reads the snapshot).
- `com.google.android.apps.tv.launcherx` appears only as a stock launcher
  (61 profiles), never as a default-off package; stock-launcher handling
  stays with the home screen switch under its quirk rules.
- The 38 broad-word `ask: false` hits classify as: substring false
  positives (`com.tcl.atomic.servicecenter`, `…disclaimercustomization`
  matched "ime"), first-run initializers upstream lists switch off after
  setup (`com.google.android.partnersetup` ×15,
  `com.google.android.onetimeinitializer` ×15, `com.amazon.dummy.settings`
  ×1 — reboot-tested profiles, no in-tree evidence of harm), and the
  tungsten setup wizard ×2, which sits in `Denylist.setupWizards` +
  `home` category and may go off only through the gated home switch.
- One denylist-over-profile case confirmed live: a profile lists
  `com.haier.launcher.haiermatrix` as `ask: false`, but it is in
  `Denylist.vendorHomes`, and the denylist sits above every profile, so it
  is never switched off by default. No entry was added to any list.

## Found, not fixed

- Pass 1 items 1–5 and Pass 2's two noted items stand unchanged (brand
  count wording, two unused strings, `PlanId` format, `SecretBox`
  empty-plaintext refusal, empty `:adb:pairing`, `RestoreBundleReader`
  without a production caller). Pass 3 found no new evidence against any
  of those dispositions.
- The guarded tasks still require the submodule content itself: this fix
  makes the failure actionable, it does not (and must not) make the build
  pass without the pinned upstream data, since `profiles.json` and the
  themes are converted from it at build time.

## Unverified (plainly)

- No emulator, device or real-TV run (ordered). No clean-checkout build
  with the real bundled launcher/curtain APKs and picture media was done —
  they are stripped in this tree, so `check` still fails here on the pin
  tasks and screenshot/media tests exactly as in Passes 1–2. The
  submodule-guard positive path was verified against the pinned upstream
  commit `b06ab21` linked from a local clone, then restored empty.
- The full 3287-test suite was not re-run this pass (see above); the
  witnesses are `:core:spec:test`, `:core:planner:test`,
  `checkModuleGraph`, the two guarded tasks in both submodule states,
  and the Python tests.
- Release signing, F-Droid/Play flows and site rendering were not run;
  their Python unit tests pass. No browser check of `site/` was done.

---

# Ember Pass 4 — cleanyourtv-app (targeted: 32-bit TV performance, D-pad accessibility, 2026-12-16)

## Result

Three defects cleared the bar and were fixed: the picked-photo decode could
arrive at nearly twice its stated working size (up to four times the pixels
on low-memory hardware), making that photo re-scaled the same crop once per
JPEG quality tried, and the crop's zoom/pan were reachable by touch only.
Five files changed (`OwnPhoto.kt`, `PhotoCrop.kt`, `strings.xml`,
`OwnPhotoTest.kt`, new `PhotoCropA11yTest.kt`) plus this section. Nothing
was added to any disable list; no media was created; Passes 1–3 findings
were not redone.

## Environment and method

- Same stripped tree (media absent; missing media are not defects and no
  placeholder was created). JDK 21.0.13.1 (`~/jdks/jdk21`) and the Android
  SDK reused (`JAVA_HOME`/`ANDROID_HOME`, no `local.properties`).
- Test scratch used `TMPDIR=~/pass4-tmp` plus
  `JAVA_TOOL_OPTIONS=-Djava.io.tmpdir=~/pass4-tmp` per Pass 2 (removed
  afterwards). The `third_party/cleanyourtv` submodule was linked from the
  Pass 1 clone at `/tmp/cyt-upstream` (verified at pinned `b06ab21`) for
  the test runs and restored to its empty transfer state afterwards.
- No emulator, no commit/push/remote change. Build output from this pass
  was cleaned; a final timestamp scan shows only the five files above
  (plus this section) modified after Pass 3.

## Fixes applied

1. **Picked-photo decode overshoots its working size.** `OwnPhoto.decode`
   claimed a long side "at most WORKING_LONG_SIDE" (3200) but its loop
   stopped one doubling early: a 5000 px photo decoded at 5000 px, a
   12000 px photo at 6000 px — up to just under 6400 px, i.e. up to four
   times the intended pixels (a 6400×4800 ARGB bitmap is ~123 MB before
   any scaling, on exactly the low-memory phones where the picker runs).
   Evidence: the loop arithmetic (`long / (sample * 2) >= 3200`) against
   the comment's bound, tabulated in the new test. Fix in `OwnPhoto.kt`:
   `sampleSizeFor(longSide)` returns the largest power of two at least 1
   keeping the decoded long side at most 3200
   (`while (longSide > 3200 * sample) sample *= 2`), and `decode` uses it.
   Pinned by `OwnPhotoTest.theSampleSizeBoundsTheDecodedPhoto`
   (800→1, 3200→1, 3201→2, 5000→2, 6399→2, 6400→2, 6401→4, 12000→4,
   20000→8; decoded side at most 3200 throughout). Device decoder rounding
   of the sample is unverified (see Unverified).
2. **`OwnPhoto.make` re-scales the same crop for every quality.** `fit`
   tries all six qualities of a size before the next size (order pinned by
   the existing `theFirstSizeAndQualityThatFitsWins` test), and the encode
   lambda called `scaled(part, w, h)` on every try — the same crop scaled
   up to six times per size (18 worst case), each scale allocating its
   halving intermediates. Fix: `make` memoises the scaled bitmap per size
   and encodes the qualities from it. Output bytes are unchanged (same
   bitmap, same encodes); the existing noisy-photo contract test
   (`aNoisyPhotoFitsTheBudget`, at most 280 KB at a listed size) still
   passes. No counting test was added: scale calls inside `make` are not
   observable from outside without instrumentation, so the waste removal
   is structural (one scale per size reached) over the pinned try order.
3. **Photo crop zoom/pan unreachable without touch.** `PhotoCropContent`'s
   frame took pinch/drag only (`detectTransformGestures` on the Canvas);
   its semantics were a content description alone — no keyboard handler,
   no accessibility actions. A TalkBack, switch, keyboard or D-pad user
   could open the crop and press "Use this crop" at the default framing
   but could not frame the photo. The dock editor already sets the
   pattern this codebase follows (TalkBack actions instead of dragging);
   the crop had no equivalent. Fix in `PhotoCrop.kt` (touch gesture
   unchanged):
   - the frame is focusable and shows a 2 dp accent border only while
     focused (0 dp unfocused, so screenshots and touch visuals are
     unchanged);
   - custom accessibility actions "Zoom in/out", "Pan left/right/up/down"
     (six new strings `cyt_photo_zoom_*`/`cyt_photo_pan_*`), one step =
     zoom ×1.25, pan 0.2 of the room;
   - keys: arrows pan (respecting the same per-axis room guard as the
     gesture, and unconsumed at the pan edge so D-pad focus can leave the
     frame), `+`/`PageUp`/`ChannelUp` zoom in, `−`/`PageDown`/
     `ChannelDown` zoom out.
   Pinned by the new `PhotoCropA11yTest` (2 tests): the TalkBack actions
   and the key path each settle "Use this crop" on zoom 1.25 / panX 0.2
   and back. The body line still says "Pinch and drag…" (text unchanged);
   the alternatives sit alongside it.
   Disclosure: one focusable element and six semantics actions added; no
   layout, sizing or touch behaviour change.

## Test and build results (exact, Pass 4)

Targeted runs on the touched modules; the full suite was not re-run
(Passes 1–2 ran it on code outside this pass's edits).

- `:feature:launcher:testDebugUnitTest --tests "*OwnPhotoTest*"`:
  4 tests, 0 failures (3 pre-existing incl. the noisy-photo contract,
  1 new sample-size test).
- `:ui:design:testDebugUnitTest --tests "*PhotoCropA11yTest*"`:
  2 tests, 0 failures (both new).
- `:ui:design:testDebugUnitTest` (full): 350 tests, 55 failures,
  0 errors — the same 55 stripped-media failures as Passes 1–3
  (`TvShots.image` on missing pictures); the count grew 348 → 350 from
  the two new tests, all passing.
- `:ui:design:lintDebug`: BUILD SUCCESSFUL, 0 errors.
- Not run this pass: `:feature:launcher` full suite (259 tests, 109
  stripped-media failures at baseline; the touched `OwnPhotoTest` class
  above is the witness), APK assembly, release signing, Python tests
  (no script touched).

## What Pass 4 read fresh under the two themes (already sound, nothing changed)

- **The TV-resident code is 32-bit-safe by construction.**
  `:tv:curtain` is plain Java Canvas 2D: every paint, shader and path is
  built once in the constructor, and the draw path allocates nothing per
  frame (no `new` in any draw method). Frames are capped at 30 fps by
  the Choreographer skip in `CurtainActivity`, minSdk 26, no Kotlin,
  no AndroidX, no native code (the convention plugin even strips the
  Kotlin stdlib), so there are no ABI splits to missing-configure: a
  pure-Java APK runs on armeabi-v7a and arm64-v8a alike. Remote keys are
  handled sanely there: D-pad/Enter/Menu are consumed, Back finishes by
  default, and the curtain finishes itself when covered or after its
  240 s dead-man without a cue.
- **Phone UI focusability inventory.** All 27 `.clickable` sites plus
  every `selectable`, Material3 Switch/Slider and text field are
  focusable by Compose defaults; no `focusable(false)` exists in main
  sources. The only `pointerInput` surfaces are the dock drag (TalkBack
  actions exist, item 2 below), the look sheet's scrim tap (a redundant
  shortcut — the "Keep choosing" button beside it is the real control),
  and the photo crop (fixed above).
- **Other perf paths already bounded.** `glass()` and
  `scrollEdgeFade()` build brushes once per size via `drawWithCache`
  (no offscreen layers, per their comments, verified in code);
  screenshot thumbnails decode through a bounds-first sample capped at
  `SCREENSHOT_MAX_SIDE`; gallery pictures decode on demand at sample 8.
  The one infinite animation, the restart glyph's breathing glow, stops
  the moment the TV answers and yields to reduced motion; the welcome
  illustration plays once and rests. BouncyCastle (the largest jar
  dependency) serves only Ed25519/Blake2b verification in `:core:trust`
  and is pure Java; release R8 sizing is already gated at 8 MB.

## Found, not fixed (with mechanism)

1. **Keyboard/D-pad focus is invisible across the design system.** The
   custom pill/row/selectable primitives (`Buttons.kt`, `Rows.kt`,
   `ChoiceList.kt`, `SegmentedChoice.kt`, `StylePicker.kt`, …) use
   `clickable`/`selectable` with ripple indication only; no primitive
   collects focused state or draws a focus border (no `isFocused` /
   `onFocusChanged` use in main sources outside the crop frame this pass).
   Traversal and Enter/Space activation work mechanically, but on a TV
   remote the focus position cannot be seen, so D-pad operation is blind.
   Not fixed: the cure is a design-system-wide visual treatment (which
   border, on which primitives) plus on-device verification, which this
   pass's smallest-change bar and no-emulator order exclude. Sketch:
   collect `isFocusedAsState` from the interaction source each primitive
   already holds and draw the accent rim exactly as fix 3 does for the
   crop frame. The phone app declares no leanback category; if TV-box
   operation is ever a supported mode, this becomes the first fix.
2. **Dock reorder needs TalkBack/switch or touch; D-pad alone cannot.**
   `DockItem`'s row carries the Move/Take-out custom actions but is not
   itself focusable, and the grip is `clearAndSetSemantics{}` by design;
   a D-pad user can focus only the Take out button. Touch drag and the
   TalkBack/switch actions both exist (the code comment states this
   intent), so the unreachable case is specifically remote-without-
   accessibility-service. Not fixed: a D-pad move mode (focusable rows,
   arrow-key moving with at-edge release) is an interaction-design
   decision touching the sheet's scroll/focus behaviour, beyond a
   smallest-correct-change pass.
3. **Curtain redraws at 30 fps even when reduced-motion frames repeat.**
   `CurtainView.frame` calls `invalidate()` unconditionally. With motion
   on, bobbing/breathing/dot-bounce make every frame genuinely
   different, so the redraws are real; with motion off and no tween
   window active, identical frames redraw at 30 fps until the next cue,
   the finale, or the 240 s dead-man. Not fixed: a "settled" predicate
   must span roughly fifteen tween windows (chip, band, silver, glow,
   hole, flash, fade, finale…); a missed window freezes the curtain —
   visible wrong behaviour traded against heat on a mains-powered TV.
   The safe version needs per-stage frame tests first.
4. **Pass 1–3 items stand unchanged** (brand count wording, two unused
   strings, `PlanId` format, `SecretBox` empty-plaintext refusal, empty
   `:adb:pairing`, `RestoreBundleReader` without a production caller).
   Pass 4 found no new evidence against any of those dispositions, and
   no entry was added to any disable/denylist.

## Unverified (plainly)

- No emulator, device or real-TV run (ordered). Unverified on hardware:
  ImageDecoder's actual sampled pixel size for a given
  `setTargetSampleSize` (the arithmetic bound is pinned, decoder
  rounding is not); D-pad traversal of the crop frame on a TV box; the
  focused frame border's appearance; curtain frame cost on a 32-bit TV
  GPU; the bundled TV launcher's own performance/D-pad handling (its APK
  is stripped from this tree and its source is not in it).
- `:feature:launcher`'s full suite and its `PhotoCropContent` screenshot
  were not re-run green here: untouched by edit, but blocked by the same
  stripped-media baseline (109 failures) as Passes 1–3, and placeholders
  are forbidden. The crop change draws nothing new unfocused, by
  construction (0 dp border, semantics-only additions).
- No APK was assembled this pass; the touched modules are witnessed by
  their unit tests and `:ui:design:lintDebug` above. Release signing,
  F-Droid/Play flows and site rendering were not run.
