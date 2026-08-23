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
| Phrasebook | `ui/screens/PhrasebookScreen.kt` | 40 phrases, search across every script, category filter, starring |
| Language packs | `ui/screens/PacksScreen.kt` | Bundled sizes, real per-language voice status |
| History | `ui/screens/HistoryScreen.kt` | Session log, tap to reopen |
| Settings | `ui/screens/SettingsScreen.kt` | Reading switches, speech rate, offline lock |
| Camera scan | `ui/screens/CameraScanScreen.kt` | Deep-field overlay, three scan states |
| Reader mode | `ui/screens/ReaderScreen.kt` | "Hold it up" — the translation at arm's length |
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

- **Translation is lookup, not a model.** Forty phrases in five languages, and
  free text that matches none of them produces no output — the plate says that
  rather than inventing a line. Anything beyond the corpus needs an on-device
  translator, and no such model can be bundled without a download.
- The **camera scan**: canned site-sign strings, no camera opened, no permission
  declared. What a scan finds alternates — signs, then nothing, then signs —
  which is the only way to reach the empty state without a sensor.
- The **voice sheet** and the **conversation queue**: the meter animates and the
  scripted turns advance, but no `SpeechRecognizer` is started.

Each of these sits behind an accessor, so an ML Kit on-device `Translator`,
CameraX + ML Kit text recognition, and a real recogniser can each drop in
without the UI changing.

## The corpus

Forty phrases across Basics, Health, Work, Papers, Market and Home, each in all
five languages with romanization for the three non-Latin scripts.

**Which phrases** is sourced. Basics, Health and Papers follow the coverage of
the [Refugee Phrasebook](https://refugeephrasebook.de) (CC0) — basics and
orientation, medical, juridical. Work and Papers follow what the
[ILO](https://www.ilo.org/ilo-helpdesk-questions-and-answers-business-and-labour-migration)
documents as what actually goes wrong for migrant workers: unpaid and delayed
wages, hours beyond contract, passport confiscation, recruitment fees charged to
the worker. That is why "I have not been paid for three months" sits next to
"Thank you", and why "The door is locked from the outside" is in there at all.

**Review status is per language, and it is the thing to check before trusting a
line.** Tagalog was reviewed by a Tagalog speaker in August 2026 and confirmed as
written. Hindi, Arabic and Urdu have had a self-review pass but **no native
reviewer** — careful, not certified.

That pass found one thing worth repeating here. Hindi and Urdu inflect the verb
for the speaker's gender, and every first-person line had been written in the
masculine — so a woman holding the phone up was made to speak as a man. Given how
many of the people this app is for are women in domestic work, that was a real
defect, and it is fixed: those lines now use constructions that do not inflect
for the speaker. It also found that unvocalised Arabic أصبت can be read as either
"I was injured" or "you were right", which is not a thing to leave on a screen
held up to a stranger.

What a self-review cannot catch is what sounds stilted, regionally odd or subtly
rude. That still needs a native reader per language, and the romanizations do
too. `docs/review-tl.md` is the form the Tagalog review took — copy it per
language.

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

**Since built**, from the canvas's own "Next steps":

- **Mixed-direction editing.** The input plate resolves direction from what is
  actually typed rather than from the language, so a Latin run inside an Arabic
  line keeps its punctuation on its own end, while an empty Arabic field still
  opens at the right edge. Romanization is pinned left-to-right wherever it sits.
- **Reader mode.** The corner-bracket button on the output plate, and "Freeze &
  hold up" on a scan, put the translation on a page of its own at 26–62sp, sized
  by length, with the screen kept awake while it is held out.
- **Empty and error states.** A missing voice, a missing engine, nothing to read
  and a device that cannot listen each say so in the same hairline strip, and each
  ends somewhere the person can still go — the written line, the romanization, or
  the Packs screen. The voice sheet asks the platform for an *on-device* recognizer
  specifically, since an app with no network permission could not reach a cloud one.
  A scan that finds nothing says that too, and offers another look.
- **Pivot warning.** Any pair with English on neither side is translated twice, and
  says so above the output and above a conversation: Urdu → English → Tagalog, with
  what that costs.

- **The corpus** (above): forty sourced phrases, searchable across every script
  and romanization at once, with the Translate screen keeping a short list of
  eight — starred phrases first — and pointing at the rest.

**What is left is not code.** Native review of the five languages, a real
on-device translator for text outside the corpus, and the camera and microphone
behind the two commented-out permissions.

## Building

Requires the Android SDK (`compileSdk 35`) and JDK 17+. Point `ANDROID_HOME` at
it or add a `local.properties` with `sdk.dir=...`, then:

```
./gradlew assembleDebug
./gradlew installDebug
```

Gradle 8.14.3 via the wrapper, AGP 8.7.2, Kotlin 2.0.21, Compose BOM 2024.10.01,
`minSdk 24`.

```
./gradlew test          # 47 unit tests, JVM, no device needed
```

Builds clean, debug and release, and runs: 47 passing tests, and every screen and
every state seen rendering on an API 37 emulator.

## Layout

```
app/src/main/java/app/dashlator/
├── MainActivity.kt          window setup, first-run flag
├── DashlatorApp.kt          shell: status row, screen, tab bar, overlays
├── DashlatorStore.kt        all state and transitions
├── data/Corpus.kt           languages, phrases, scripted turns
├── speech/Speaker.kt        platform TextToSpeech, and why it made no sound
├── speech/Recognition.kt    whether this device can listen at all
└── ui/
    ├── Tokens.kt            the Industry palette
    ├── Type.kt              Barlow / Barlow Condensed and the type scale
    ├── Primitives.kt        DashSurface, registration marks, focus ring, icons
    ├── DashIcons.kt         the icon set
    ├── components/          status row, tab bar, buttons, sheets, notices
    └── screens/             the nine screens

app/src/test/java/app/dashlator/
├── DashlatorStoreTest.kt    every transition: matching, pivots, scans, notices
└── data/CorpusTest.kt       the corpus cannot rot quietly
```
