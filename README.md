# Dashlator

An offline translator for English, हिन्दी, العربية, اردو and Tagalog — text, voice,
camera and two-way conversation, with **no network permission requested at any
point**.

Native Android: Kotlin + Jetpack Compose, built from the Claude Design canvas in
`project/Dashlator.dc.html` (design conversation in `chats/`, original handoff
note in `HANDOFF.md`).

```
./gradlew assembleDebug        # needs the Android SDK; see "Building" below
```

---

## What's here

| Screen | File | Notes |
| --- | --- | --- |
| Text translate | `ui/screens/TranslateScreen.kt` | Pair bar, input plate, output plate, quick phrases |
| Conversation | `ui/screens/ConversationScreen.kt` | Two-sided turns, original above translation |
| Phrasebook | `ui/screens/PhrasebookScreen.kt` | Category filter, starring |
| Language packs | `ui/screens/PacksScreen.kt` | Bundled sizes, real per-language voice status |
| History | `ui/screens/HistoryScreen.kt` | Session log, tap to reopen |
| Settings | `ui/screens/SettingsScreen.kt` | Reading switches, speech rate, offline lock |
| Camera scan | `ui/screens/CameraScanScreen.kt` | Deep-field overlay |
| Onboarding | `ui/screens/OnboardingScreen.kt` | First run, pick the two packs |
| Voice sheet, language sheet | `ui/components/Sheets.kt` | Overlays, not destinations |

State and every transition live in `DashlatorStore.kt`, mirroring the canvas
component field for field so behaviour can be diffed against the design.

## The design system

Industry: steel-blue (`#5980A6`) on a light technical ground (`#F2F2F3`), Barlow
Condensed over Barlow, square corners, hairline borders, and `+` registration
marks on framed objects.

Three deliberate consequences in the code:

- **No Material.** `androidx.compose.material3` is not a dependency. Cards are
  line drawings, the solid accent button is the one filled object, selection is
  marked with a rule rather than a pill, and there are no ripples — hover and
  pressed tints come from the accent ramp (`ui/Primitives.kt`). Keyboard focus
  is the system's own 2dp accent ring, never the platform default.
- **Registration marks are a modifier.** `Modifier.registrationMarks(color)`
  draws the `+` crosshairs half outside the border box, so a marked element
  needs ~6dp of clearance from any clipping ancestor.
- **Barlow is bundled** (`res/font/`, ~420 KB, from Google Fonts). The faces
  carry Latin only; Devanagari, Arabic and Urdu fall through to the platform's
  Noto fallbacks. Shipping three script families would add ~2 MB for glyphs the
  system already has.

Icons are transcribed from the canvas's own SVG path data into `ImageVector`s in
`ui/DashIcons.kt`, at SVG's default butt caps and mitre joins — what the
prototype actually renders.

## What is real and what is prototype

**Real.** Android `TextToSpeech`. Every Speak / Play / Replay button drives the
device's own engine, at the rate chosen in Settings. The Packs screen reports
what this device can actually say per language rather than the canvas's static
"Voice installed" — which is the whole reason Urdu replaced Nepali in the
design. Real clock and real battery level in the status row.

**Prototype**, exactly as the canvas has it:

- The **seven-phrase corpus** in `data/Corpus.kt`. Free text that isn't a prefix
  of one of the seven produces no output, and the plate says so.
- The **camera scan**: canned site-sign strings, no camera opened, no permission
  declared.
- The **voice sheet** and the **conversation queue**: the meter animates and the
  scripted turns advance, but no `SpeechRecognizer` is started.

Each of these sits behind an accessor, so an ML Kit on-device `Translator`,
CameraX + ML Kit text recognition, and a real recogniser can each drop in
without the UI changing.

## Decisions worth knowing about

**The status bar is hidden.** The design draws the offline chip *inside* the
status row, between the clock and the battery — which no app can do to the
system bar. So the system bar is hidden and the app draws that row itself with
real values. A swipe from the top still brings the system bar back transiently.
If you'd rather keep the system bar, drop the `hide(...)` call in
`MainActivity` and delete `StatusRow` from `DashlatorApp` — the offline chip
would then want a home elsewhere.

**No permissions are declared at all.** The manifest goes further than stating
the offline claim: it uses `tools:node="remove"` so the merger drops `INTERNET`
and `ACCESS_NETWORK_STATE` even if a future dependency tries to merge one in.
`CAMERA` and `RECORD_AUDIO` are commented out, to be uncommented together with
the real sensors. Note the onboarding copy still reads "requests no permissions
except microphone and camera" — true of the product, ahead of this build.

**Two canvas switches were resolved, not copied.** "Large output text" is
declared in the design's state but never wired to anything; it's wired here to
the output plate's type size, since a dead control is worse than a live one.
"Detect spoken language" stays inert — there is no recogniser for it to steer.

**State is in the composition, not a `ViewModel`.** Nothing except the
first-run flag is persisted: history is explicitly session-scoped, there is no
account, and the activity handles its own configuration changes. State is lost
on process death.

**Not yet built**, from the canvas's own "Next steps": an Arabic RTL keyboard
and mixed-direction editing pass; a large "hold it up" reader mode; empty and
error states for no TTS voice, no recogniser and an empty scan; Urdu↔Tagalog
pivot warning copy; and a real phrase corpus per audience, sourced rather than
invented. Tapping Play with no installed voice currently does nothing visible —
that is the "no TTS voice" empty state, and it is on that list.

## Building

Requires the Android SDK (`compileSdk 35`) and JDK 17+. Point `ANDROID_HOME` at
it or add a `local.properties` with `sdk.dir=...`, then:

```
./gradlew assembleDebug
./gradlew installDebug
```

Gradle 8.14.3 via the wrapper, AGP 8.7.2, Kotlin 2.0.21, Compose BOM 2024.10.01,
`minSdk 24`.

> This project was written in an environment without access to `dl.google.com`,
> so it has **never been compiled**. Expect to fix a stray import on first
> build.

## Layout

```
app/src/main/java/app/dashlator/
├── MainActivity.kt          window setup, first-run flag
├── DashlatorApp.kt          shell: status row, screen, tab bar, overlays
├── DashlatorStore.kt        all state and transitions
├── data/Corpus.kt           languages, phrases, scripted turns
├── speech/Speaker.kt        platform TextToSpeech
└── ui/
    ├── Tokens.kt            the Industry palette
    ├── Type.kt              Barlow / Barlow Condensed and the type scale
    ├── Primitives.kt        DashSurface, registration marks, focus ring, icons
    ├── DashIcons.kt         the icon set
    ├── components/          status row, tab bar, buttons, sheets
    └── screens/             the eight screens
```
