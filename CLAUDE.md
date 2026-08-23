# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Dashlator: an offline Android translator (English, Hindi, Arabic, Urdu, Tagalog) in
Kotlin + Jetpack Compose, implemented from a Claude Design canvas.

**This project has never been compiled.** It was written in an environment with no
access to `dl.google.com`, so neither the Android SDK nor Google Maven was reachable
and it was verified by static analysis only. Treat the first successful
`./gradlew assembleDebug` as unfinished work, not a regression — a build error you
hit on a file you did not touch is probably pre-existing.

## Commands

```bash
./gradlew assembleDebug          # build
./gradlew installDebug           # build + install on a connected device
./gradlew compileDebugKotlin     # fastest check after edits
```

Requires JDK 17+ and the Android SDK (`compileSdk 35`). Set `ANDROID_HOME` or create
`local.properties` with `sdk.dir=...` — it is gitignored and must be made locally.

There are **no tests and no CI**. The build is the only automated verification. Behaviour
is verified against the design (below), by running the app.

## The design is the spec

`project/Dashlator.dc.html` is the source of truth for every screen — it is a working
prototype, not a mockup. Before changing anything visual, read the relevant section of
that file: it carries exact px values, colors and copy, and its `<script type="text/x-dc">`
block holds the original state logic that `DashlatorStore.kt` mirrors field for field.

- `project/_ds/*/readme.md` and `styles.css` — the Industry design system's own rules.
- `chats/chat1.md` — the design conversation, including why Urdu replaced Nepali
  (Google's offline TTS ships an Urdu voice and none for Nepali).
- The canvas's left column lists Assumptions and its right column lists **Next steps** —
  that list is the work queue for what is deliberately unbuilt.

CSS px in the canvas maps to dp/sp 1:1.

## Architecture

`DashlatorStore.kt` holds **all** state and every transition; screens are declarative
functions of it. State lives in the composition (`remember`), not a `ViewModel` — nothing
but the first-run flag is persisted, and `MainActivity` handles its own config changes.
State is lost on process death, by design.

`DashlatorApp.kt` is the shell: status row, current screen, tab bar. Critically, the four
**overlays are drawn over the shell, not routed to** — the voice sheet, language sheet,
camera scan and onboarding stack on top in that z-order, matching the canvas. Camera and
Onboarding are `Screen` values that render nothing in the content slot and paint
full-bleed instead.

`ui/Primitives.kt` is the layer everything else is built from: `DashSurface` (the one
framed object), `DashText`, registration marks, the focus ring, and `strokeIcon`.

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
  so Arabic and Urdu read right-to-left inside chrome that stays put.
- Uppercase in the design is `text-transform`, so call `.uppercase()` at the call site;
  the strings themselves stay sentence case.

## The offline invariant

The manifest declares **no permissions** and uses `tools:node="remove"` on `INTERNET` and
`ACCESS_NETWORK_STATE` so the merger cannot reintroduce them. The Packs and Settings
screens state this as product copy ("There is nothing to switch off"). Do not add a
network permission or a dependency that needs one. `CAMERA` and `RECORD_AUDIO` are
commented out, to be uncommented alongside the real sensors.

## Prototype seams

Real: Android `TextToSpeech` behind every Speak/Play/Replay, real per-language voice
status on the Packs screen, real clock and battery in the status row.

Prototype, each behind an accessor so the UI does not change when it is replaced:

| What | Where | Replace with |
| --- | --- | --- |
| Seven-phrase corpus | `data/Corpus.kt` | ML Kit on-device `Translator` + a sourced corpus |
| Canned scan strings | `Corpus.scanHelmet` / `scanReport` | CameraX + ML Kit text recognition |
| Scripted turns, voice sheet | `Corpus.conversationQueue`, `Sheets.kt` | `SpeechRecognizer` |

Free text that is not a prefix of one of the seven phrases produces no output, and the
output plate says so. That is intended, not a bug.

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
  language" is inert until a recogniser exists.
