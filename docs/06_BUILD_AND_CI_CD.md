# TactileBand — Build, CI/CD, Signing, and Release

**Document:** `06_BUILD_AND_CI_CD.md`
**Status:** Locked workflow for v1. Founder decisions inside this document carry a stated default so work can proceed without guessing.
**Platform:** Native Android, Kotlin with Jetpack Compose, package `com.tactileband.app`.
**Founder constraint:** The founder is in Pakistan, works mobile-only with no computer, and has a $0 budget until the one-time Google Play developer registration fee of $25, paid only when the app is ready for the store.
**Companion documents:** `CLAUDE.md` (master rules), `README.md`, `docs/01_PRD.md`, `docs/02_ARCHITECTURE.md`, `docs/03_UI_UX_SPEC.md`, and the keyboard, audio-asset, roadmap, and test-plan documents that follow this one in the `docs/` series.

> **Templates:** every workflow block is a **conceptual YAML blueprint template**, not production or app code. At skeleton creation, the agent adapts it to then-current stable tool versions, pins actions deliberately, and proves it with a green run. An unrun blueprint is a plan, not evidence.

> **Precedence rule.** If this document ever conflicts with a Locked Decision in `CLAUDE.md`, `CLAUDE.md` wins, work stops, and the conflict is reported to the founder. This document never authorises monetization, ads, accounts, a backend, analytics, or an `INTERNET` permission in v1.

---

## 1. Locked build and release decisions

These decisions are settled for v1 and are repeated here so that no build, signing, or store step quietly reopens them.

| Area | Locked decision |
|---|---|
| App identity | Native Android app, Kotlin only for app code, Jetpack Compose with Material 3, single activity. Package name `com.tactileband.app`. The package name is permanent once the app is published on Google Play, so it is never changed casually. |
| Price and model | Free forever. No monetization, no ads or ad SDKs, no in-app purchases, no subscriptions, no paywall, no donation prompts inside the app. |
| Accounts and backend | No accounts, no sign-up, no login, no profiles, no cloud sync, no backend server, no analytics service, no crash-reporting service that phones home, no remote config, no push-notification service. |
| Network | No `INTERNET` permission in v1. The app installs and plays completely offline, including in aeroplane mode. GitHub Actions is how the app is *made*; the app itself never uses the network. |
| Persistence | Jetpack DataStore (Preferences) for local settings only, on the device. Nothing about the user leaves the phone. |
| Audio | Android `SoundPool` in v1 behind the audio-engine interface defined in `docs/02_ARCHITECTURE.md`. Oboe is a later, measured upgrade, never the starting point. |
| Build machine | GitHub plus GitHub Actions on the free tier. No step may require the founder to own a computer, Android Studio, a paid account, or paid software. |
| Artifacts | Debug APK for everyday testing and direct sharing with testers. Signed release AAB (Android App Bundle) for Google Play. A signed release APK may also be produced for direct sharing outside the store. |
| Store fee | Google Play developer registration is a one-time $25 fee, paid only when the app is genuinely ready for store testing and release. Everything before that point costs $0. |
| Signing secrets | Signing keys and passwords live only in GitHub Actions secrets and in the founder's offline backup. They never enter the repository, issues, pull requests, logs, chat, or this documentation. |
| Instruments and order | 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar, in that exact order, in the app, in release notes, and in the store listing. |

### 1.1 What "mobile-only" really means for this project

Mobile-only means the founder can direct, approve, download, install, and test from a phone while machines do the heavy work. The founder owns the GitHub and later Play Console accounts via the GitHub app or phone browser with TalkBack or Jieshuo. Agents write code on branches and open pull requests; the founder approves plain-English summaries and is never asked to read raw code, inspect screenshots visually, or run terminal commands. GitHub Actions compiles, lints, tests, signs, and packages; the founder downloads and installs the APK. A borrowed computer may only ever be a one-time optional convenience (Section 9), never a recurring dependency.

### 1.2 Founder decisions with defaults

The following choices belong to the founder. Each one has a default that applies until the founder says otherwise, so no work is blocked waiting for an answer.

- **Decision — Repository visibility.** Default: start **private** during skeleton, signing, and sample-licence setup, then go **public** before community testing, after a secret scan and licence check.
- **Decision — Repository name.** Default: `tactileband`, owned by the founder's personal GitHub account. The app package name stays `com.tactileband.app` regardless of the repository name.
- **Decision — Merge method.** Default: squash merge, so each pull request becomes one clear commit on `main` with a plain-English message.
- **Decision — Play account type.** Default: a **personal** Play Console account in the founder's own name, registered only when Section 12 is satisfied. An organisation account only if a real registered organisation exists later.
- **Decision — Play upload method.** Default: **manual upload** of the signed AAB in Play Console. Automated publishing is not set up in v1; it adds a credential to protect and releases are rare.
- **Decision — Privacy policy hosting.** Default: a free page in the public repository, served with GitHub Pages or linked directly as a readable document, written in plain English. No paid hosting, ever.
- **Decision — Licence.** Default until the founder chooses: no licence file means no copying or redistribution beyond viewing and contributing for review, as the README states. The founder chooses before going public; README and About & Credits record it in the same change.

---

## 2. Repository setup, mobile-only, step by step

This section assumes only an Android phone, a screen reader, an email address the founder controls, and an internet connection for setup. The app being built needs no internet; GitHub obviously does.

### 2.1 Before creating anything

1. **Secure the email account first:** strong unique password, two-step verification on, recovery codes on paper kept private — never photographed into a shared album or sent in chat. GitHub and Play both recover through email.
2. **Choose the GitHub username deliberately:** short, based on founder or project, checked by ear before confirming; usernames are painful to change.
3. **Decide the repository visibility** using the default in Section 1.2: private first.

### 2.2 Create the GitHub account from the phone

1. Install the official GitHub app, or open `github.com` in the phone browser (needed for some settings pages). Both are free.
2. Sign up with the secured email, chosen username, and a strong unique password kept in a password manager or written down offline. Never share it with any agent or chat.
3. Verify the email using GitHub's link or code, typed by the founder only.
4. Turn on **two-factor authentication** immediately (authenticator app on the same phone is the default); save recovery codes on paper. This is not optional: whoever controls this account controls the signing secrets and the app's updates.
5. Add a short English profile line, for example "Founder of TactileBand, a free blind-first music instrument app." Never publish a phone number or home address.

### 2.3 Create the repository from the phone

1. In the GitHub app or browser, choose **New repository**.
2. Owner: the founder's account. Repository name: `tactileband` (Section 1.2 default).
3. Description, in English: "TactileBand — a free, blind-first Android music instrument app: harmonium, tabla, piano, and guitar, playable by touch or external QWERTY keyboard."
4. Visibility: **Private** at first, per the default decision.
5. Initialise with a README. Do not add a licence yet unless the founder has already chosen one; an unchosen licence is stated honestly in the README rather than guessed.
6. Add GitHub's Android `.gitignore` template if offered; the agent completes it in the first pull request (Section 4.3).
7. Create the repository. Commit `CLAUDE.md`, `README.md`, and `docs/` before app code, so every agent reads the rules first.

### 2.4 Repository settings to apply once

These live in browser GitHub; the phone browser's desktop-site option may be needed. An agent may guide in plain English, but the founder taps the final controls. Nobody else logs in as the founder.

1. **Default branch:** `main`. All work branches from `main` and returns through pull requests.
2. **Branch protection for `main`:** pull request required; CI (Section 7) required and passing; branch up to date; force pushes and deletions blocked. The founder may merge the founder's own approved pull requests, but failing CI is never mergeable.
3. **Actions permissions:** workflows allowed; token permissions read-only by default, widened only for a named job need, justified in its pull request.
4. **Secrets:** added later under Settings, secrets and variables, Actions, with the names in Section 9.4, typed by the founder only.
5. **Issues:** enabled, with bug and accessibility templates before public testing asking for instrument, screen reader, input method, steps, expected and actual results.
6. **Discussions/wiki:** off by default. Documentation lives in `docs/`, versioned with the code.

### 2.5 What the repository contains

The layout below is the target shape. It is a map, not app code.

```text
tactileband/
├── CLAUDE.md                  Master AI coding rules and locked decisions
├── README.md                  Public overview, install and build explanation
├── PRIVACY.md                 Plain-English privacy policy (Section 13)
├── CHANGELOG.md               Simple-English release history
├── docs/
│   ├── 01_PRD.md
│   ├── 02_ARCHITECTURE.md
│   ├── 03_UI_UX_SPEC.md
│   ├── 04_KEYBOARD_AND_A11Y_SPEC.md
│   ├── 05_AUDIO_ASSETS_SPEC.md
│   ├── 06_BUILD_AND_CI_CD.md  This document
│   ├── 07_ROADMAP_AND_TASKS.md
│   └── 08_TEST_PLAN.md
├── app/                       The single Android app module (Kotlin, Compose)
├── gradle/
│   └── libs.versions.toml     Version catalog (Section 5)
├── .github/
│   └── workflows/             CI and release workflow files (Sections 7-8)
└── store/                     Store listing text and graphics sources
```

**Decision — Store assets location.** Default: keep listing text, screenshot descriptions, and graphic sources under `store/`, so published words are reviewable and never trapped inside Play Console alone.

---

## 3. Branch, commit, and pull-request rules for AI agents

These rules protect a founder who approves work by listening to summaries, not reading diffs.

### 3.1 Branches

- `main` is always buildable and always the truth. Nobody commits directly to `main`, including agents with write access, and nobody force-pushes any shared branch.
- Every task gets a short-lived branch from latest `main`, named by kind and topic: `feature/harmonium-play-mode`, `fix/tabla-left-handed-mirror`, `docs/build-and-ci-cd`, `ci/release-workflow`, `chore/dependency-update`.
- One concern per branch and pull request. Small pull requests are reviewable by ear; giant ones are not.
- A branch behind `main` is updated before review, and CI must pass on the updated result.
- Merged branches are deleted; abandoned ones are closed with a plain-English reason.

### 3.2 Commits

- Commit messages are simple English saying what changed and why, for example "Fix left-handed Tabla mirroring so no stroke is lost". "Minor fixes" and "update" are not commit messages.
- Reference the issue or decision by number or section, so future agents find the reasoning.
- Code, tests, and docs for the same behaviour move in the same pull request (`CLAUDE.md` doc-sync). A behaviour change without its doc update is incomplete.
- No commit may contain secrets, signing keys, passwords, tokens, personal data, or unlicensed assets. If a secret is ever committed, the agent tells the founder immediately, the secret is treated as compromised and rotated, and history cleanup follows. Quietly deleting the file is forbidden.
- No commit may contain placeholder screens, fake buttons, dead menu items, or unfinished content intended for a release build.

### 3.3 Pull requests and founder approval

Every pull request description states, in plain English a screen reader can follow:

1. What changed and why, in a few short sentences.
2. Accessibility impact: which screens, labels, focus order, or announcements changed, and how TalkBack and Jieshuo behaviour was checked.
3. Key-map impact: whether any physical key, Alt shortcut, or touch equivalent changed. The expected answer is almost always "no change"; a change here needs founder approval and loud release notes, because muscle memory is sacred.
4. Test evidence: which unit tests, UI tests, lint checks, and CI runs passed, with links the founder can open on a phone. A claim without a green run or a described device check is not evidence.
5. Documentation updated in the same change, named file by file.
6. Risk and rollback: what could break, and how reverting this pull request would restore the previous behaviour.

The founder approves, requests fixes, or rejects from the phone. Approval covers exactly what the description says; extra work gets a second pull request. CI must be green before merge; tests are never disabled to pass; failures are reported honestly with their cause.

### 3.4 Releases are tagged, never improvised

A release is deliberate: version bump, changelog, Sections 11–12 checklists, then a `v1.0.0`-form tag on `main`, from which Section 8 builds. No "quick release" from a random branch, no replacing a published artifact under the same version. A bad release is fixed forward with a higher version code (Section 15).

---

## 4. Project skeleton rules the build depends on

### 4.1 Single module, single activity

V1 is one Gradle module, `app/`, holding the single-activity Compose app (`com.tactileband.app`). This keeps CI fast and signing in one place. Package boundaries are treated as module boundaries; extra modules only when an architecture-document trigger is met, recorded in the decision log.

### 4.2 Build types

Two build types exist, and only two, until a real need proves otherwise:

- **Debug:** every push and pull request; standard debug key; installable for testing, never for the store; artifact names say so. Extra logging and latency instrumentation allowed.
- **Release:** from a tag or deliberate manual run; signed with the upload key from secrets; shrinking enabled only after tests prove sample loading and accessibility semantics survive. No placeholders, user-behaviour logging, or test back doors.

No staging build type in v1: Play testing tracks (Section 15) provide staged audiences without multiplying variants.

### 4.3 Ignore rules and what never enters Git

`.gitignore` excludes local Gradle/Android Studio state, build outputs, local properties, keystores and key files of every common extension, environment files, and OS clutter. The agent verifies each dangerous pattern with a dummy file, confirms Git ignores it, then deletes the dummy.

### 4.4 Reproducibility

The Gradle wrapper is committed, so every machine uses the same Gradle version. Versions come only from the catalog (Section 5). The debug build must succeed from a clean checkout with no local files and no secrets.

---

## 5. Gradle and the version catalog

Gradle uses the Kotlin DSL. This section states what the configuration must contain; it contains no build code. The agent writes it at skeleton creation from then-current official guidance and proves it in CI.

### 5.1 Version catalog

All dependency and plugin versions live in one version catalog file, `gradle/libs.versions.toml`, organised into versions, libraries, bundles where genuinely useful, and plugins. Rules:

- No version number is hard-coded in a module build file. If a version is not in the catalog, it does not exist.
- Every entry is free, open-source, and licence-compatible; AndroidX/Jetpack/Kotlin preferred. Each new dependency is justified in its pull request: purpose, why the platform cannot do it, licence, size, and confirmation it collects no data, shows no ads, needs no account or key, and works offline.
- Analytics, advertising, phone-home crash reporting, and account SDKs are banned; their presence is a defect.
- Updates arrive as their own small pull requests with the library changelog in plain English, CI, and a device smoke test. The founder approves described risk, not version numbers.
- **Decision — Update bot.** Default: free Dependabot for security alerts and grouped updates; a human or agent reviews every pull request. A bot proposes, never merges.

### 5.2 SDK levels

- **Decision — Minimum SDK.** Default: **API 26 (Android 8.0)**, matching the PRD, chosen to include affordable phones common in the blind community. Raising the minimum is a founder-visible decision recorded in the decision log with reasoning about which users would be left behind. It is never raised casually to make a library happy.
- **Decision — Compile and target SDK.** Default: highest stable version the chosen Android Gradle Plugin supports at skeleton creation, never below Play's current requirement. Reviewed before every store release, since Play raises it on a schedule and falling behind blocks updates.
- Correct behaviour across the range is proven by the test plan's device matrix, not optimism.

### 5.3 App identity in the build

The configuration declares application ID `com.tactileband.app`, version from Section 10, and the SDK levels above. It declares **no `INTERNET` permission**, and CI fails if that permission or any analytics/advertising component appears in the merged manifest. Tests likewise assert the exact Start/Exit TTS wording and instrument order, so drift fails loudly.

### 5.4 Build performance on free CI

Cache Gradle dependencies and outputs with the standard free actions; run lint, tests, and the debug build in one job; keep samples sensibly compressed. CI should take minutes. Slowness is investigated and recorded; paid CI is never the fix under the $0 rule.

---

## 6. GitHub Actions overview

Two workflows run the whole project, so the founder can remember each one, find its runs by ear, and tell testers exactly which artifact to download.

| Workflow | File | Trigger | Produces |
|---|---|---|---|
| CI | `.github/workflows/ci.yml` | Every push to `main`, every pull request, and manual run | Lint result, unit-test result, debug APK artifact |
| Release | `.github/workflows/release.yml` | A version tag such as `v1.0.0`, or a deliberate manual run by the founder | Signed release AAB artifact, signed release APK artifact, checksums |

Shared rules for both workflows:

- GitHub-hosted Linux runners only: free for public repositories, within free limits for private ones. No self-hosted or paid runner, no external build service.
- Exact commit checked out; nothing built from uncommitted files.
- Java version required by the Android Gradle Plugin, Gradle cache restored, committed wrapper invoked. Tool versions stated in the workflow, updated in reviewed pull requests.
- Actions pinned deliberately, ideally to a full commit SHA for third-party actions; official GitHub/Gradle actions preferred.
- Permissions read-only by default; write only for a named reason, such as attaching GitHub Release artifacts.
- Secrets referenced by name, masked in logs, never printed or uploaded. Existence is checked by non-emptiness, never by revealing a value.
- Failures are reported with the failed step, plain-English cause, fix, and run link. Logs alone are never the explanation; they are hard to read by screen reader on a phone.

---

## 7. CI workflow: lint, tests, and debug APK

The CI workflow answers one question on every change: does this code still build, pass its tests, obey its rules, and produce an installable APK the founder can try?

### 7.1 What CI must do, in order

1. Check out the commit.
2. Set up Java and the Gradle cache.
3. Run the formatter and linter check (ktlint or the project's chosen equivalent). Code that fails lint does not merge.
4. Run the unit tests: key maps for all four instruments, Tabla left-handed mirroring, Guitar chord degrees, Enter-plus-number switching, arrow clamping, Backspace panic versus double-press exit, forbidden-key ignoring, key-repeat ignoring, Alt info answers, exact TTS strings, no-auto-TTS paths, drawer and instrument order, and the manifest checks from Section 5.3.
5. Build the debug APK.
6. Upload the debug APK as a named artifact, together with test and lint reports when they exist, so a failure can be inspected without rerunning anything.
7. Fail the run if any earlier step failed. A green run with a silently skipped test suite is a false green and is treated as a defect in the workflow itself.

Emulator UI tests run in CI only if fast and reliable on free runners; otherwise they run on real devices via Section 11 and the test plan, while CI runs every device-free test. Flaky tests are fixed or openly quarantined with an issue and manual replacement, never quietly deleted.

### 7.2 Conceptual blueprint template — CI workflow

**Conceptual YAML blueprint template. Not production code. Adapt versions and task names at skeleton creation and prove with a green run.**

```yaml
# CONCEPTUAL TEMPLATE: .github/workflows/ci.yml
name: CI

on:
  push:
    branches: [main]
  pull_request:
  workflow_dispatch:

permissions:
  contents: read

concurrency:
  group: ci-${{ github.ref }}
  cancel-in-progress: true

jobs:
  build:
    name: Lint, unit tests, debug APK
    runs-on: ubuntu-latest
    steps:
      - name: Check out the commit
        uses: actions/checkout@PINNED_VERSION

      - name: Set up Java
        uses: actions/setup-java@PINNED_VERSION
        with:
          distribution: temurin
          java-version: "VERSION_REQUIRED_BY_ANDROID_GRADLE_PLUGIN"

      - name: Set up Gradle with caching
        uses: gradle/actions/setup-gradle@PINNED_VERSION

      - name: Lint and format check
        run: ./gradlew lintDebug ktlintCheck

      - name: Unit tests
        run: ./gradlew testDebugUnitTest

      - name: Build debug APK
        run: ./gradlew assembleDebug

      - name: Upload debug APK artifact
        uses: actions/upload-artifact@PINNED_VERSION
        with:
          name: tactileband-debug-apk
          path: app/build/outputs/apk/debug/*.apk
          if-no-files-found: error
          retention-days: 30
```

When realising the blueprint: artifact names include app name and build type; the run summary states version name, version code, and commit. **Decision — Debug artifact retention.** Default: 30 days.

---

## 8. Release workflow: signed AAB and APK

The release workflow turns a tagged, approved commit into store-ready files. It is the only workflow allowed to touch signing secrets, and it never runs on an ordinary pull request, so unreviewed code can never reach the signing key.

### 8.1 What the release workflow must do, in order

1. Trigger only from a version tag matching the versioning scheme in Section 10, or from a manual run started deliberately by the founder on `main`.
2. Check out the tagged commit and verify that the tag, the version name in the build configuration, and the changelog entry agree. A mismatch fails the run before anything is signed.
3. Run the same lint and unit tests as CI. A release never skips tests because it is in a hurry.
4. Decode the upload keystore from the base64 secret into a temporary file outside the repository checkout, with restrictive file permissions, and delete it when the job ends, including on failure.
5. Build the signed release AAB for Google Play and the signed release APK for direct sharing, passing keystore location, passwords, and alias through environment variables sourced from secrets, never through command-line arguments that could appear in logs and never through files committed to Git.
6. Verify the signatures of both artifacts with the Android signing verification tooling available on the runner, and fail if verification fails.
7. Generate a checksum file (SHA-256) for each artifact, so anyone downloading a direct APK can confirm the file is exactly the one the workflow produced.
8. Upload the AAB, APK, and checksums as release artifacts with long retention, and, when the run came from a tag, attach them to the matching GitHub Release with the simple-English release notes from the changelog.
9. Print a plain-English run summary: version name, version code, tag, commit, artifact names, and the next human step, which is manual upload to Play Console under the default decision in Section 1.2.

### 8.2 Conceptual blueprint template — release workflow

**Conceptual YAML blueprint template. Not production code. Secret names are the locked names from Section 9.4. Adapt versions and task names at skeleton creation and prove with a green run on a test tag before any real release depends on it.**

```yaml
# CONCEPTUAL TEMPLATE: .github/workflows/release.yml
name: Release

on:
  push:
    tags: ["v*.*.*"]
  workflow_dispatch:

permissions:
  contents: write   # Only to attach artifacts to the GitHub Release.

jobs:
  release:
    name: Signed release AAB and APK
    runs-on: ubuntu-latest
    environment: release
    env:
      ANDROID_KEYSTORE_PASSWORD: ${{ secrets.ANDROID_KEYSTORE_PASSWORD }}
      ANDROID_KEY_ALIAS: ${{ secrets.ANDROID_KEY_ALIAS }}
      ANDROID_KEY_PASSWORD: ${{ secrets.ANDROID_KEY_PASSWORD }}
    steps:
      - name: Check out the tagged commit
        uses: actions/checkout@PINNED_VERSION

      - name: Set up Java
        uses: actions/setup-java@PINNED_VERSION
        with:
          distribution: temurin
          java-version: "VERSION_REQUIRED_BY_ANDROID_GRADLE_PLUGIN"

      - name: Set up Gradle with caching
        uses: gradle/actions/setup-gradle@PINNED_VERSION

      - name: Lint and unit tests
        run: ./gradlew lintRelease testReleaseUnitTest

      - name: Decode the upload keystore from its secret
        env:
          ANDROID_KEYSTORE_BASE64: ${{ secrets.ANDROID_KEYSTORE_BASE64 }}
        run: |
          # Decode into a temporary file outside the checkout.
          # Never print the secret or the decoded file.
          # The build reads the path from an environment variable.

      - name: Build signed release AAB and APK
        run: ./gradlew bundleRelease assembleRelease

      - name: Verify signatures and write checksums
        run: |
          # Verify AAB and APK signatures; fail the run if invalid.
          # Write SHA-256 checksums beside the artifacts.

      - name: Upload release artifacts
        uses: actions/upload-artifact@PINNED_VERSION
        with:
          name: tactileband-release
          path: |
            app/build/outputs/bundle/release/*.aab
            app/build/outputs/apk/release/*.apk
          if-no-files-found: error
          retention-days: 90

      - name: Remove the decoded keystore
        if: always()
        run: |
          # Delete the temporary keystore file, even after failure.
```

The `release` environment in the blueprint is a GitHub deployment environment. Default decision: protect it so that only the founder can approve a release run that accesses signing secrets, and store the signing secrets as environment secrets for that environment rather than general repository secrets, so ordinary CI can never read them. If environment protection proves awkward on the free plan at setup time, the fallback default is repository secrets plus the tag-only trigger, with the difference recorded in the decision log. Either way, pull requests from forks never receive secrets, and no workflow change that widens secret access merges without explicit founder approval described in plain English.

---

## 9. Signing strategy and secrets

Signing is how Android and Google Play know an update truly comes from TactileBand. It deserves plain words, because it is the one place where a mobile-only, $0 project can make an irreversible mistake.

### 9.1 The two keys, explained simply

- The **app signing key** is the identity users' phones trust. With **Play App Signing**, which is Google's standard and this project's default decision, Google holds and protects this key, and signs the final app delivered from Play. The founder never has to guard it alone.
- The **upload key** is the key the founder holds. It signs the AAB uploaded to Play Console, proving the upload comes from the project. GitHub Actions uses this key, from secrets, in the release workflow.
- If the upload key is ever lost or compromised, it can be **reset through Play Console support** after identity verification, because Google holds the real app signing key. That safety net is the main reason Play App Signing is the default. Losing an upload key is a bad week; it is not the end of the app.
- Direct APKs shared outside Play are signed with the upload key. A phone only accepts an update to an installed app when the signature matches, so the same upload key must sign every direct APK, forever. Changing keys forces every direct-APK user to uninstall and reinstall, losing local settings. The key is therefore treated as permanent project property.

### 9.2 Generating the upload keystore without a computer — honest options

A keystore is a small encrypted file holding the upload key, protected by passwords. It is normally created with the Java `keytool` program on a computer. The founder has no computer, so the honest options, in order of preference, are:

1. **Generate it on the phone with a terminal app.** Free terminal environments for Android, such as Termux with an OpenJDK package, can run `keytool` locally on the phone. This keeps the keystore and passwords on the founder's own device, costs $0, and needs no other person. Honest costs: it is fiddly with a screen reader, package downloads are large, and the founder must then move the keystore file into a safe backup and encode it into a GitHub secret, all from the phone. An agent may provide exact steps and expected prompts in plain English, but the founder types every password personally and never shares the screen, the file, or the passwords with the agent.
2. **Borrow a trusted computer once.** A family member's, school's, or library computer with a Java development kit can generate the keystore in minutes. Honest costs: the founder must trust that machine, generate the file, copy it to the founder's own storage, and delete every copy from the borrowed machine, including the recycle bin, before leaving. Passwords are typed by the founder only. This is a one-time convenience, never a recurring dependency, and it is acceptable only with a machine and owner the founder genuinely trusts.
3. **Generate it in a one-time GitHub Actions run.** A manually triggered workflow on the private repository could generate a keystore on the runner. Honest warning: this is the weakest option and is **not the default**. The generated file and passwords must travel back to the founder as an artifact or log output, which exposes them to anyone with repository access, and the run, its artifacts, and its logs must then be deleted immediately and completely. There is deliberately **no blueprint template for this option in this document**, because a reusable template would normalise a risky practice. If the founder ever chooses it, it is designed once, for that single run, with the risks stated in writing first, on a private repository, followed by immediate download, deletion of the run and artifacts, and storage of the secrets exactly as in Section 9.4.
4. **Never use an online keystore generator website.** A website that creates a signing key can keep a copy, and a copied signing key means someone else can sign apps as TactileBand. No convenience justifies this. The same rule applies to online base64 encoders for the keystore file: encoding happens on the founder's phone or in the founder's own workflow, never on a stranger's website.

Whichever option is chosen, the key itself uses a strong, unique password for the keystore and for the key alias, a validity period measured in decades, and an alias name the founder records, with `tactileband-upload` as the default alias. The certificate details use the project or founder name honestly; no fake company, address, or identity is invented.

### 9.3 Backup responsibility

The founder keeps, offline and private: the keystore file itself in at least two separate places the founder controls, such as encrypted phone storage and a USB drive kept at home, plus the keystore password, key alias, and key password written on paper kept separately from the file. GitHub secrets are a working copy for automation, not a backup, because secret values cannot be read back out of GitHub. If the phone is lost, the paper and the second file copy are how the project survives. Backup locations are never written in the repository or shared in chat; only the fact that backups exist is recorded.

### 9.4 Secret names — locked

Exactly these names are used, so workflows, documentation, and the founder's memory agree:

| Secret name | Contents |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | The upload keystore file, base64-encoded so it can be stored as a text secret. |
| `ANDROID_KEYSTORE_PASSWORD` | The keystore password. |
| `ANDROID_KEY_ALIAS` | The key alias inside the keystore, default `tactileband-upload`. |
| `ANDROID_KEY_PASSWORD` | The password for that key alias. |

No Play service-account secret exists in v1, because upload is manual by default. No other secret is added without a plain-English justification and founder approval. Secrets are entered by the founder in GitHub settings, in the `release` environment where possible, and are rotated immediately if exposure is ever suspected: a new upload key is generated, Play Console is asked to reset the upload key where needed, the four secrets are replaced, and direct-APK users are told honestly if a reinstall is required.

### 9.5 Absolute signing rules

Never commit a keystore, password, or base64 keystore to Git. Never send them in chat, email, or issues. Never print them in workflow logs. Never upload a keystore as a build artifact. Never share the founder's GitHub or Play Console login with an agent or contributor; collaborators get their own accounts and the minimum repository role for their task. An agent that needs a secret changed asks the founder to change it and reports the result; the agent never receives the value.

---

## 10. Versioning

- **Version name** is the human version, in semantic style: `MAJOR.MINOR.PATCH`, for example `0.1.0` for the first testable build, `1.0.0` for the first public release, `1.1.0` for a feature release, and `1.0.1` for a fix-only release. Pre-release test builds may carry a suffix such as `0.9.0-beta.1`, stated in the artifact name and release notes.
- **Version code** is the integer Android and Play compare. It increases monotonically, by at least one, for every build uploaded to Play or shared as an update, and is never reused, even for a withdrawn release. Default scheme: start at `1` and increase by one per store upload, recorded beside the version name in the changelog. A clever encoded scheme is unnecessary complexity for a small project; monotonic and recorded beats clever.
- Every release bumps both numbers together, updates `CHANGELOG.md` in simple English, and is tagged `vMAJOR.MINOR.PATCH` on `main`. The release workflow refuses to sign when tag, version name, and changelog disagree.
- Release notes always state what is new, what is fixed, what testers should try, and any key-map or flow change in loud, unmissable words. A silent key-map change in a release is forbidden.
- The version shown in About & Credits is the installed build's real version name and code, so a tester reporting a bug can state exactly what they are running.

---

## 11. Downloading artifacts and testing the APK on the phone

### 11.1 Downloading from GitHub on the phone

1. Open the GitHub app or browser, open the `tactileband` repository, and go to **Actions**.
2. Open the latest successful **CI** run for a debug build, or the **Release** run for a signed build. The run summary states the version and commit; check they match what the agent reported.
3. In the run's **Artifacts** section, download the artifact. GitHub delivers artifacts as a ZIP file, even when they contain a single APK.
4. Unzip the download with the phone's file manager, and find the APK file inside. Artifact and file names include the app name, version, and build type, for example a debug name containing `debug` and a release name containing the version, so the founder can tell builds apart by ear.
5. Keep the ZIP or APK until testing is finished and reported. Debug artifacts expire after the retention period in Section 7; a needed build can always be rebuilt from its commit, but an untested build should not be allowed to expire untested.

### 11.2 Installing and first checks

1. Tap the APK and allow installation from the file manager or browser when Android asks. This "install unknown apps" permission is granted only to the app used for installing, and only because direct APK testing is part of this project's workflow. Play Protect may warn about an app it has not seen; the founder installs only APKs downloaded from the project's own GitHub Actions runs, verified by version and, for release builds, by the checksum where practical.
2. If installation fails with a signature or downgrade error, the usual cause is a debug build installed over a release build, or the reverse, or an older version code over a newer one. The fix is to uninstall the existing TactileBand first, accepting that local settings are cleared, then install the new build. Testers are warned about this in the release notes whenever it applies.
3. Fresh-install test: onboarding appears once, is skippable, and is fully usable with TalkBack and with Jieshuo. Upgrade test: install the new build over the previous release build and confirm settings and per-instrument setup survive.
4. Aeroplane-mode test: turn aeroplane mode on, restart the app, and play every instrument. Everything must work, because v1 has no `INTERNET` permission and no backend.
5. Screen-reader test: complete Home, drawer, Settings, Keyboard Check, Key Guide, About & Credits, Setup, Start Playing, Play Mode, and Exit with TalkBack, then repeat the core flow with Jieshuo. Confirm the exact Start Playing and Exit TTS wording, zero auto-TTS while playing, and that the app never force-toggles the screen reader.
6. Keyboard test: connect the external QWERTY keyboard by Bluetooth or USB-OTG, confirm the Home status line tells the truth, play the home row on each instrument, switch instruments with Enter then 1 to 4, test arrows, Space expression, Alt info keys, Backspace once for panic and twice for exit, and confirm forbidden keys do nothing musical.
7. Touch test: repeat playing by touch alone, including Stop and Exit, with large font scaling enabled.
8. Report results in plain English against the version name and code: what was tried, what worked, what failed, and the exact steps for any failure. Accessibility failures block release, however good the build looks.

---

## 12. Google Play Console checklist

Pay the one-time $25 developer registration only when the Section 11 tests pass on a signed release build. Before paying, confirm current Play policy in Play Console help, because requirements change.

- [ ] Personal developer account (Section 1.2 default) in the founder's real name, with identity verification completed by the founder personally. No borrowed identity, ever.
- [ ] Developer name, contact email, and country (Pakistan) set truthfully. The public contact email is one the founder actually reads.
- [ ] Two-step verification on the Google account; recovery options current.
- [ ] Create the app: name **TactileBand**, default language English, app (not game), **free**. A free app can never later be changed to paid on the same listing, which matches the locked model.
- [ ] Accept Play App Signing; upload the signed AAB from the release workflow; confirm package `com.tactileband.app`, version name, and version code.
- [ ] Complete every declaration honestly: ads (none), app access (no login or special access needed; all features available without credentials), content rating questionnaire (music instrument; no violence, sexual content, gambling, or user-generated content), target audience (general audience; not directed at children unless the founder deliberately chooses otherwise and accepts the extra policy duties), news app (no), data safety (Section 13), privacy policy URL (Section 13), and government or financial features (none).
- [ ] Note the testing requirement that applies to new personal accounts at registration time, which has included a closed-testing period with a minimum number of opted-in testers before production access. Plan community testers early; do not buy testers or fake engagement, which violates Play policy.
- [ ] Store listing, graphics, screenshots, and release notes complete (Section 14); internal testing first (Section 15).

No payments profile is needed to publish a free app with no in-app purchases. If Play Console requests tax or payment information for the developer account itself, the founder completes it truthfully or pauses and seeks advice; no agent ever receives banking, tax, or identity documents.

## 13. Privacy declaration, data safety, and accessibility metadata

**Privacy policy.** Even an app that collects nothing needs a privacy policy URL on Play. Default hosting is Section 1.2. The policy states in plain English: TactileBand collects no personal data; has no accounts, ads, analytics, or backend; requests no `INTERNET` permission in v1; stores only preferences such as instrument, root note, octave, volume, and accessibility options locally on the device with DataStore; and uninstalling removes that local data. It names a contact email for privacy questions and a last-updated date. Any future change to data behaviour updates the policy, the app, and this document together, before release.

**Data safety form.** Declare: no data collected, no data shared, no data types collected or shared, no account creation, and therefore no account-deletion flow. Local preferences that never leave the device are not collected data. If a future feature ever changes this, the form, policy, and locked decisions are revisited first; the form is never filled in aspirationally.

**Accessibility metadata and claims.** Play listing accessibility statements must be truthful and tested: designed for TalkBack and Jieshuo outside Play Mode; playable by external QWERTY keyboard and by touch; no speech over playing except on-demand Alt info keys and the exact Start/Exit prompts; large touch targets and font-scaling support. Never claim a certification, award, or screen-reader endorsement the project does not hold. Where Play Console offers accessibility or feature fields, answer from the latest device test evidence, not from intention.

## 14. Store listing in English, screenshots, and alt text

**Title:** TactileBand

**Short description (68 characters):** Free blind-first harmonium, tabla, piano, guitar. Keyboard or touch.

**Full description, default text for founder approval:**

> TactileBand is a free, blind-first music instrument app for Android. Play harmonium, tabla, piano, and guitar in one app, by touch or with an external QWERTY keyboard using the home row: A S D F and J K L semicolon.
>
> Made first for blind and low-vision musicians. Navigation works with TalkBack and Jieshuo. In Play Mode, keys play music immediately, with no speech over your playing. Ask for information only when you want it, with Alt info keys. Exit Play Mode with Backspace twice, and the app tells you to turn your screen reader back on. TactileBand never turns your screen reader on or off for you.
>
> Free forever. No ads. No accounts. No in-app purchases. No internet needed: everything works offline. Your settings stay on your phone.
>
> Instruments: 1 Harmonium, with Sa Re Ga Ma on the home row. 2 Tabla, with bols under both hands and a left-handed option. 3 Piano, on the same home-row positions. 4 Guitar, with chords and strumming.
>
> An external keyboard gives the best playing experience. Touch playing is always available if you do not have one.

**Graphics and screenshots.** Provide the Play-required app icon and feature graphic, plus phone screenshots showing, in order: Home with the numbered instrument list, Harmonium Setup, Harmonium Play Mode, Tabla Play Mode, Keyboard Check, and Key Guide. Screenshots show the real app, real labels, and no fake claims, prices, or awards. Because Play screenshots are images, the same screenshots kept in the repository carry written alt text, and no essential information exists only inside an image:

| Screenshot | Alt text for repository and web use |
|---|---|
| Home | TactileBand Home screen. Status line below the top bar, then a numbered list: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar. Menu button at the top-right. |
| Harmonium Setup | Harmonium Setup screen with root note, octave, and volume controls, and a large Start Playing button. |
| Harmonium Play Mode | Harmonium Play Mode with large touch keys labelled Sa, Re, Ga, Ma, Pa, Dha, Ni, and upper Sa, plus Exit and Stop buttons. |
| Tabla Play Mode | Tabla Play Mode with large labelled pads for bols including Ge, Ke, Na, Tin, and Tun, plus Exit and Stop buttons. |
| Keyboard Check | Keyboard Check screen confirming which physical keys were detected, including the home-row keys. |
| Key Guide | Key Guide screen listing keyboard keys and what each key does, in readable text headings. |

## 15. Release tracks, staged rollout, and rollback

Use Play tracks in order. **Internal testing** first: founder and trusted testers, fast availability, install from Play to prove the store path. **Closed testing** next: invited blind and low-vision musicians, including the tester count and duration Play requires for new personal accounts. **Open testing** only if the founder wants public pre-release feedback. **Production** last, with a staged rollout percentage increased gradually while watching for crash, accessibility, and key-map reports. Each track uses a higher version code than the last upload; the same AAB is promoted between tracks only when Play allows it and nothing changed.

**Rollback truth:** Play cannot roll users back to a lower version code. Rollback therefore means: halt the staged rollout immediately, keep the previous known-good direct APK available for direct-sharing users, fix the problem, and publish a fixed build with a higher version code as fast as testing safely allows. Release notes for the fix say plainly what broke and what changed. A broken accessibility flow, wrong key map, stuck sound, or speech over playing is treated as release-blocking and justifies halting rollout on a single credible report while it is investigated.

## 16. Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| CI fails at lint or format check | Style rule broken | Read the named file and rule in the run summary; fix the code, never disable the rule to pass. |
| Unit test fails after a key-map change | Map, guide data, and test disagree | Treat the test as the alarm it is. Restore the locked map, or get founder approval and update map, guide, onboarding, tests, and release notes together. |
| Debug APK artifact missing | Build step failed, or artifact path changed | Open the failed step first. If the build passed, check the artifact path against the actual output folder and fix the workflow in its own pull request. |
| Artifact download is a ZIP, not an APK | Normal GitHub behaviour | Unzip in the phone file manager and install the APK inside (Section 11). |
| Install blocked or Play Protect warning | Installing outside Play | Install only from the project's own Actions run; allow installs for that file manager or browser only. |
| Install fails with signature conflict | Debug build over release build, or reverse | Uninstall TactileBand, then install the new build. Warn testers that local settings clear. |
| Install fails as a downgrade | Older version code than installed | Install a build with a higher version code, or uninstall first. Never reuse a version code. |
| Release workflow cannot find secrets | Secrets missing, misnamed, or in the wrong environment | Founder checks the four locked names in Section 9.4 and the `release` environment. Agents never receive the values. |
| Release signing fails | Wrong password, alias, or corrupted base64 secret | Founder re-enters the affected secret from the offline backup. If the keystore itself is lost, follow Section 9.1 and 9.3: Play upload-key reset for store builds, honest reinstall notice for direct-APK users. |
| Tag, version, and changelog disagree | Release steps done out of order | Stop. Align version name, version code, changelog, and tag on `main`, then tag again with a new version. Never move a published tag. |
| Play rejects the AAB for target API level | Play raised its requirement | Raise target SDK deliberately, retest the core flows on a device, record the decision, and upload with a higher version code. |
| Play rejects data safety or privacy answers | Declaration does not match the app | Correct the declaration to the truth in Section 13. If the app changed, fix the app or the locked decision first; never declare what is merely intended. |
| App plays but speech interrupts music | Auto-TTS defect | Release-blocking. Halt rollout, fix against the TTS policy in `CLAUDE.md`, add a regression test, and ship a higher version code. |
| Keyboard keys move focus instead of playing | Screen reader still active, or Play Mode not entered | Follow the Start Playing prompt and suspend the screen reader by the user's own method, or use Keyboard Check to see which keys arrive. The app must never force-toggle the screen reader. |
| Sound is delayed | Bluetooth keyboard or Bluetooth audio latency | Test with the phone speaker or wired headphones and, where available, a USB-OTG keyboard. State the hardware limit honestly in the Key Guide and release notes. |

---

*End of document. TactileBand builds in the cloud, installs from a phone, plays fully offline, and stays free: four instruments, one keyboard, no barriers.*
