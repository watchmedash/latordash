# Dashlator

Offline Android translator for English, हिन्दी, العربية, اردو and Tagalog — text,
voice, camera, two-way conversation. **No network permission, at all.**

Kotlin + Compose, built from the Claude Design canvas in `project/Dashlator.dc.html`.

```
./gradlew assembleDebug     # needs Android SDK + JDK 17
./gradlew test              # 47 unit tests, no device needed
```

## What's real

- **Speech** — the device's own TTS. The Packs screen reports what this phone can
  actually say, per language.
- **40 phrases** in 5 languages with romanization. Translation is lookup, not a
  model: text matching nothing produces no output and says so.
- Real clock and battery in the status row.

## What's staged

- **Camera** — canned site-sign text, no camera opened. Scans alternate
  found/empty so both states are reachable.
- **Microphone** — the voice sheet plays a scripted exchange. The "this device
  has no recognizer" check is real.

Both sit behind accessors; replacing them changes no screen.

## Corpus

Phrase *selection* is sourced: [Refugee Phrasebook](https://refugeephrasebook.de)
(CC0) for basics/health/papers, and the
[ILO's](https://www.ilo.org/ilo-helpdesk-questions-and-answers-business-and-labour-migration)
documentation of what actually goes wrong for migrant workers — unpaid wages,
hours beyond contract, passport confiscation, recruitment fees. That is why "I
have not been paid for three months" sits next to "Thank you".

| Language | Review status |
| --- | --- |
| Tagalog | Reviewed by a speaker, Aug 2026 |
| Hindi, Arabic, Urdu | Self-reviewed only |

The self-review found one thing worth knowing: Hindi and Urdu inflect verbs for
the speaker's gender, and every line had been written masculine — so a woman
using the app spoke as a man. Those lines are neutral now. Keep new ones that way.

## Decisions

- **No Material library.** Industry is a wireframe: square corners, hairlines, no
  ripples. Everything is built on `compose.foundation`.
- **System status bar hidden** — the design puts the offline chip inside the
  status row, and no app can do that to the system bar.
- **No permissions declared.** `tools:node="remove"` on INTERNET and
  ACCESS_NETWORK_STATE, so a dependency cannot merge one back in.
- **State lives in the composition**, not a ViewModel. Nothing persists but the
  first-run flag; history is session-scoped by design.

## Not built

A real translator for text outside the corpus, the camera and microphone behind
the two commented-out permissions, and a signing key. See
`docs/translation-engine.md` for why bundling a model is harder than it looks.

## Layout

```
app/src/main/java/app/dashlator/
├── MainActivity.kt       window setup, first-run flag
├── DashlatorApp.kt       shell: status row, screen, tab bar, overlays
├── DashlatorStore.kt     all state and transitions
├── data/Corpus.kt        languages, phrases, scripted turns
├── speech/               TextToSpeech, and whether the device can listen
└── ui/                   tokens, type, primitives, icons, components, screens
app/src/test/             store + corpus tests
```
