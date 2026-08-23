# -*- coding: utf-8 -*-
"""
Run the app's own phrases through a machine-translation model and compare with
the reviewed translations in the corpus.

This is experiment 2 from docs/translation-engine.md, kept because the question
it answers comes back every time someone proposes a model: not "what does it
score" but "what does it say when it is wrong, and which phrase was it wrong
about". The score is one line; the per-phrase table is the point.

    pip install torch transformers sentencepiece sacrebleu
    python docs/mt-eval.py ur out.json      # any of hi | ar | ur | tl

Reads app/src/main/java/app/dashlator/data/Corpus.kt directly, so it always
evaluates the corpus as it actually ships. Writes JSON, and prints a worst-first
table — read that, not the aggregate.

Defaults to Helsinki's OPUS-MT because it installs with pip. Mozilla's models
are better (see the doc) but need the Marian/slimt runtime, which does not.
"""
import io
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
CORPUS = os.path.join(
    HERE, os.pardir, 'app', 'src', 'main', 'java', 'app', 'dashlator', 'data', 'Corpus.kt'
)


def load_phrases():
    """Pull the Phrase( ... ) blocks out of the Kotlin corpus."""
    s = io.open(CORPUS, encoding='utf-8').read()
    blocks = re.findall(r'Phrase\((.*?)\n        \),', s, re.S)
    out = []
    for b in blocks:
        f = {}
        for key in ('category', 'en', 'hi', 'ar', 'ur', 'tl'):
            m = re.search(key + r' = "((?:[^"\\]|\\.)*)"', b)
            if m:
                f[key] = m.group(1)
        if 'en' in f:
            out.append(f)
    return out


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        raise SystemExit(2)

    lang = sys.argv[1]
    out_path = sys.argv[2] if len(sys.argv) > 2 else f'mt-eval-{lang}.json'
    model_id = os.environ.get('MT_MODEL', f'Helsinki-NLP/opus-mt-en-{lang}')

    import torch
    import sacrebleu
    from transformers import MarianMTModel, MarianTokenizer

    phrases = load_phrases()
    tok = MarianTokenizer.from_pretrained(model_id)
    model = MarianMTModel.from_pretrained(model_id)
    model.eval()

    src = [p['en'] for p in phrases]
    ref = [p[lang] for p in phrases]

    hyp = []
    with torch.no_grad():
        for i in range(0, len(src), 8):
            batch = tok(src[i:i + 8], return_tensors='pt', padding=True)
            hyp += tok.batch_decode(
                model.generate(**batch, num_beams=4, max_new_tokens=64),
                skip_special_tokens=True,
            )

    rows = [
        {
            'category': p['category'],
            'en': p['en'],
            'reviewed': p[lang],
            'machine': h,
            'chrf': round(sacrebleu.sentence_chrf(h, [p[lang]]).score, 1),
        }
        for p, h in zip(phrases, hyp)
    ]

    result = {
        'lang': lang,
        'model': model_id,
        'corpus_chrf': round(sacrebleu.corpus_chrf(hyp, [ref]).score, 1),
        'corpus_bleu': round(sacrebleu.corpus_bleu(hyp, [ref]).score, 1),
        'rows': rows,
    }
    io.open(out_path, 'w', encoding='utf-8').write(
        json.dumps(result, ensure_ascii=False, indent=1)
    )

    # Worst first: the aggregate hides exactly the phrases worth looking at.
    print(f"en->{lang}  chrF {result['corpus_chrf']}  BLEU {result['corpus_bleu']}\n")
    for r in sorted(rows, key=lambda r: r['chrf']):
        print(f"[{r['chrf']:5.1f}] {r['en']}")
        print(f"   reviewed: {r['reviewed']}")
        print(f"   machine : {r['machine']}\n")
    print(f'written to {out_path}')


if __name__ == '__main__':
    main()
