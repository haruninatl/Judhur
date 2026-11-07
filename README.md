# جُذُور — Judhur

**Arabic Roots & Morphology**

Judhur is a native Android study app for exploring Arabic roots, word patterns (أوزان), and relationships between words. It is a separate project from Hadiqat.

## Current features

- Root explorer with a small curated sample set and related-word cards
- Pattern explorer and root-class checker, including spelling-based weak-root hints
- Curated hollow-root examples for قول and بيع
- Curated examples for initial, defective, and both lafīf weak-root families
- Curated hamzated examples for أَخَذَ and أَكَلَ; the small study set does not generalize imperative spelling to other hamzated roots
- Starter dictionary entries for doubled roots مدد and شدد, with reviewed past, present, imperative, and verbal-noun examples
- Curated hamzated-root study for أخذ and أكل, including their imperative forms خُذْ and كُلْ where the initial hamza radical is omitted
- Vocabulary, root, and pattern recall practice with selectable root groups
- Persistent study totals and per-prompt spaced review scheduling
- Offline Qur'an verse recall across all 114 surahs and 6,236 ayahs, with surah-level and individual-verse selection
- Separate primary and expanded Qur'anic word-study banks: the primary bank is a small, curated learning path; new entries default to the expanded bank. Both remain connected to root exploration and source metadata.
- Review queue for all selected cards or cards due for review

## Qur'anic data and scope

The complete offline verse-recall corpus uses Tanzil Quran Text, Uthmani, Version 1.1 (released 12 February 2021). The pinned source and original copyright/terms block are preserved in `tools/quran_corpus/tanzil-uthmani-v1.1.txt`; see `tools/quran_corpus/README.md` for attribution, licensing, source provenance, basmala handling, and regeneration instructions. The text is redistributed under its stated Creative Commons Attribution 3.0 license and Tanzil's explicit terms: do not change the text, identify Tanzil Project, and link to https://tanzil.net/.

The Qur'anic Arabic is checked against Quran.com. Word-level root and grammar notes for Al-Fatiha, Al-Ikhlas, Al-Falaq, An-Nas, and Al-Masad are checked against the Quranic Arabic Corpus; An-Nas notes are manually curated study aids cross-checked against the Corpus. Al-Kawthar and Al-Asr lexical notes are manually curated, with verse text checked against Quran.com. The Corpus states that it is available under the GNU General Public License; its licensing and attribution terms apply to Corpus material used from it. This project does not claim that every app component or every manually authored entry is licensed under the same terms.

Short glosses are study aids, not a full translation or tafsir. Null root fields mean no triliteral root is assigned for that token in this starter set. Entries are intentionally limited to reviewed passages; unreviewed verses do not generate cards.

## Batch workflow for Qur'anic word study

New word-study passages are being moved toward a batch workflow rather than one Kotlin edit per verse. Start with the CSV schema in `tools/quran_batch/template.csv`; each row represents one token, and all rows for a verse repeat the same verse reference and verse text. Include token order, an app-authored gloss, an optional three-letter root, concise Arabic grammar, source name and URL, and a `reviewed` status.

Place each reviewed CSV batch in `tools/quran_batch/batches/`. The generator combines all batch files in reference/token order and writes `GeneratedQuranWordStudyData.kt`; the app reads its Qur'an word-study bank entirely from these generated entries. The previously hand-maintained starter entries have been migrated into reviewed CSV batches. Source name and URL are retained with each entry. Do not edit the generated Kotlin file by hand. Run the generator after adding or changing CSV files, then commit both the CSV and generated Kotlin file. GitHub Actions regenerates the file and fails if the committed output is stale.

Before a batch is accepted, run:

```bash
python3 tools/quran_batch/validate_batch.py path/to/your-batch.csv
```

The validator checks required fields, references, token ordering, duplicate tokens, consistent verse text, root-field shape, HTTPS provenance, and review status. GitHub Actions validates each batch during generation on every build. A checked-in `tools/quran_batch/batch_counts.json` manifest also locks the expected row count of every batch and the total dataset size; CI fails if a file disappears, an untracked batch appears, or any row count changes. Update the manifest deliberately whenever a reviewed batch is intentionally expanded or corrected, and keep the per-file and total counts in sync. **This is a structural check only**: it does not verify Qur'anic orthography, roots, glosses, or i'rab. Those remain subject to careful source checking and scholarly review. The generator now produces the Kotlin entries automatically. Existing legacy entries remain manually curated until they are migrated in reviewed batches.

## Important scope notes

The Arabic root and word data remain a small learning set, not a comprehensive or authoritative lexicon. Template-generated forms do not prove that a word is attested or establish its meaning. Weak, hamzated, and doubled roots require dedicated rules, and generated forms are withheld where the current engine does not handle those rules. Lexical expansion should use sources whose licensing permits redistribution, with source and provenance recorded.

## Build

Open this repository in Android Studio (current stable version recommended) and allow Gradle sync to complete. The project uses Kotlin, Jetpack Compose, Material 3, and Java 17. Application ID: `com.judhur.app`.

## Next steps

1. Keep the complete Tanzil verse corpus and its source provenance under structural validation.
2. Add source/provenance metadata to the remaining lexical dictionary entries.
3. Expand the root dictionary using appropriately licensed sources.
4. Improve morphology coverage for weak, hamzated, and doubled roots.
5. Verify the app on a physical Android device and refine the study workflow.

### Hamza study scope
- Initial hamza: curated Form I examples for أخذ and أكل, including خُذْ and كُلْ.
- Medial hamza: curated examples for سأل.
- Final hamza: curated examples for قرأ.
- The positional lesson distinguishes a hamza radical's location from its written seat; it is a small reviewed comparison, not a full hamza orthography engine.
