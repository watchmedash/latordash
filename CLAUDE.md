# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Dashlator: an offline Android translator (English, Hindi, Arabic, Urdu, Tagalog) in
Kotlin + Jetpack Compose, implemented from a Claude Design canvas.

It now builds and runs. `assembleDebug`, `assembleRelease` and an install on an
API 37 emulator are all clean, and every screen has been seen rendering on a device.
The first compile turned up exactly one class of error, worth knowing about because
the pattern recurs: a `var x by mutableStateOf(...)` with a `private set` generates
`setX`, so a public mutator named `setX` is a JVM signature clash. The store's
mutators are `selectCategory` / `selectRate` / `updateToggles` for that reason.

## Commands

```bash
./gradlew assembleDebug          # build          (Windows: gradlew.bat)
./gradlew installDebug           # build + install on a connected device
./gradlew compileDebugKotlin     # fastest check after edits
```

Requires JDK 17+ and the Android SDK (`compileSdk 35`). Set `ANDROID_HOME` or create
`local.properties` with `sdk.dir=...` — it is gitignored and must be made locally.

```bash
./gradlew test                   # 47 JVM unit tests over the store and the corpus
```

There is **no CI**, but there are tests: `app/src/test` covers every transition in
`DashlatorStore` and the shape of the corpus, on the JVM, with no device and no
Robolectric. Run them after touching either. They are deliberately not UI tests —
anything visual is still verified against the design by running the app, which is worth
doing, since the empty states, reader mode and the scan states are all a couple of taps
apart.

One Gradle module, `:app` (`app.dashlator`, `minSdk 24`/`targetSdk 35`). Versions are
pinned in `gradle/libs.versions.toml` — a new dependency means an entry there plus an
`alias(...)`/`libs.` reference, never a hardcoded coordinate. Gradle 8.14.3 (wrapper),
AGP 8.7.2, Kotlin 2.0.21, Compose BOM 2024.10.01. `release` has `isMinifyEnabled` and
`isShrinkResources` on with essentially empty app rules, so R8 problems will only ever
show up in `assembleRelease`, not in the debug build you normally run.

## The design is the spec

`project/Dashlator.dc.html` is the source of truth for every screen — it is a working
prototype, not a mockup. Before changing anything visual, read the relevant section of
that file: it carries exact px values, colors and copy, and its `<script type="text/x-dc">`
block holds the original state logic that `DashlatorStore.kt` mirrors field for field.

- `project/_ds/*/readme.md` and `styles.css` — the Industry design system's own rules.
- `chats/chat1.md` — the design conversation, including why Urdu replaced Nepali
  (Google's offline TTS ships an Urdu voice and none for Nepali).
- `README.md` — the human-facing version of this file: per-screen table, and the
  reasoning behind each decision that departs from the canvas.
- `docs/translation-engine.md` — whether to bundle a real translation model instead of
  translating by lookup, with the results of two experiments that answered it. Read it
  before proposing ML Kit (cannot be bundled), NLLB (its licence forbids this use case
  by name) or OPUS-MT (it inverts the wage complaint into a confession in Urdu). The
  models worth using are Mozilla's. `docs/mt-eval.py` re-runs the quality experiment
  against the shipping corpus. Checked August 2026.
- `HANDOFF.md` — the Claude Design bundle's own instructions; it describes `project/`,
  not this app, and its "read the canvas in full first" advice still applies.
- The canvas's left column lists Assumptions and its right column lists **Next steps**.
  All five are now built: the RTL/mixed-direction editing pass, reader mode, the three
  empty and error states, the pivot warning, and the real corpus. Anything further is
  new scope, not the design's backlog.

CSS px in the canvas maps to dp/sp 1:1.

## Architecture

`DashlatorStore.kt` holds **all** state and every transition; screens are declarative
functions of it. State lives in the composition (`remember`), not a `ViewModel` — nothing
but the first-run flag is persisted, and `MainActivity` handles its own config changes.
State is lost on process death, by design.

`DashlatorApp.kt` is the shell: status row, current screen, tab bar. Critically, the
**overlays are drawn over the shell, not routed to** — the voice sheet, language sheet,
camera scan, reader mode and onboarding stack on top in that z-order, matching the
canvas. Camera, Reader and Onboarding are `Screen` values that render nothing in the
content slot and paint full-bleed instead.

The shell also owns the one `speak` lambda every screen is handed, and it is not a
plain call: `Speaker.speak` returns a `SpeakOutcome`, the lambda hands it to
`store.reportSpeech`, and screens render `store.speechNotice`. That is how a missing
voice becomes visible instead of being a button that does nothing. A successful
utterance clears the notice, and so does any navigation or change of pair.

`ui/Primitives.kt` is the layer everything else is built from: `DashSurface` (the one
framed object), `DashText`, registration marks, the focus ring, and `strokeIcon`.

`ui/components/Notices.kt` is the shape every empty and error state takes: a hairline
`NoticeStrip` with an uppercase headline, one sentence, and at most one action. There
are no toasts and no snackbars — the system has no elevated surfaces, and none of these
states is transient enough to slide away on its own. `NoticeTone.Dark` is the same strip
reversed out for the camera's deep field.

## Design system rules

These are not stylistic preferences — breaking them makes the app stop looking like the
design.

- **Never add `androidx.compose.material3` or `material`.** Industry is a wireframe: no
  ripples, no elevation, no rounded corners, no filled surfaces except the one solid
  accent button. Everything is built on `compose.foundation`.
- **Build interactive things with `DashSurface`**, not raw `Box` + `clickable`. It carries
  the themed hover/pressed tints, the accent `:focus-visible` ring, semantics for
  icon-only buttons, and registration marks.
- **Take every color from `ui/Tokens.kt` and every text style from `ui/Type.kt`.** No raw
  hex, no ad-hoc `TextStyle`. Muted tones are ink at an alpha — that *is* the palette,
  there is no grey ramp.
- **Registration marks paint ~6dp outside the layout bounds.** A marked element needs that
  much clearance from any clipping ancestor (`verticalScroll` clips).
- **Icons come from `ui/DashIcons.kt`**, transcribed from the canvas's SVG path data via
  `strokeIcon`. SVG `<circle>`/`<rect>` are rewritten as arc/line paths. Butt caps and
  mitre joins are deliberate — that is what the prototype renders.
- **RTL is a text-style property, not a layout flip.** Use `textDirection(language.rtl)`
  so Arabic and Urdu read right-to-left inside chrome that stays put. The one exception
  is the editable input plate, which uses `editorDirection(rtl)`
  (`ContentOrRtl`/`ContentOrLtr`): typing is mixed — a Latin site name or a number typed
  into an Arabic field keeps its own punctuation on its own end — while an empty Arabic
  field still opens at the right edge. Romanization is Latin whatever it sits under, so
  it is pinned `TextDirection.Ltr` explicitly rather than left to inherit.
- Uppercase in the design is `text-transform`, so call `.uppercase()` at the call site;
  the strings themselves stay sentence case.
- Two controls are **not** in the canvas, because a forty-phrase corpus needs them: the
  phrasebook's search field and the Translate screen's "All 40 in Phrasebook" link. Both
  are built from existing parts — the input plate's field at a smaller size, and the
  plate's own inline text button — rather than introducing a new kind of object.

## The offline invariant

The manifest declares **no permissions** and uses `tools:node="remove"` on `INTERNET` and
`ACCESS_NETWORK_STATE` so the merger cannot reintroduce them. The Packs and Settings
screens state this as product copy ("There is nothing to switch off"). Do not add a
network permission or a dependency that needs one. `CAMERA` and `RECORD_AUDIO` are
commented out, to be uncommented alongside the real sensors. The manifest's one
`<queries>` entry (`TTS_SERVICE`) is not a permission and must stay — without it package
visibility hides the engine from `TextToSpeech` on API 30+ and every Speak button dies
silently.

Known copy drift: the onboarding text still says the app "requests no permissions except
microphone and camera", which is true of the product but ahead of this build.

## Prototype seams

Real: Android `TextToSpeech` behind every Speak/Play/Replay, real per-language voice
status on the Packs screen, real clock and battery in the status row.

Prototype, each behind an accessor so the UI does not change when it is replaced:

| What | Where | Replace with |
| --- | --- | --- |
| Fixed 40-phrase corpus | `data/Corpus.kt` | An on-device `Translator`, for text outside it |
| Canned scan strings | `Corpus.scanHelmet` / `scanReport` | CameraX + ML Kit text recognition |
| Scripted turns, voice sheet | `Corpus.conversationQueue`, `Sheets.kt` | `SpeechRecognizer` |
| Alternating scan results | `DashlatorStore.settleScan` | ML Kit's real empty result |

Free text that matches no phrase produces no output, and the output plate says so. That
is intended, not a bug: this build translates by lookup, and the honest failure is
better than a fabricated line. Matching is "contains", not "starts with", so a word from
the middle of a phrase finds it.

The corpus itself is no longer a placeholder — see the header of `data/Corpus.kt`, which
is explicit about what is sourced (which phrases, and why those) and what is not (the
translations, which are authored here and want native review before anyone relies on
them in a hospital). Nothing references a phrase by raw index: `Corpus.indexOfEnglish`
looks them up by their English line, so reordering the corpus cannot silently repoint
the seeded history or the quick phrases.

Two more things are real rather than prototype, and both are device properties the
canvas could not have: `recognitionAvailable()` asks the platform for an **on-device**
recogniser specifically (an app with no INTERNET permission cannot use a cloud one), and
the voice sheet swaps to its empty state when there is none. `SpeakOutcome` reports why
an utterance made no sound.

The scan alternates deliberately: entering the camera finds the canvas's site signs, the
next scan comes back empty, and so on. With no sensor that is the only way to reach the
empty state, and it exercises the branch ML Kit's empty result will land in. Both scan
states offer "Scan again" — an empty state whose only exit is the state you cannot get
back to is a dead end.

## Non-obvious things that will bite

- The **system status bar is hidden** (`MainActivity`) so the app can draw the designed
  status row with the offline chip inside it. That is why `StatusRow` exists and why the
  shell uses `displayCutoutPadding()` and `imePadding()` rather than `statusBarsPadding()`.
- Drawing edge-to-edge means **the keyboard does not resize the window** — content lift
  comes from `imePadding()` on the shell column.
- In `DashSurface`, `this.contentDescription = label` inside `semantics {}` needs the
  explicit `this.`; the same-named function parameter shadows the property otherwise.
- `BasicTextField`'s `decorationBox` must wrap placeholder and `inner()` in a single
  layout node.
- Draw modifiers see the node size *after* layout modifiers to their right, which is how
  `topRule`/`bottomRule`/`background` cover padded regions correctly. Order matters.
- Two Settings switches are intentionally different: "Large output text" is wired to the
  output plate's type size (the canvas declares it but never wires it); "Detect spoken
  language" holds a preference nothing reads yet, and its note says so rather than
  implying it works.
- **Overlays hide the shell from accessibility, not just from view.** A full-bleed
  overlay covers the status row and tab bar visually, but they stay in the traversal
  order unless something removes them, so a screen reader lands on "Packs" while the
  camera is up. `DashlatorApp` clears the shell's semantics whenever any overlay is up.
