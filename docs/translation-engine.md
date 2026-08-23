# Bundling a translation model

Could Dashlator carry a real model instead of translating by lookup, still with
no network? **Yes.** Runtime works, models exist at 17–32 MB per direction. What
stops it being a straight swap is that models get the high-stakes phrases wrong.

Checked August 2026. Sources at the bottom.

## ML Kit is out

Google's [installation-paths table](https://developers.google.com/ml-kit/tips/installation-paths)
lists Translation as *unbundled* / *dynamically downloaded* only — no bundled
column. First translation would need network. Our own models don't have that
problem; only Google's do.

## Experiment 1 — the runtime works

Verified on an API 37 emulator, **in airplane mode**, using an existing app built
on **slimt** (slim Marian inference) with Mozilla's models:

```
I have not been paid this month.  → मुझे इस महीने भुगतान नहीं किया गया है।
My passport is with my employer.  → मेरा पासपोर्ट मेरे नियोक्ता के पास है।
```

The second is character-for-character identical to our reviewed Hindi. Two more
flagship phrases matched apart from spelling variants. Instant.

| | |
| --- | --- |
| Model files per direction | `model.*.intgemm.alphas.bin` + `vocab.*.spm` + `lex.*.bin`, 15–27 MB |
| Native libs | ~12 MB translation-only (39 MB in that app, but it bundles OCR/TTS) |
| Build | Docker, per-ABI. Their arm64/armv7 only; x86_64 stopped after v0.6.3 |
| Gotcha | Android flagged it **not 16 KB page-aligned**. Ours must be. |

**Not proven:** cross-compiling it ourselves. No NDK/CMake on this machine, and
the author documents the build as the hard part — CMake for Android, missing
PCRE2, AVX crashes, BLAS linking, pthread patches, ProGuard stripping JNI.
**That's the main risk.**

## Experiment 2 — OPUS-MT is not safe here

Our own 40 phrases through OPUS-MT, against the reviewed corpus
(`docs/mt-eval.py` re-runs it):

| Direction | chrF | BLEU | exact | badly off |
| --- | --- | --- | --- | --- |
| en → tl | 65.0 | 39.4 | 11/40 | 6 |
| en → ar | 61.1 | 33.7 | 6/40 | 5 |
| en → hi | 52.5 | 19.2 | 3/40 | 9 |
| en → ur | 46.8 | 11.9 | 3/40 | 10 |

Scores understate ar/tl — most "bad" rows are correct but phrased differently.
They do not understate Urdu:

| English | OPUS-MT actually says |
| --- | --- |
| My passport is with my employer | "My **arrangement** is with my employer" |
| Please return my passport | "please my **lawyer** come back" |
| I have not been paid this month | "**I did not pay** this month" |
| I want to contact my embassy | "contact my **friend**" |
| Where is the toilet? | "Where is **Bethel**?" |

Seven of forty wrong in ways that change the meaning, clustered in the phrases
the app exists for. The wage line inverts responsibility.

Hindi was ungrammatical throughout (`मैं मदद की जरूरत है` for `मुझे`) and dropped a
clause. **One failure was universal:** "Do you have change?" was wrong in all
four languages *and* in Mozilla's much better Hindi model — every model read
"change" as *alteration*. The reviewed line was right.

## Mozilla's registry is the source that matters

58 languages, 95 released pairs, published FLORES-200 metrics — far more than
Firefox's UI exposes:

| Direction | Arch | Status | Size | BLEU | COMET22 |
| --- | --- | --- | --- | --- | --- |
| hi → en | tiny | Released | 17 MB | 36.1 | 0.872 |
| en → hi | tiny | Released | 17 MB | 35.6 | 0.790 |
| ar → en | base-memory | Released | 32 MB | 38.9 | 0.860 |
| en → ar | base-memory | Released | 32 MB | 29.4 | 0.860 |
| ur → en | base-memory | unreleased | 32 MB | 30.7 | 0.845 |
| en → ur | base-memory | unreleased | 32 MB | 25.9 | 0.832 |
| en ↔ tl | — | absent | — | — | — |

Urdu is not the disaster OPUS-MT made it look — Mozilla's is distilled from
IndicTrans2 and roughly doubles OPUS-MT on a harder test set. Unreleased means
not shipped in Firefox, not broken; nobody has evaluated it on our phrases.

Tagalog is absent from Mozilla, but OPUS-MT's Tagalog was reviewed by a Tagalog
speaker and judged odd-but-not-misleading — approved as a labelled fallback.
Remaining Tagalog question is packaging: quantize OPUS-MT (~75 MB/direction,
permissive, known provenance) or establish provenance for the ~26 MB packs in the
third-party index.

Totals: ~160 MB for hi/ar/ur both ways. Play caps the main download at 200 MB, so
these ship as install-time asset packs — present at first launch, never fetched
later.

## NLLB-200 is closed to us

Strong on all four languages, would remove the pivot entirely. But: **CC-BY-NC**,
and the model card says "not released for production deployment", "not intended
for domain-specific texts like medical or legal domains", and warns about people
who "rely on these translations to make important decisions (particularly when
related to health and safety)". That's our two rooms. Also no Android runtime —
CTranslate2 has no Android build.

## Recommendation

Phrasebook answers first. Model underneath, **labelled as machine output** (same
`NoticeStrip` as the pivot warning). Nothing about this changes a screen —
translation already sits behind an accessor.

| Language | Do what |
| --- | --- |
| Hindi | Ship. Released, 17 MB/direction, verified on our own phrases. |
| Arabic | Ship. Released, 32 MB/direction, best scores. |
| Urdu | Evaluate first — model exists, scores well, unreleased. |
| Tagalog | OPUS-MT fallback approved by a speaker; sort out packaging. |

Order: (1) build the runtime, arm64 + x86_64, 16 KB aligned — everything waits on
it; (2) run our 40 phrases through the unreleased en→ur and read the output;
(3) wire the fallback and its label; (4) decide Tagalog packaging.

## Sources

- [ML Kit installation paths](https://developers.google.com/ml-kit/tips/installation-paths)
- [Mozilla model registry](https://storage.googleapis.com/moz-fx-translations-data--303e-prod-translations-data/db/models.json) — metrics, generated 2026-06-18
- [DavidVentura/offline-translator](https://github.com/DavidVentura/offline-translator) — the proven Android build
- [Local translation models on Android](https://blog.davidv.dev/posts/mobile-translator/) — build pitfalls, timings
- [Firefox Translations training](https://hacks.mozilla.org/2022/06/training-efficient-neural-network-models-for-firefox-translations/) — the distillation behind "tiny"
- [opus-mt-en-ur](https://huggingface.co/Helsinki-NLP/opus-mt-en-ur), [opus-mt-en-hi](https://huggingface.co/Helsinki-NLP/opus-mt-en-hi)
- [nllb-200-distilled-600M](https://huggingface.co/facebook/nllb-200-distilled-600M) — CC-BY-NC, out-of-scope warnings
- [CTranslate2 #1683](https://github.com/OpenNMT/CTranslate2/issues/1683) — no Android build
- [Play size limits](https://support.google.com/googleplay/android-developer/answer/9859372?hl=en) — 200 MB base, 4 GB total
- [16 KB page sizes](https://developer.android.com/16kb-page-size)
