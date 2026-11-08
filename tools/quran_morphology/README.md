# Qur'anic morphology source and importer

Judhur uses the **Quranic Arabic Corpus morphology, version 0.4** as a structured source for Qur'anic word segmentation, roots, lemmas, parts of speech, and grammatical features.

- Official source: https://corpus.quran.com/
- Official download: https://corpus.quran.com/download/default.jsp
- Documentation: https://corpus.quran.com/documentation/
- Source file: `quranic-corpus-morphology-0.4.txt`
- Source author: Kais Dukes
- Version: 0.4 (2011)
- License stated in the source file: GNU General Public License

## Copyright and source integrity

**Do not edit, normalize, reformat, or remove any part of the original source file.** Its complete original copyright and terms-of-use blocks must remain intact. The source also contains the Tanzil Uthmani text notice; preserve that notice as part of the file.

The corpus terms require the Quranic Arabic Corpus to be clearly identified and linked from applications using the annotation. They also require the notice to be reproduced appropriately in derived works containing a substantial portion of the file. Judhur must display source attribution and a link to https://corpus.quran.com/. Review the full applicable license and terms before any redistribution.

## Local build

Place the unmodified downloaded source file in this directory, then run:

```bash
python3 tools/quran_morphology/validate_morphology.py
python3 tools/quran_morphology/build_database.py
```

The validator checks the original notices, four-column record structure, location syntax and order, unique segment locations, contiguous word/segment numbering, and the expected v0.4 corpus totals.

The builder creates `app/src/main/assets/quranic_morphology.db`. It preserves each Buckwalter segment and its original feature string, while also creating a word-level index for root, lemma, and part of speech. The database is a derived working format; the original source file remains untouched.

## Data interpretation

A location has the form `(chapter:verse:word:segment)`. Multiple segments may belong to one written word. Judhur stores both levels rather than flattening away prefixes, stems, or suffixes.

The corpus supplies morphological annotation, not a complete dictionary of English meanings. A root or lemma is not itself a contextual translation. Lexical explanations and semantic discussions must remain separate, sourced layers.
