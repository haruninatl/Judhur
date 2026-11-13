# CAMeL MSA `ROOT_CLASS` review

**Status:** source semantics inspected; no traditional-category mapping approved  
**Source:** CAMeL Morph LREC-COLING 2024 MSA release  
**Pinned upstream commit:** `15f5aede4b609db54abd6f87aded1f5ec5d930af`  
**Data license:** CC BY 4.0  
**Scope:** Modern Standard Arabic (MSA) computational morphology; not a Classical Arabic dictionary

## Decision

CAMeL's `ROOT_CLASS` field must **not** be treated as a ready-made inventory of traditional Arabic root classes. The 9 November full-source audit found 209 distinct raw strings across 31,338 PV/IV/CV records. These are 209 distinct **positional specifications**, not 209 kinds of Arabic roots.

Do not map these strings directly to صَحِيح سَالِم، مَهْمُوز، مُضَعَّف، مِثَال، أَجْوَف، نَاقِص، or لَفِيف. Preserve the raw source field and interpret it only according to CAMeL's own implementation.

## What the upstream code says

The pinned `camel_morph/utils/generate_abstract_lexicon.py` documents four phenomena that may occur simultaneously in a `ROOT_CLASS`:

1. **Explicit radical value** — a position is constrained to an explicit source character rather than a generic radical.
2. **Repeated-radical reference** — a digit represents a repeated radical for certain gemination cases. The source gives `c.c.2` as an example.
3. **Local exclusion** — a position can exclude specified letters, e.g. a `c-...` expression.
4. **Local addition** — a position can allow specified letters, e.g. a `c+...` expression.

The same code states that global exclusions are derived automatically from explicit radical values. It splits `ROOT_CLASS` on periods and asserts that the number of positional elements equals the number of root elements.

Implementation details:

- A position beginning with `c` is treated as a variable radical slot in the matching expression.
- A digit position reuses an earlier captured radical. In the documented `c.c.2` example, the third position is constrained to repeat the second.
- `c+...` and `c-...` carry source-defined local additions and exclusions for that position.
- Explicit values contribute to the global-exclusion mechanism and are used in constructing the source's matching/substitution expressions.

These are computational matching instructions. They are not a linguistic taxonomy, and the same positional string can combine several phenomena.

### Why the raw values can look misleading

Examples from the full MSA audit include:

| Raw `ROOT_CLASS` value | Records |
|---|---:|
| `c+n.c+n.c-n` | 10,286 |
| `c+nt.c+nt.c-nt` | 5,047 |
| `c+n.c-n.2` | 2,118 |
| `c+n.w.c-n` | 1,778 |
| `c+n.c+n.y` | 1,058 |
| `c+n.y.c-n` | 1,056 |
| `c+nt.c+nt.2` | 1,037 |
| `c+nt.w.c-nt` | 863 |
| `c+n.c+n.c+n.c-n` | 818 |
| `w.c+n.c-n` | 654 |

The letters in these strings belong to CAMeL's source encoding. The tokens are positional constraints, not names such as “hollow” or “defective.” For example, the presence of `w` or `y` somewhere in a raw string is not sufficient to classify a root as مُعْتَلّ, much less to decide whether it is مِثَال، أَجْوَف، نَاقِص، or لَفِيف.

## Consequences for Judhur

1. Keep `root_class_raw` unchanged in any CAMeL-derived intermediate record.
2. Do not use `ROOT_CLASS` as the source of Judhur's user-facing traditional root label.
3. Build Judhur's traditional classification from the actual Arabic radical sequence, with explicit rules for hamza, weak radicals, gemination, and overlapping categories.
4. Keep source-specific computational constraints separate from traditional ṣarf explanation. They may be compared later, but a correspondence requires examples and independent review.
5. Keep CAMeL scope marked as MSA. A CAMeL positional rule does not establish Classical Arabic or Qur'anic attestation.

The audit importer now emits a complete `root_class_inventory_raw` in its JSON report: all raw values, record counts, counts by PV/IV/CV layer, and representative source rows. This makes the inventory reproducible without turning it into an application mapping. The separate preliminary `w`/`y` substring counter was removed because it could be mistaken for a weak-root classification.

## Pinned source references

- [CAMeL abstract-lexicon generator](https://github.com/CAMeL-Lab/camel_morph/blob/15f5aede4b609db54abd6f87aded1f5ec5d930af/camel_morph/utils/generate_abstract_lexicon.py) — especially `generate_sub_regex`, `generate_match_field`, `generate_abstract_stem`, and `get_exclusions`.
- [CAMeL database builder](https://github.com/CAMeL-Lab/camel_morph/blob/15f5aede4b609db54abd6f87aded1f5ec5d930af/camel_morph/db_maker.py).
- [CAMeL MSA release data README](https://github.com/CAMeL-Lab/camel_morph/blob/15f5aede4b609db54abd6f87aded1f5ec5d930af/official_releases/lrec-coling2024_release/data/README.md) — confirms CC BY 4.0 for the data files.

