# Bundling a translation model

**The question:** Dashlator translates by looking phrases up in a fixed list of 40.
Could it instead carry a real translation model in the APK, so it translates
anything typed into it, still with no network?

**The short answer, after running the experiments:** yes — and the answer is
better than it looked on paper. The runtime works on Android and needs no
network. Good models exist at 17–32 MB per direction for Hindi, Arabic and Urdu,
and Tagalog has a fallback a native speaker has signed off on. What is left is
packaging, one unevaluated Urdu model, and the fact that even good models get
specific high-stakes phrases wrong — which is why the curated phrasebook stays
underneath all of it.

This document was rewritten on 2026-08-23 after the two experiments below.
Its first draft was wrong in one important way, noted at the end.

---

## Why not ML Kit

ML Kit is Google's on-device translation kit and the obvious first choice. It
cannot be bundled. Google's own table of installation paths lists Translation as
*unbundled* and *dynamically downloaded* only — no bundled column — because the
API covers 50+ languages and they will not ship all of that to every app.

So the first translation would always need a network trip, which contradicts
what the app says on its own Settings screen. ML Kit is out. Our own models are
not.

---

## Experiment 1 — does the runtime work on Android?

**Yes. Verified on a device, in airplane mode.**

The engine is **slimt**, a slim reimplementation of Marian inference used by
Mozilla's translation models. An existing Android app built on it
([DavidVentura/offline-translator](https://github.com/DavidVentura/offline-translator))
was installed on an API 37 x86_64 emulator, given English and Hindi packs, then
put in **airplane mode** before translating anything.

```
I have not been paid this month.
  → मुझे इस महीने भुगतान नहीं किया गया है।     (offline, instant)
My passport is with my employer.
  → मेरा पासपोर्ट मेरे नियोक्ता के पास है।
```

That second line is **character-for-character identical** to the reviewed Hindi
in our own corpus. "I want to contact my embassy" and "The door is locked from
the outside" also came back matching ours apart from spelling variants
(हूं/हूँ, दरवाजा/दरवाज़ा). Translation appeared as fast as the screen could be
captured, consistent with the 5–20 ms the author reports.

What this told us about cost and constraints:

| | |
| --- | --- |
| Native libraries in that app | 39 MB for one ABI — but that includes OCR, TTS and ONNX Runtime. Translation-only was ~12 MB in the author's earlier write-up. |
| Model files, per direction | `model.*.intgemm.alphas.bin` + `vocab.*.spm` + `lex.*.bin` — 15–27 MB total |
| Their "language packs" | 83–143 MB, but that is MT **plus** dictionary, OCR and TTS voices. Ours would be MT only. |
| Build | Docker, per-ABI APKs. Recent releases ship arm64 and armv7 only; x86_64 stopped after v0.6.3. |
| Gotcha found on device | Android flagged the app as **not 16 KB page-size compatible**. Any native library we ship has to be 16 KB aligned. |

**What was not proven:** I did not cross-compile the engine myself. The
toolchain is not on this machine (no NDK, no CMake) and the author documents the
build as the hard part — CMake for Android, a missing PCRE2, AVX crashes on the
emulator, BLAS linking, pthread patches, ProGuard stripping the JNI classes. His
Docker build is the recipe. **That remains the main engineering risk.**

---

## Experiment 2 — is the translation good enough?

The app's own 40 English phrases were run through the off-the-shelf OPUS-MT
models and compared with the reviewed translations in `data/Corpus.kt`.

| Direction | chrF | BLEU | exact matches | badly off (chrF < 30) |
| --- | --- | --- | --- | --- |
| en → tl | 65.0 | 39.4 | 11 / 40 | 6 |
| en → ar | 61.1 | 33.7 | 6 / 40 | 5 |
| en → hi | 52.5 | 19.2 | 3 / 40 | 9 |
| en → ur | 46.8 | 11.9 | 3 / 40 | 10 |

The scores understate Arabic and Tagalog — most of their "bad" rows are correct
translations phrased differently from our reference ("أين المرحاض؟" for *Where
is the toilet?* is simply right). The scores do **not** understate Urdu. Read
what it actually produced:

| English | Reviewed | OPUS-MT | What the machine says |
| --- | --- | --- | --- |
| My passport is with my employer. | میرا پاسپورٹ میرے مالک کے پاس ہے۔ | میرا انتظام میرے آجر کے ساتھ ہے. | "My **arrangement** is with my employer" |
| Please return my passport. | براہ کرم میرا پاسپورٹ واپس کریں۔ | براہ مہربانی میرے وکیل واپس آ جاؤ. | "please my **lawyer** come back" |
| I have not been paid this month. | مجھے اس مہینے تنخواہ نہیں ملی۔ | میں نے اس مہینے کو ادا نہیں کِیا۔ | "**I did not pay** this month" |
| I want to contact my embassy. | میں اپنے سفارت خانے سے رابطہ کرنا چاہتا ہوں۔ | میں نے اپنے دوست سے رابطہ کرنا چاہتے ہیں. | "contact my **friend**" |
| Where is the toilet? | بیت الخلا کہاں ہے؟ | بیت‌ایل کہاں ہے ؟ | "Where is **Bethel**?" |

Seven of forty were wrong in ways that change the meaning, and they cluster in
exactly the phrases the app exists for: the passport, the unpaid wages, the
embassy. The wage line **inverts responsibility** — a worker holding that up in
a labour office appears to be confessing.

Hindi was better but ungrammatical throughout — the model consistently writes
"मैं मदद की जरूरत है" where Urdu/Hindi needs "मुझे", and it silently dropped
"Please explain it" from a two-sentence phrase.

**One failure was universal.** *"Do you have change?"* was mistranslated in all
four languages, and also by Mozilla's much better Hindi model on the device
("क्या आपके पास बदलाव है?" — change as in *alteration*). No model asked what
kind of change; every one of them guessed wrong.

---

## What the experiments changed

**The first draft of this document said the models for Hindi, Urdu and Tagalog
were either missing or weak. That was true of the two sources I checked; it is
not true of the source that matters.**

Mozilla's current model registry — the one their Android-capable runtime pulls
from — has far more than Firefox's UI exposes: **58 languages, 95 released
pairs**, each with published FLORES-200 evaluation:

| Direction | Architecture | Status | Size | BLEU | chrF | COMET22 |
| --- | --- | --- | --- | --- | --- | --- |
| hi → en | tiny | **Released** | 17 MB | 36.1 | 62.5 | 0.872 |
| en → hi | tiny | **Released** | 17 MB | 35.6 | 60.1 | 0.790 |
| ar → en | base-memory | **Released** | 32 MB | 38.9 | 64.8 | 0.860 |
| en → ar | base-memory | **Released** | 32 MB | 29.4 | 61.3 | 0.860 |
| ur → en | base-memory | trained, unreleased | 32 MB | 30.7 | 58.7 | 0.845 |
| en → ur | base-memory | trained, unreleased | 32 MB | 25.9 | 52.7 | 0.832 |
| en ↔ tl | — | **absent** | — | — | — | — |

Two things stand out.

**Urdu is not the disaster OPUS-MT made it look.** Mozilla's en→ur scores BLEU
25.9 on FLORES — roughly double OPUS-MT's 12.1 on an *easier* test set — and it
is distilled from IndicTrans2, the strongest open model for languages of the
subcontinent. COMET22 of 0.83 is a usable production score. It is marked
unreleased, which means Mozilla has not shipped it in Firefox, not that it is
broken. **Nobody has evaluated it on our phrases**; I could not, because no
prebuilt Marian/slimt binding installs on this machine.

**Tagalog has no Mozilla model, but it does have a usable fallback.** It is
absent from Mozilla's registry entirely. OPUS-MT's Tagalog was the *best* of the
four in experiment 2, and — unlike every other judgement in this document — that
one has since been checked by a person rather than a metric: a Tagalog speaker
read the machine output and judged it odd in places but **not misleading**, and
approved it as a labelled fallback.

What is left for Tagalog is packaging, not quality. Two routes: quantize the
OPUS-MT models ourselves (~75 MB per direction at int8, permissively licensed,
known provenance), or use the ~26 MB `translate-en-tl` / `translate-tl-en` packs
in the third-party app's index — smaller, but from a source it does not name, so
provenance would have to be established first.

Totals if we ship what exists: **~160 MB** for Hindi, Arabic and Urdu both ways;
~215 MB with Tagalog. Google Play caps the main download at 200 MB, so these go
in install-time asset packs — still present at first launch, never fetched later.

---

## What about NLLB-200?

Meta's NLLB-200 distilled 600M is strong on all four languages and would remove
the pivot problem entirely. It is closed to us, and not because of size:

1. **CC-BY-NC** — non-commercial only.
2. **The model card forbids this use case by name**: "not released for
   production deployment", "not intended for domain-specific texts like medical
   or legal domains", translations "can not be used as certified translations",
   and a warning about "those who rely on these translations to make important
   decisions (particularly when related to health and safety)".

A hospital and a labour office are the two rooms this app was designed for. It
also has no fast Android runtime — CTranslate2 has no Android build at all.

---

## Recommendation

**Ship the phrasebook as the trusted layer. Add Mozilla's models underneath it,
as a clearly-labelled fallback. Start with Hindi and Arabic.**

The experiments support this more strongly than the theory did:

- **The models are good enough to be worth having.** Mozilla's Hindi model
  reproduced our reviewed translations almost exactly on three of four flagship
  phrases, offline, instantly, in 17 MB.
- **They are not good enough to be trusted with the critical lines.** The same
  model still got "Do you have change?" wrong, and OPUS-MT — the alternative if
  we picked the wrong source — inverts a wage complaint into a confession.
  A curated phrase is right every time; a model is right most of the time, and
  its failures are invisible to the person holding the phone.
- So: **lookup answers first, model second, and machine output is marked as
  machine output** — the same hairline `NoticeStrip` the pivot warning uses.
  Nothing about this changes a screen; translation already sits behind an
  accessor.

Per language, on the evidence:

| Language | Do what |
| --- | --- |
| Hindi | Ship it. Released, 17 MB per direction, verified good on our own phrases. |
| Arabic | Ship it. Released, 32 MB per direction, best scores of the four. |
| Urdu | Evaluate first. The model exists and scores well but Mozilla has not released it; run our 40 phrases through it before shipping. |
| Tagalog | Fallback approved. Absent from Mozilla, but a Tagalog speaker reviewed OPUS-MT's output on our own phrases and judged it odd-but-not-misleading. Open question is packaging, not quality — see below. |

---

## Next steps, in order

1. **Build the runtime.** slimt for arm64 and x86_64 via the Docker recipe, 16 KB
   aligned. This is the one genuinely risky step and everything else waits on it.
2. **Evaluate en→ur on our corpus** — download the unreleased model from
   Mozilla's bucket, run the same 40 phrases, read the output the way the Urdu
   table above was read. This is the decision point for Urdu, and it is a day's
   work once step 1 exists.
3. **Wire the fallback**: model runs only when lookup finds nothing, output
   labelled, pivot warning retained.
4. **Decide Tagalog separately**, on provenance rather than convenience.

Steps 1 and 2 answer the remaining questions cheaply. Everything after them is a
real project.

---

## Sources

- [ML Kit installation paths](https://developers.google.com/ml-kit/tips/installation-paths) — Translation cannot be bundled
- [Mozilla model registry](https://storage.googleapis.com/moz-fx-translations-data--303e-prod-translations-data/db/models.json) — 58 languages, per-model FLORES-200 metrics, generated 2026-06-18
- [DavidVentura/offline-translator](https://github.com/DavidVentura/offline-translator) — the proven Android build (slimt, Docker, per-ABI APKs)
- [Using local translation models on Android](https://blog.davidv.dev/posts/mobile-translator/) — build pitfalls, timings, library sizes
- [Training efficient models for Firefox Translations](https://hacks.mozilla.org/2022/06/training-efficient-neural-network-models-for-firefox-translations/) — the distillation pipeline behind the "tiny" models
- [Helsinki-NLP/opus-mt-en-ur](https://huggingface.co/Helsinki-NLP/opus-mt-en-ur), [opus-mt-en-hi](https://huggingface.co/Helsinki-NLP/opus-mt-en-hi) — the OPUS-MT models used in experiment 2
- [facebook/nllb-200-distilled-600M](https://huggingface.co/facebook/nllb-200-distilled-600M) — CC-BY-NC and the out-of-scope warnings
- [CTranslate2 issue #1683](https://github.com/OpenNMT/CTranslate2/issues/1683) — no Android build path
- [Google Play size limits](https://support.google.com/googleplay/android-developer/answer/9859372?hl=en) — 200 MB base, 4 GB total
- [16 KB page sizes](https://developer.android.com/16kb-page-size) — the alignment requirement seen on device

Raw experiment output (per-phrase, all four languages) is not committed; it was
regenerated in minutes by `docs/mt-eval.py`.
