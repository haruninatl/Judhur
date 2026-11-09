# CAMeL MSA abstract-pattern review register

**Status:** inventory complete; traditional-form correspondence review pending  
**Source:** CAMeL Morph LREC-COLING 2024 MSA release, CC BY 4.0  
**Scope:** Modern Standard Arabic (MSA) morphology data only  
**Source adapter commit at audit:** `fb1db82011501146ca5045af6cca49640a976c29`

## Purpose and guardrails

This register inventories CAMeL's `PATTERN_ABSTRACT` values. These are source-specific abstract pattern labels, not traditional Form I–X labels. A family may group multiple lemma patterns and concrete patterns, and the same family may contain multiple root classes.

The CAMeL MSA paper explicitly classifies root, abstract pattern, and concrete pattern as **supplementary** information. It explains that concrete patterns are used for interdigitation, while abstract patterns group over concrete patterns (Khairallah et al., 2024, §4, “Morphological Specifications”: https://aclanthology.org/2024.lrec-main.240/). That supports retaining all three fields independently; it does not establish a one-to-one mapping to traditional ṣarf forms. The paper's publication license (CC BY-NC 4.0) is distinct from the CAMeL specification-data license recorded above (CC BY 4.0).

No traditional form is assigned by this inventory. In particular:

- Do not infer that a lemma exists from a productive pattern.
- Do not infer a dictionary meaning from a pattern.
- Do not treat an MSA record as proof of Classical Arabic or Qur'anic attestation.
- Keep CAMeL's abstract, lemma, and concrete pattern fields unchanged and separately named.
- Any later traditional-form correspondence must cite the source examples and a reviewed ṣarf reference, and must record its scope and confidence.
- Buckwalter strings below are source encodings, not user-facing Arabic spellings.

## Interpretation of the lexicon `FORM` field

The 9 November full-source audit found 22,211 distinct raw values in the lexicon `FORM` column across 31,338 PV/IV/CV records. These are **not** 22,211 verb-form classes. CAMeL's own implementation establishes the field's role:

- In `camel_morph/db_maker.py`, rows whose class contains `STEM` are read from the lexicon sheet, and empty/`DROP` `FORM` values are skipped before the row is added to the compiled stem inventory.
- In `camel_morph/debugging/generate_docs_tables.py`, verb records are grouped by `LEMMA` and their `FORM` values are collected as the lemma's stems.
- The documentation helper also converts `LEMMA` and `FORM` separately as lemma and stem when building paradigms.

Pinned upstream evidence:
- https://github.com/CAMeL-Lab/camel_morph/blob/15f5aede4b609db54abd6f87aded1f5ec5d930af/camel_morph/db_maker.py
- https://github.com/CAMeL-Lab/camel_morph/blob/15f5aede4b609db54abd6f87aded1f5ec5d930af/camel_morph/debugging/generate_docs_tables.py

For example, one source record has lemma `{i}otam~` and raw `FORM` `{i}otamam`: the field is stem material, not a Form I–X code. Keep it as `form_field_raw` for provenance and representative inspection. The importer reports only the aggregate distinct stem-string count; it no longer expands every distinct `FORM` string under every abstract pattern. Do not use this field to map CAMeL patterns to traditional ṣarf forms.

This is specific to the lexicon-sheet `FORM` column. The separate MORPH specification's `FORM` column contains rule-side material such as buffers/affixes. Neither field is a traditional verb-form number.

## Coverage inventory

Counts are raw source-record counts across PV, IV, and CV. Each family has examples sampled separately from all three layers (up to three per layer).

| CAMeL abstract pattern (raw) | Records | Roots | Lemma patterns | Concrete patterns | Root-class labels | PV / IV / CV |
|---|---:|---:|---:|---:|---:|---:|
| `1A2a3` | 1,504 | 484 | 14 | 13 | 64 | 502 / 501 / 501 |
| `1a2a3` | 11,414 | 2,587 | 54 | 45 | 116 | 3,820 / 3,797 / 3,797 |
| `1a2o3a4` | 1,116 | 372 | 7 | 3 | 41 | 372 / 372 / 372 |
| `1a2o3o4a5` | 3 | 1 | 2 | 2 | 3 | 1 / 1 / 1 |
| `1a2~a3` | 4,203 | 1,399 | 8 | 8 | 68 | 1,401 / 1,401 / 1,401 |
| `>a1o2a3` | 3,291 | 911 | 8 | 29 | 56 | 1,097 / 1,097 / 1,097 |
| `ta1A2a3` | 1,293 | 413 | 6 | 7 | 50 | 431 / 431 / 431 |
| `ta1a2o3a4` | 480 | 160 | 3 | 2 | 37 | 160 / 160 / 160 |
| `ta1a2o3o4a5` | 3 | 1 | 1 | 1 | 2 | 1 / 1 / 1 |
| `ta1a2~3` | 2,997 | 998 | 4 | 4 | 59 | 999 / 999 / 999 |
| `{i1o2a3a4~` | 66 | 11 | 3 | 10 | 10 | 22 / 22 / 22 |
| `{i1o2a3~` | 132 | 22 | 1 | 5 | 10 | 44 / 44 / 44 |
| `{i1o2ano3a4` | 6 | 2 | 1 | 3 | 2 | 2 / 2 / 2 |
| `{i1o2awo2a3` | 24 | 8 | 1 | 3 | 4 | 8 / 8 / 8 |
| `{i1ota2a3` | 2,238 | 624 | 22 | 62 | 49 | 746 / 746 / 746 |
| `{ino1a2a3` | 1,029 | 282 | 7 | 18 | 20 | 343 / 343 / 343 |
| `{isota1o2a3` | 1,539 | 411 | 6 | 21 | 52 | 513 / 513 / 513 |

## Initial observations — not mappings

1. `1a2a3` is the largest family, but it spans 54 lemma patterns and 45 concrete patterns. It must not be treated as one fully specified traditional pattern.
2. `1a2~a3` and `ta1a2~3` explicitly preserve gemination in the source notation. These are promising families for a focused doubled-radical comparison, but their exact correspondence still needs source-level review.
3. Prefix-bearing families such as `>a1o2a3`, `ta1A2a3`, `{i1ota2a3`, `{ino1a2a3`, and `{isota1o2a3` may resemble familiar derived-verb structures. Similarity is not sufficient for an automatic Form IV/V/VI/VII/VIII/X assignment.
4. `1a2o3a4`, `ta1a2o3a4`, and the five-position families require separate attention to root arity and loanword/productive derivation. Do not force them into a triliteral Form I–X slot.
5. `1A2a3` includes long-vowel and weak-radical behavior in the source examples. Preserve root-class and concrete-pattern evidence rather than flattening it.
6. Rare families with only one root are retained in the inventory but should not drive general rules without broader evidence.

## Review register

All entries remain unassigned in application data. The following are **structural hypotheses for review**, based on the visible template shape and representative source lemmas; they are not approved mappings. A reviewer must check multiple representative lemmas across PV/IV/CV, root classes, CAMeL's own notation/specification, and an independent traditional ṣarf reference before accepting any correspondence.

| Abstract pattern | Traditional form candidate | Status | Evidence note |
|---|---|---|---|
| `1A2a3` | — | pending | Broad family; inspect long-vowel and weak-root cases |
| `1a2a3` | — | pending | Highly heterogeneous family; likely includes basic triliteral stems but requires subfamily review |
| `1a2o3a4` | — | pending | Four-position pattern; inspect root arity |
| `1a2o3o4a5` | — | pending | Rare five-position family; one root |
| `1a2~a3` | Form II (فَعَّلَ) candidate | pending review | PV samples: `*ab~aH` (root `*.b.H`), `*ah~ab` (root `*.h.b`), `*ak~ar` (root `*.k.r`); geminated second radical matches the Form II template. Verify all layers and subfamilies |
| `>a1o2a3` | Form IV (أَفْعَلَ) candidate | pending review | PV samples include `>a*aAb` (root `*.w.b`, lemma pattern `>a1aA3`) and `>a*aAE` (root `*.y.E`); Form IV-shaped prefix with weak-radical allomorphy. Verify across layers |
| `ta1A2a3` | Form VI (تَفَاعَلَ) candidate | pending review | PV samples `ta*aAhal` (root `*.h.l`, lemma pattern `ta1aA2a3`) and `ta*aAkar` (root `*.k.r`) support the Form VI template; another sample `ta|kal` shows a distinct weak/hamzated realization. Verify layer behavior |
| `ta1a2o3a4` | — | pending | Four-position pattern; inspect root arity |
| `ta1a2o3o4a5` | — | pending | Rare five-position family; one root |
| `ta1a2~3` | Form V (تَفَعَّلَ) candidate | pending review | PV samples: `ta*aE~ar` (root `*.E.r`), `ta*ak~ar` (root `*.k.r`), and `ta*al~al` (root `*.l.l`); `ta-` prefix plus medial gemination matches the Form V template. Verify across layers and geminated-root cases |
| `{i1o2a3a4~` | — | pending | Multi-radical/gemination behavior; low coverage |
| `{i1o2a3~` | Form IX (اِفْعَلَّ) candidate | pending review | PV samples `{i$omaT~` (root `$.m.T`, gloss “turn gray”) and `{i$oqar~` (root `$.q.r`, gloss “be blond”) show the color/state semantics and final gemination expected of Form IX. Confirm exact vocalization and scope; low coverage |
| `{i1o2ano3a4` | — | pending | Rare family; inspect full source rows |
| `{i1o2awo2a3` | — | pending | Internal weak-vowel sequence; inspect source notation |
| `{i1ota2a3` | Form VIII (اِفْتَعَلَ) candidate | pending review | PV samples `{i}otakal` (root `>.k.l`, gloss “corrode; erode”), `{i}otalaf` (root `>.l.f`), and `{i}otalaq` (root `>.l.q`) show the `iftaʿala`-type infix structure; initial-hamza roots require careful orthographic review |
| `{ino1a2a3` | Form VII (اِنْفَعَلَ) candidate | pending review | PV samples `{im~aHaq` (root `m.H.q`), `{im~aHaS` (root `m.H.S`), and weak-final `{im~aHaY` (root `m.H.w`) show assimilation of the `n` element to the first radical; the abstract family groups assimilated realizations. Verify against Form VII assimilation rules |
| `{isota1o2a3` | Form X (اِسْتَفْعَلَ) candidate | pending review | PV sample `{isota*al~` (root `*.l.l`, gloss “deride; disparage”) and `{isota*o>ab` (root `*.>.b`) show the `istafʿala` prefix; doubled-root allomorphy is visible in the lemma/concrete patterns. Verify across layers |

## First-pass comparison against traditional patterns (9 November 2026)

This is a **source-example review**, not an approved application mapping. The representative rows below are taken from the pinned CAMeL MSA source files and their Buckwalter fields are quoted unchanged. The structural comparison uses the conventional perfect-tense templates listed in *Arabic: An Essential Grammar*, §18.15, and the synopsis of increased forms in *An Introduction to Qur'anic and Classical Arabic*, Appendix C:

- https://www.renessans-edu.uz/files/books/2024-11-30-07-18-19_133dc0097ebdb0581ae554cdb51e466e.pdf
- https://muqith.wordpress.com/wp-content/uploads/2015/10/an-introduction-to-koranic-and-classical-arabic.pdf

The comparison is limited to the **shape** of the perfect-tense template. It does not establish lexical meaning, Classical/Qur'anic attestation, or a universal one-to-one relationship between a CAMeL abstract family and a traditional form. CAMeL's family may group several lemma and concrete patterns, especially where weak or assimilated radicals alter the surface form.

The full audit provides useful first-pass evidence:

- **Form II-shaped:** `1a2~a3` has ordinary triliteral samples such as `*ak~ar` (root `*.k.r`) and `*ah~ab` (root `*.h.b`). The doubled second radical is the expected structural feature.
- **Form IV-shaped:** `>a1o2a3` includes `>a*aAb` (root `*.w.b`) and `>a*aAE` (root `*.y.E`). The initial hamza is clear; weak-root realization changes the lemma/concrete pattern.
- **Form V-shaped:** `ta1a2~3` includes `ta*ak~ar` (root `*.k.r`) and `ta*al~al` (root `*.l.l`). The initial `ta-` and medial gemination fit the expected structure.
- **Form VI-shaped:** `ta1A2a3` includes `ta*aAkar` and `ta*aAhal`; the lemma-pattern values show the long-vowel placement. It also contains a distinct weak/hamzated realization `ta|kal`, which should not be flattened into the regular template.
- **Form VII-shaped:** `{ino1a2a3` includes `{im~aHaq`, `{im~aHaS`, and weak-final `{im~aHaY`. These examples show assimilation of the initial `n` element to the first radical, explaining why the surface lemma begins with a doubled consonant rather than a visible `n`.
- **Form VIII-shaped:** `{i1ota2a3` includes `{i}otakal`, `{i}otalaf`, and `{i}otalaq`. The inserted `t` structure is consistent with Form VIII; the initial-hamza roots need their own orthographic/allomorphic review.
- **Form IX-shaped:** `{i1o2a3~` includes `{i$omaT~` (gloss “turn gray”) and `{i$oqar~` (gloss “be blond”). Both combine a color/state meaning with final gemination, matching the restricted Form IX pattern. This family has only 22 roots, so its scope remains narrow.
- **Form X-shaped:** `{isota1o2a3` includes `{isota*al~` (root `*.l.l`, gloss “deride; disparage”) and `{isota*o>ab`. The `ista-` prefix is visible; doubled-root allomorphy is represented by differing lemma/concrete patterns.

**Decision:** retain all eight as *pending review* candidates. This pass makes their evidence notes more precise, but it does not authorize a production mapping. Before app integration, add a reviewed mapping record with explicit root-type scope, sample CAMeL `LINE` identifiers (not physical CSV row numbers), and independent verification of the Arabic forms. In particular, weak/hamzated Form IV/VI/VIII and assimilated Form VII must not inherit a sound-root rule automatically.

## Next review sequence

1. Decode CAMeL's Buckwalter notation consistently, without replacing the raw fields.
2. For each family, inspect representative PV, IV, and CV records together, including root class, lemma pattern, concrete pattern, and the associated stem strings.
3. Compare the abstract/concrete pattern structure and actual Arabic examples with a reliable traditional ṣarf reference; do not use lexicon `FORM` as a form-number field.
4. Assign only narrow, evidence-backed correspondences. Keep ambiguous, quadriliteral, weak, or loanword-derived cases unassigned.
5. Add tests that reject any unreviewed correspondence from entering the app's traditional Form I–X display.

This file is a review aid, not a scholarly mapping or a source of lexical definitions.
