# Traditional triliteral root classification — implementation specification

**Status:** first-pass classifier contract; not a conjugation engine  
**Target:** Classical Arabic ṣarf teaching, with MSA data clearly labeled when used  
**Production scope:** classification only; no new generated paradigms are authorized by this specification

## 1. Classification hierarchy

For triliteral roots, the classifier reports overlapping features rather than forcing every root into one exclusive bucket.

### A. صَحِيحٌ

A root whose underlying radicals contain neither و nor ي as weak radicals.

- **سَالِمٌ** — no hamza radical and no gemination of the second and third radicals.
- **مَهْمُوزٌ** — one or more underlying radicals are hamza. Record position independently: مَهْمُوزُ الْفَاءِ، مَهْمُوزُ الْعَيْنِ، مَهْمُوزُ اللَّامِ.
- **مُضَاعَفٌ** — the second and third radicals are identical.

Hamza and doubled features remain separately observable; neither erases the other.

### B. مُعْتَلٌّ

A root containing و or ي as one or more underlying radicals.

- **مِثَالٌ** — weak first radical.
- **أَجْوَفُ** — weak second radical.
- **نَاقِصٌ** — weak third radical.
- **لَفِيفٌ مَفْرُوقٌ** — weak first and third radicals.
- **لَفِيفٌ مَقْرُونٌ** — weak second and third radicals.

Record weak-radical positions explicitly. Do not assume all categories are mutually exclusive.

## 2. Root input is not a surface verb

Classification operates on the three underlying radicals, not an arbitrary three-letter spelling of a conjugated verb.

| Surface form | Canonical root | Reason |
|---|---|---|
| قَالَ | ق و ل | The alif represents a changed weak radical. |
| بَاعَ | ب ي ع | The medial alif corresponds to a weak radical. |
| رَمَى | ر م ي | The final alif maqṣūrah is a surface spelling; the root ends in ي. |
| دَعَا | د ع و | The final alif represents the underlying و. |

Therefore, if a three-letter input contains ا، ى، or ٱ where a radical is expected, mark it unresolved and request/recover the lexical root before assigning a weak subtype. Do not silently rewrite a surface form into a root. Recovery requires lexical evidence or explicit user selection. Preserve hamza-bearing radicals; do not collapse hamza seats during radical analysis.

## 3. Analyzer contract

The analyzer may safely report triliteral length, hamza presence, canonical و / ي weak-radical presence and positions, second/third radical identity, and a root-recovery requirement when non-canonical surface alif spelling is supplied.

It must not infer a dictionary lemma or meaning, infer a weak radical from surface alif without lexical recovery, infer Classical Arabic attestation from CAMeL MSA evidence, or generate irregular paradigms from classification alone.

## 4. Overlap and precedence

Feature flags are authoritative; `primaryClass` is a compatibility/display convenience only. If root recovery is required, `UNRESOLVED_ROOT` takes precedence until canonical radicals are supplied. Otherwise hamza, weak-radical, and doubled flags remain independently available. A future UI should show all features, not only `primaryClass`.

## 5. Review examples and test anchors

- سَالِمٌ: كتب
- مَهْمُوزُ الْفَاءِ: أخذ
- مَهْمُوزُ الْعَيْنِ: سأل
- مَهْمُوزُ اللَّامِ: قرأ
- مُضَاعَفٌ: مدد
- مِثَالٌ: وعد
- أَجْوَفُ: قول
- نَاقِصٌ: رمي، دعو
- لَفِيفٌ مَفْرُوقٌ: وقي
- لَفِيفٌ مَقْرُونٌ: طوي

These are classification anchors only. Each generated paradigm and lexical sense still requires its own review.

## 6. References

- *A Reference Grammar of Modern Standard Arabic*, Karin C. Ryding, §1.1–1.2 and subsequent weak-root sections: distinguishes صَحِيح and مُعْتَل and explains root phonemes and gemination.
- **الميزان الصرفي (2)**, Alukah: defines مهموز by hamza among root radicals and distinguishes مثال، أجوف، ناقص، لفيف مفروق، لفيف مقرون by weak-radical position.
- **الفعل الصحيح و الفعل المعتل**, Almerja, pp. 23–24 in the displayed extract: warns that additions must be stripped before identifying a root; examples include قال ← قول, دعا ← دعو, رمى ← رمي.

These sources support the taxonomy and root-vs-surface distinction. They do not authorize additional conjugation rules.
