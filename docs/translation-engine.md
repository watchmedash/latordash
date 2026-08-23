# Bundling a translation model

**The question:** Dashlator translates by looking phrases up in a fixed list of 40.
Could it instead carry a real translation model in the APK, so it translates
anything typed into it, still with no network?

**The short answer:** yes, technically. The models exist, they are small enough,
and someone has already run this class of model on Android. But for *these four
languages* the quality is poor, and the one model that is good at them is
licensed against exactly this use. The recommendation at the bottom is a hybrid,
not a swap.

Everything below was checked in August 2026; the sources are at the end.

---

## Why not ML Kit

ML Kit is Google's on-device translation kit and the obvious first choice. It
cannot be bundled. Google's own table of installation paths lists Translation as
*unbundled* and *dynamically downloaded* only — no bundled column — because the
API covers 50+ languages and they will not ship all of that to every app.

So the first translation would always need a network trip, which contradicts
what the app says on its own Settings screen. ML Kit is out, and that is the
only reason the earlier answer was "models have to download". Our own models
would not have to.

---

## The three routes

| | Route A — Marian | Route B — NLLB | Route C — no model |
| --- | --- | --- | --- |
| Size added | 160 MB (distilled) – 615 MB (off-the-shelf) | ~630 MB | 0 |
| Quality, en↔hi/ur/tl | Gist only | Good | Exact, but only for what is in the book |
| Quality, en↔ar | Good | Good | Exact |
| Non-English pairs | Pivot through English | Direct | Pivot through English |
| Licence | Apache-2.0 / CC-BY | **CC-BY-NC**, no production use | n/a |
| Android runtime | Proven, painful build | Unproven, heavier | Already shipped |
| Effort | Weeks | Weeks, plus model work | Days |

### Route A — Marian models, the way Firefox does it

Mozilla ships offline translation in Firefox using **Bergamot**, a wrapper around
the Marian neural-MT engine, with small quantized models. A developer has already
built this into an Android app: about **40 MB per language pair**, roughly **15 MB**
of native library in the APK, and translation in **5 ms for a word, 20 ms for a
sentence**. That is fast enough that it feels instant.

The build was the hard part, not the running: CMake for Android, a missing PCRE2
dependency, AVX instructions crashing the emulator, BLAS linking, pthread
patches, and ProGuard stripping the JNI classes out of release builds.

**The catch is which languages.** Mozilla's model set covers Arabic ↔ English —
and not Hindi, not Urdu, not Tagalog. Our four languages are precisely the ones
the European-funded project did not prioritise. Basque and Galician were added in
August 2026; ours were not.

That is a model problem, not a runtime problem. The runtime executes Marian
models generally, and Helsinki's **OPUS-MT** models are Marian models. All eight
directions we need exist there under permissive licences. Two ways to use them:

**A1 — bundle OPUS-MT as-is.** `opus-mt-en-hi` is 306 MB at full precision;
quantized to int8 that is roughly 75 MB per direction, so **~615 MB** for eight
directions. Over Google Play's 200 MB limit for the main download, so the models
would ship as install-time asset packs. Nothing to train; convert and go.

**A2 — distil small students.** Mozilla's models are 15–20 MB because they are
distilled student models, not the originals. Their training pipeline is open and
documented. Doing that for Hindi, Urdu and Tagalog would land near **160 MB**,
which is almost exactly the 104 MB the design already claims on the Packs
screen — but it is GPU weeks of work per language and needs someone who can
evaluate the result.

**What either one buys you is gist, not accuracy.** The published scores for the
off-the-shelf models on our pairs:

| Direction | BLEU (Tatoeba, easy short sentences) | BLEU (news, realistic text) |
| --- | --- | --- |
| en → hi | 16.1 | 6.9 – 9.9 |
| en → ur | 12.1 | — |

Helsinki says plainly that the Tatoeba numbers "will be too optimistic when
running the models with other more realistic data sets". Single-digit BLEU on
real sentences is *understandable-if-you-squint*, not *correct*. The Android
developer who shipped this reached the same conclusion by feel: quality "fell
short of Google Translate or Claude".

### Route B — NLLB-200, and why it is closed to us

Meta's **NLLB-200 distilled 600M** is the strongest open model for exactly these
languages — it was built for low-resource translation, and it handles Urdu and
Tagalog far better than OPUS-MT does. One model covers every direction, which
would also delete the pivot problem: Urdu → Tagalog directly, no English in the
middle, no warning strip needed.

Quantized to int8 it is **622 MB of weights** plus about 5 MB of tokenizer —
call it 630 MB. Large, but Play allows up to 4 GB total through asset packs.

Two things stop it, and neither is size:

1. **The licence is CC-BY-NC** — non-commercial only. If Dashlator is ever paid
   for, bundled with anything paid, or shipped by an organisation commercially,
   that is a licence breach.
2. **The model card forbids this use case by name.** It says the model is "not
   released for production deployment", is "not intended for domain-specific
   texts like medical or legal domains", that translations "can not be used as
   certified translations", and warns that mistranslations "could have adverse
   impact on those who rely on these translations to make important decisions
   (particularly when related to health and safety)".

A hospital and a labour office are the two rooms this app was designed for. Meta
is describing our users and telling us not to.

There is also a runtime problem. The fast way to run NLLB is CTranslate2, which
has **no Android build** — the project's own issue tracker says there is no path
for it. That leaves exporting to ONNX and using ONNX Runtime's Android package,
which is real work (beam search, SentencePiece on-device) and much slower than
the 20 ms Marian gets.

### Route C — no model at all

Keep translating by lookup, and spend the effort on the corpus instead: get the
40 phrases reviewed by native speakers, then grow the book to a few hundred
across the same categories, reviewed as it grows.

This is the cheapest route and the only one where every sentence the app shows is
known to be right. Its limit is obvious: it cannot say anything you did not
anticipate.

---

## Recommendation

**Do C now. Add A as a labelled fallback, if at all. Leave B alone.**

The reasoning is about what the two kinds of output are *for*. The forty phrases
are the ones where being wrong is expensive — wages, passports, medicine, a
locked door. Those should be exact, reviewed, and never touched by a model. A
machine translation is worth having for the long tail, where the alternative is
silence and the stakes are lower: a question at a shop, a direction, a time.

So if a model goes in, it goes in *underneath* the phrasebook, not instead of it:

- Lookup answers first. The model only runs on text the book cannot match — the
  case where the plate currently says "nothing matches that".
- Machine output is **marked as machine output**, visibly, and never styled like
  a reviewed line. The app already has the vocabulary for this: it is another
  `NoticeStrip`, the same way the pivot warning works.
- The pivot warning stays for Route A, which still goes through English.
- Nothing about this changes a screen. The app was built with translation behind
  an accessor for this reason.

If the goal is "say anything at all", A1 is the fastest honest route: convert the
eight OPUS-MT models, ship them as asset packs, label the output. If the goal is
"say anything *well*" in Hindi, Urdu and Tagalog, there is no open model that
does that today under a licence we can use, and A2 — distilling our own — is the
only path to it.

---

## If we go ahead, in order

1. **Prove the runtime before touching models.** Get Bergamot/Marian building for
   arm64 with one existing Arabic model and a hard-coded sentence. This is the
   step that historically eats the time. If it does not work, nothing else
   matters.
2. **Convert one weak pair and look at it honestly.** `opus-mt-en-ur`, int8, run
   the app's own forty English phrases through it, and put the output next to the
   reviewed Urdu. That comparison decides whether Route A is worth shipping at
   all, and it costs a day.
3. **Then** decide between A1 and A2 on the evidence, and wire the fallback and
   its label.

Steps 1 and 2 are worth doing regardless, because they answer the question
cheaply. Everything after them is a real project.

---

## Sources

- [ML Kit installation paths](https://developers.google.com/ml-kit/tips/installation-paths) — the table showing Translation cannot be bundled
- [Training efficient models for Firefox Translations](https://hacks.mozilla.org/2022/06/training-efficient-neural-network-models-for-firefox-translations/) — Bergamot, int8, model sizes
- [Using local translation models on Android](https://blog.davidv.dev/posts/mobile-translator/) — the proven Android build, sizes and timings
- [mozilla/firefox-translations-models](https://github.com/mozilla/firefox-translations-models) — model set; archived Dec 2025, moved to mozilla/translations
- [Helsinki-NLP/opus-mt-en-ur](https://huggingface.co/Helsinki-NLP/opus-mt-en-ur) and [opus-mt-en-hi](https://huggingface.co/Helsinki-NLP/opus-mt-en-hi) — scores, licences, file sizes
- [OPUS-MT paper](https://arxiv.org/pdf/2212.01936) — the caveat about Tatoeba scores being optimistic
- [facebook/nllb-200-distilled-600M](https://huggingface.co/facebook/nllb-200-distilled-600M) — CC-BY-NC, and the out-of-scope warnings
- [NLLB int8 CTranslate2 build](https://huggingface.co/mijuanlo/nllb-200-distilled-600M-ct2-int8) — 622 MB of weights
- [CTranslate2 issue #1683](https://github.com/OpenNMT/CTranslate2/issues/1683) — no Android build path
- [Google Play size limits](https://support.google.com/googleplay/android-developer/answer/9859372?hl=en) — 200 MB base, 4 GB total
