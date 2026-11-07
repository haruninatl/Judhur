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
- Qur'an verse recall for سورة الفاتحة (1:1–7), سورة الإخلاص (112:1–4), سورة الفلق (113:1–5), سورة الناس (114:1–6), سورة الكوثر (108:1–3), سورة المسد (111:1–5), and سورة العصر (103:1–3)
- Qur'an word-study cards for meanings, selected roots, and concise grammar notes across seven reviewed surahs, including selected words from Al-Masad (111:1)
- Review queue for all selected cards or cards due for review

## Qur'anic data and scope

The Qur'anic Arabic is checked against Quran.com. Word-level root and grammar notes for Al-Fatiha, Al-Ikhlas, and selected Al-Falaq entries are manually curated with reference to the Quranic Arabic Corpus; An-Nas entries are concise manually curated study notes. The Corpus states that it is available under the GNU General Public License; its licensing and attribution terms apply to Corpus material used from it. This project does not claim that every app component or every manually authored entry is licensed under the same terms.

Short glosses are study aids, not a full translation or tafsir. Null root fields mean no triliteral root is assigned for that token in this starter set. Entries are intentionally limited to reviewed passages; unreviewed verses do not generate cards.

## Important scope notes

The Arabic root and word data remain a small learning set, not a comprehensive or authoritative lexicon. Template-generated forms do not prove that a word is attested or establish its meaning. Weak, hamzated, and doubled roots require dedicated rules, and generated forms are withheld where the current engine does not handle those rules. Lexical expansion should use sources whose licensing permits redistribution, with source and provenance recorded.

## Build

Open this repository in Android Studio (current stable version recommended) and allow Gradle sync to complete. The project uses Kotlin, Jetpack Compose, Material 3, and Java 17. Application ID: `com.judhur.app`.

## Next steps

1. Continue expanding the reviewed Qur'anic passage bank one passage at a time.
2. Add source/provenance metadata to lexical entries.
3. Expand the root dictionary using appropriately licensed sources.
4. Improve morphology coverage for weak, hamzated, and doubled roots.
5. Verify the app on a physical Android device and refine the study workflow.


### Hamza study scope
- Initial hamza: curated Form I examples for أخذ and أكل, including خُذْ and كُلْ.
- Medial hamza: curated examples for سأل.
- Final hamza: curated examples for قرأ.
- The positional lesson distinguishes a hamza radical's location from its written seat; it is a small reviewed comparison, not a full hamza orthography engine.
