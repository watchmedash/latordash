# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Dashlator: offline Android translator (English, Hindi, Arabic, Urdu, Tagalog),
Kotlin + Compose, built from a Claude Design canvas. Builds, runs, tested.

## Commands

```bash
./gradlew assembleDebug        # build          (Windows: gradlew.bat)
./gradlew installDebug         # build + install
./gradlew compileDebugKotlin   # fastest check after edits
./gradlew test                 # 47 JVM tests over store + corpus, no device
```

JDK 17+, Android SDK (`compileSdk 35`), `local.properties` with `sdk.dir=...`
(gitignored). One module `:app`, `app.dashlator`, minSdk 24. Versions pinned in
`gradle/libs.versions.toml` — new deps go there, never a hardcoded coordinate.
No CI. `release` runs R8, so shrinker problems only appear in `assembleRelease`.

**JVM signature clash to watch for:** `var x by mutableStateOf(...)` with
`private set` generates `setX`, so a public `setX(value)` beside it fails to
compile. That's why the store's mutators are `selectCategory` / `selectRate` /
`updateToggles`.

## The design is the spec

`project/Dashlator.dc.html` is a working prototype, not a mockup — exact px,
colors, copy, and a `<script type="text/x-dc">` block whose state
`DashlatorStore.kt` mirrors field for field. Read the relevant part before
changing anything visual. CSS px maps to dp/sp 1:1.

- `project/_ds/*/readme.md`, `styles.css` — the Industry design system's rules
- `chats/chat1.md` — design conversation (incl. why Urdu replaced Nepali: Google
  ships an offline Urdu voice, none for Nepali)
- `docs/translation-engine.md` — read before proposing a translation model. ML
  Kit can't be bundled; NLLB's licence forbids this use case by name; OPUS-MT
  inverts the Urdu wage complaint into a confession. The usable models are
  Mozilla's. `docs/mt-eval.py` re-runs the quality check.
- All five of the canvas's "Next steps" are built. Anything further is new scope.

## Architecture

`DashlatorStore.kt` holds all state and every transition; screens are functions
of it. State lives in the composition (`remember`), not a ViewModel — only the
first-run flag persists, and state is lost on process death by design.

`DashlatorApp.kt` is the shell: status row, screen, tab bar. **Overlays are drawn
over the shell, not routed to** — voice sheet, language sheet, camera, reader,
onboarding, in that z-order. Camera/Reader/Onboarding are `Screen` values that
render nothing in the content slot and paint full-bleed.

The shell owns the one `speak` lambda: `Speaker.speak` returns a `SpeakOutcome`,
the lambda passes it to `store.reportSpeech`, screens render
`store.speechNotice`. That's how a missing voice becomes visible rather than a
dead button. Success clears it, as does navigation or changing the pair.

`ui/Primitives.kt` is the base layer: `DashSurface` (the one framed object),
`DashText`, registration marks, focus ring, `strokeIcon`.

`ui/components/Notices.kt` is the shape of every empty/error state: hairline
strip, uppercase headline, one sentence, at most one action. No toasts — this
system has no elevated surfaces. `NoticeTone.Dark` is the camera's variant.

## Design system rules

Breaking these makes the app stop looking like the design.

- **Never add `androidx.compose.material3` or `material`.** No ripples, elevation,
  rounded corners, or filled surfaces except the one accent button.
- **Build interactive things with `DashSurface`**, not `Box` + `clickable` — it
  carries hover/pressed tints, the focus ring, and semantics.
- **Colors from `ui/Tokens.kt`, text styles from `ui/Type.kt`.** No raw hex, no
  ad-hoc `TextStyle`. Muted tones are ink at an alpha; there is no grey ramp.
- **Registration marks paint ~6dp outside layout bounds** — a marked element needs
  that clearance from any clipping ancestor (`verticalScroll` clips).
- **Icons come from `ui/DashIcons.kt`**, transcribed from the canvas's SVG paths.
  Butt caps and mitre joins are deliberate.
- **RTL is a text-style property, not a layout flip.** `textDirection(rtl)` for
  known-language text; `editorDirection(rtl)` for the input field, so Latin typed
  into an Arabic field keeps its punctuation on its own end. Romanization is
  pinned `Ltr` explicitly.
- **Uppercase is `text-transform`** — call `.uppercase()` at the call site.
- Two controls are not in the canvas because 40 phrases need them: the phrasebook
  search field and the "All 40 in Phrasebook" link. Both are built from existing
  parts.

## The offline invariant

No permissions declared. `tools:node="remove"` on INTERNET and
ACCESS_NETWORK_STATE so the merger can't reintroduce them. Packs and Settings say
so as product copy. Don't add a network permission or a dependency needing one.
CAMERA and RECORD_AUDIO are commented out, for when the real sensors land.

The manifest's one `<queries>` entry (`TTS_SERVICE`) is **not** a permission and
must stay — without it, package visibility hides the engine on API 30+ and every
Speak button dies silently.

## Prototype seams

Real: `TextToSpeech`, per-language voice status, `recognitionAvailable()` (asks
for an *on-device* recognizer — no INTERNET means a cloud one is unreachable),
clock, battery.

| Staged | Where | Replace with |
| --- | --- | --- |
| 40-phrase lookup | `data/Corpus.kt` | an on-device translator, for text outside it |
| Canned scan strings | `Corpus.scanHelmet` / `scanReport` | CameraX + ML Kit text recognition |
| Scripted turns, voice sheet | `Corpus.conversationQueue`, `Sheets.kt` | `SpeechRecognizer` |
| Alternating scan results | `DashlatorStore.settleScan` | ML Kit's real empty result |

Free text matching no phrase produces no output, and the plate says so — intended.
Matching is "contains", not "starts with".

Scans alternate found/empty deliberately: with no sensor that's the only way to
reach the empty state. Both states offer "Scan again"; an empty state whose only
exit is unreachable is a dead end.

## Corpus rules

Selection is sourced (Refugee Phrasebook, ILO); translations are authored here.
Tagalog is reviewed by a speaker; Hindi, Arabic and Urdu are self-reviewed only.

- **Keep new Hindi/Urdu phrases gender-neutral.** Those languages inflect the verb
  for the speaker, and writing in the masculine makes a woman speak as a man. Use
  `mujhe X karna hai`, not `main X karna chaahta hoon`. Lines where agreement
  falls on the object are already neutral.
- **Never reference a phrase by raw index.** `Corpus.indexOfEnglish` looks them up
  by English line, so reordering can't silently repoint history or quick phrases.

## Non-obvious things that will bite

- **System status bar is hidden** (`MainActivity`) so the app can draw the designed
  status row with the offline chip. Hence `StatusRow`, `displayCutoutPadding()`
  and `imePadding()` instead of `statusBarsPadding()`.
- Edge-to-edge means **the keyboard doesn't resize the window** — lift comes from
  `imePadding()` on the shell column.
- **Overlays clear the shell's semantics.** Covering it visually doesn't remove it
  from the traversal order, so a screen reader would land on "Packs" under the
  camera.
- In `DashSurface`, `this.contentDescription = label` needs the explicit `this.` —
  the same-named parameter shadows the property.
- `BasicTextField`'s `decorationBox` must wrap placeholder and `inner()` in one
  layout node.
- Draw modifiers see the node size *after* layout modifiers to their right — that's
  how `topRule`/`background` cover padded regions. Order matters.
- **Back is handled at one place and always enabled** (`DashlatorApp`). It unwinds
  overlay → pushed screen → tab → home, and at home opens the exit sheet rather
  than leaving: nothing here is persisted. Onboarding asks too, so it can't trap
  anyone. The exit sheet is drawn **last** in the Box, or onboarding covers it.
- **The launcher icon's foreground is paper on accent**, and Android 12+ draws that
  foreground on `windowSplashScreenBackground` — ignoring the icon's own
  background. `values-v31/themes.xml` sets that to the accent; without it the
  splash is a blank paper screen. Icon content also has to stay within ~radius 10
  of the 24-unit icon space centre, or the circular mask clips it (measured: marks
  at (4,4) came back as half a plus).
- Two Settings switches differ on purpose: "Large output text" is wired to the
  output plate's type size; "Detect spoken language" holds a preference nothing
  reads yet, and its note says so.
