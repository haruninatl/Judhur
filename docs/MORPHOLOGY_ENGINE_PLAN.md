# Judhur morphology engine: implementation plan

## Goal

Build a transparent, offline Arabic morphology engine that can explain how a form is produced, not merely return a memorized string. Classical Arabic is the teaching target. Modern Standard Arabic datasets may inform computational design, but every imported rule and output must be scoped and labeled accurately.

## Three independent layers

1. **Root and lexical record** — an attested root, lemma, verb class, lexical sense, source, and review status. A root can have multiple verbs and senses.
2. **Morphological specification** — a pattern/template plus the root-class behavior and inflectional rules needed to form a stem. A pattern is not proof that a particular derived verb exists.
3. **Conjugation realization** — person, gender, number, aspect/mood, and attached pronouns. Generated forms must retain their grammatical feature labels.

## First supported scope

Start with triliteral sound roots and Forms I–X, but only generate a derived form when a lexical record or explicitly reviewed pattern record supports it. Then add weak-root classes in a controlled order:

- assimilated (مِثَال)
- hollow (أَجْوَف)
- defective (نَاقِص)
- doubled (مُضَعَّف)
- hamzated (مَهْمُوز)
- combinations and quadriliteral roots later

The sequence is an implementation/testing order, not a claim that these are the only categories or that all roots behave uniformly.

## Paradigm model

Store grammatical features independently from the displayed Arabic form. At minimum:

- perfective (مَاضٍ)
- imperfective (مُضَارِع) with indicative (مَرْفُوع), subjunctive (مَنْصُوب), and jussive (مَجْزُوم) where applicable
- imperative (أَمْر) with its valid person/number/gender slots
- active participle (اِسْمُ الْفَاعِل)
- passive participle (اِسْمُ الْمَفْعُول)
- verbal noun (مَصْدَر), allowing multiple attested masdars

Do not force non-finite forms into finite person paradigms. Do not assume one masdar or one lexical meaning per form.

## Explainability requirement

For every generated weak-root or irregular form, the engine should be able to show:

- the underlying root and selected pattern;
- the intermediate stem/template;
- the applicable sound change (إِعْلَال، إِبْدَال، إِدْغَام، حَذْف، قَلْب), if any;
- the resulting form;
- whether the result is rule-generated, source-attested, or manually reviewed.

If the engine cannot explain a transformation reliably, it must mark the form unsupported rather than guess.

## CAMeL Morph findings and limits

CAMeL Morph's MSA verb data separates perfective, imperfective, and command stem layers, and its rule files use conditional buffers and affixes assembled through an order specification. Its internal fields use Buckwalter-style transliteration and source-specific root-class labels. Its FORM field is not the traditional Arabic Form I–X number. Therefore it is a useful architecture/reference source, not a drop-in Classical Arabic engine.

No CAMeL source rows are currently bundled in the app. Before any import, implement source-specific parsing, preserve attribution, verify CC BY 4.0 obligations for the data, and validate representative outputs. Keep code and data license notices separate.

## Prototype gates

1. Define an internal pattern/feature schema without importing source data.
2. Implement a tiny sound-root prototype and unit tests.
3. Add one root per weak-root class and verify every transformation with a reliable sarf reference.
4. Test Forms I–X only where the lexical/pattern record supports them; show missing lexical evidence explicitly.
5. Compare outputs with trusted reference paradigms and human review.
6. Only then connect the engine to the Android UI and offline dataset.

## Non-negotiable safeguards

- Never invent a derived verb or dictionary meaning from a pattern alone.
- Never label MSA-only coverage as Classical Arabic coverage.
- Never collapse Qur'anic corpus annotation, morphology generation, and dictionary sense into one field.
- Keep source, edition/version, license, attribution, and review status with imported records.
- Preserve full vocalization where the source supplies it; do not display internal Buckwalter strings to learners.


## Traditional root-classification baseline

The first-pass hierarchy and input safeguards are specified in [ROOT_CLASSIFICATION_SPEC.md](./ROOT_CLASSIFICATION_SPEC.md). The classifier operates on underlying radicals, not blindly on surface spellings such as قال or رمى. This specification does not authorize new generated paradigms.
