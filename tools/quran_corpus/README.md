# Complete Qur'an verse corpus

Judhur's offline verse-recall source is **Tanzil Quran Text, Uthmani, Version 1.1**.

- Official download: https://tanzil.net/download/
- Text license and terms: https://tanzil.net/docs/Text_License
- Updates: https://tanzil.net/updates/
- Surah names and verse counts: Tanzil metadata at https://tanzil.net/res/text/metadata/quran-data.xml
- Edition release: 12 February 2021
- Scope: 114 surahs, 6,236 ayahs
- Text file: `tanzil-uthmani-v1.1.txt`

## Attribution and redistribution

The original Tanzil copyright and terms-of-use block is preserved at the end of the source text file. The same notice is reproduced in the generated Kotlin file and the app's source documentation. The text is distributed under Creative Commons Attribution 3.0, with Tanzil's explicit terms: distribute verbatim copies only, do not change the text, identify Tanzil Project as the source, and link to https://tanzil.net/ so users can follow updates.

The surah-name and verse-count metadata is sourced from Tanzil's `quran-data.xml` metadata resource. The pinned source file was bootstrapped from a public mirror whose file identifies itself as Tanzil Uthmani Version 1.1; the manifest records that provenance. The official Tanzil download page remains the authoritative update source. Do not replace the pinned file with another mirror or an older copy without checking the official release and updating the provenance deliberately.

## Source text and basmala presentation

The source file is retained verbatim. Its per-ayah records prefix the basmala to the first-ayah record for surahs 2–8 and 10–114. The first-ayah basmala has two orthographic forms in the source (notably at surahs 95 and 97); the importer preserves the exact prefix it finds. The basmala is not part of the numbered ayah in those surahs. The generator therefore preserves the entire original record in `sourceText`, while exposing the opening basmala separately as `openingBasmala` and the numbered ayah body as `arabic`. Surah 1:1 is the basmala ayah in this app's seven-ayah numbering; surah 9 has no opening basmala. This is a display/index representation only: the pinned source record is never edited.

## Rebuild and validation

Run:

```bash
python3 tools/quran_corpus/validate_corpus.py
python3 tools/quran_corpus/generate_kotlin.py
python3 -m unittest discover -s tools/quran_corpus/tests -v
```

Validation checks the source notice, exact total, all 114 surah counts, unique references, consecutive ayah numbering, nonempty Arabic, canonical order, and the expected basmala prefix convention. The generator creates `QuranStudyData.kt` from the pinned source and metadata. Do not edit that generated file by hand.

The Qur'an verse corpus is deliberately separate from the 435 curated word-study entries. Full verse text does not imply that every word has a root, gloss, or grammar analysis.
