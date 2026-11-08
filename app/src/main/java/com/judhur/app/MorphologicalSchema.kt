package com.judhur.app

/**
 * Grammatical features are stored separately from Arabic surface strings.
 * This schema describes a requested slot; it does not generate or attest a word.
 */
internal enum class VerbAspect { PERFECTIVE, IMPERFECTIVE, IMPERATIVE }
internal enum class VerbMood { NONE, INDICATIVE, SUBJUNCTIVE, JUSSIVE }
internal enum class VerbVoice { ACTIVE, PASSIVE }
internal enum class GrammaticalPerson { FIRST, SECOND, THIRD }
internal enum class GrammaticalGender { MASCULINE, FEMININE, COMMON }
internal enum class GrammaticalNumber { SINGULAR, DUAL, PLURAL }

/**
 * A finite verb slot such as third-person masculine singular perfective,
 * or second-person feminine plural imperative.
 */
internal data class FiniteVerbFeatures(
    val aspect: VerbAspect,
    val person: GrammaticalPerson,
    val gender: GrammaticalGender,
    val number: GrammaticalNumber,
    val voice: VerbVoice = VerbVoice.ACTIVE,
    val mood: VerbMood = VerbMood.NONE
) {
    init {
        when (aspect) {
            VerbAspect.PERFECTIVE -> require(mood == VerbMood.NONE) {
                "Perfective verbs do not take the imperfective mood labels."
            }
            VerbAspect.IMPERFECTIVE -> require(
                mood == VerbMood.INDICATIVE ||
                    mood == VerbMood.SUBJUNCTIVE ||
                    mood == VerbMood.JUSSIVE
            ) { "An imperfective slot must specify its mood." }
            VerbAspect.IMPERATIVE -> {
                require(person == GrammaticalPerson.SECOND) {
                    "The imperative is addressed to the second person."
                }
                require(voice == VerbVoice.ACTIVE) {
                    "Passive imperative is not represented in this starter schema."
                }
                require(mood == VerbMood.NONE) {
                    "Imperative is not assigned indicative/subjunctive/jussive mood."
                }
            }
        }
    }
}

/** The six traditional Form I verb classes (أَبْوَابُ الثُّلَاثِيِّ الْمُجَرَّدِ). */
internal enum class FormIClass(
    val perfectivePattern: String,
    val imperfectivePattern: String
) {
    FATHA_DAMMA("فَعَلَ", "يَفْعُلُ"),
    FATHA_KASRA("فَعَلَ", "يَفْعِلُ"),
    FATHA_FATHA("فَعَلَ", "يَفْعَلُ"),
    KASRA_FATHA("فَعِلَ", "يَفْعَلُ"),
    KASRA_KASRA("فَعِلَ", "يَفْعِلُ"),
    DAMMA_DAMMA("فَعُلَ", "يَفْعُلُ")
}

internal enum class PatternKind {
    FINITE_VERB,
    ACTIVE_PARTICIPLE,
    PASSIVE_PARTICIPLE,
    VERBAL_NOUN,
    OTHER_NOUN
}

/**
 * Evidence labels deliberately distinguish a lexical attestation from a
 * reviewed productive template. A template alone never proves a verb exists.
 */
internal enum class PatternEvidence {
    SOURCE_ATTESTED,
    HUMAN_REVIEWED_PATTERN,
    GENERATED_TEMPLATE_ONLY
}

internal enum class SupportedRootShape {
    SOUND_TRILITERAL,
    WEAK_TRILITERAL,
    HAMZATED_TRILITERAL,
    DOUBLED_TRILITERAL
}

internal data class MorphologicalPatternSpec(
    val id: String,
    val formNumber: Int?,
    val kind: PatternKind,
    val template: String,
    val rootShape: SupportedRootShape,
    val evidence: PatternEvidence,
    val source: String? = null
) {
    init {
        require(id.isNotBlank()) { "Pattern id must not be blank." }
        require(template.isNotBlank()) { "Pattern template must not be blank." }
        require(formNumber == null || formNumber in 1..10) {
            "Traditional derived verb form number must be between I and X."
        }
        if (evidence == PatternEvidence.SOURCE_ATTESTED) {
            require(!source.isNullOrBlank()) {
                "A source-attested pattern must identify its source."
            }
        }
    }
}


/**
 * A deliberately small prototype: third-person masculine singular Form I
 * perfective and indicative imperfective stems for a sound triliteral root.
 *
 * The caller must select the Form I class. This function does not infer the
 * imperfective vowel, conjugate suffixes, or establish lexical attestation.
 */
internal data class GeneratedFormIStems(
    val root: String,
    val verbClass: FormIClass,
    val perfectiveThirdMasculineSingular: String,
    val imperfectiveIndicativeThirdMasculineSingular: String,
    val evidence: PatternEvidence = PatternEvidence.GENERATED_TEMPLATE_ONLY
)

internal object SoundRootFormIPrototype {
    fun generate(root: String, verbClass: FormIClass): GeneratedFormIStems? {
        if (MorphologyEngine.classifyRoot(root) != RootClass.SOUND_TRILITERAL) {
            return null
        }

        val perfective = MorphologyEngine.apply(
            root,
            MorphologyPattern(
                verbClass.perfectivePattern,
                "Form I perfective 3rd-person masculine singular template"
            )
        ) ?: return null

        val imperfective = MorphologyEngine.apply(
            root,
            MorphologyPattern(
                verbClass.imperfectivePattern,
                "Form I imperfective indicative 3rd-person masculine singular template"
            )
        ) ?: return null

        return GeneratedFormIStems(
            root = perfective.root,
            verbClass = verbClass,
            perfectiveThirdMasculineSingular = perfective.form,
            imperfectiveIndicativeThirdMasculineSingular = imperfective.form
        )
    }
}


/** One generated surface form paired with its grammatical slot. */
internal data class GeneratedFiniteVerbForm(
    val features: FiniteVerbFeatures,
    val surface: String,
    val evidence: PatternEvidence = PatternEvidence.GENERATED_TEMPLATE_ONLY
)

/**
 * First complete conjugation slice: all thirteen active perfective slots
 * for sound triliteral Form I roots. The caller supplies the verb class.
 */
internal object SoundRootFormIPerfectiveConjugator {
    private data class Slot(
        val person: GrammaticalPerson,
        val gender: GrammaticalGender,
        val number: GrammaticalNumber,
        val suffix: String
    )

    private val slots = listOf(
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.SINGULAR, ""),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.DUAL, "َا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.PLURAL, "ُوا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.SINGULAR, "َتْ"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.DUAL, "َتَا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.PLURAL, "ْنَ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.MASCULINE, GrammaticalNumber.SINGULAR, "ْتَ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.COMMON, GrammaticalNumber.DUAL, "ْتُمَا"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.MASCULINE, GrammaticalNumber.PLURAL, "ْتُمْ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.FEMININE, GrammaticalNumber.SINGULAR, "ْتِ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.FEMININE, GrammaticalNumber.PLURAL, "ْتُنَّ"),
        Slot(GrammaticalPerson.FIRST, GrammaticalGender.COMMON, GrammaticalNumber.SINGULAR, "ْتُ"),
        Slot(GrammaticalPerson.FIRST, GrammaticalGender.COMMON, GrammaticalNumber.PLURAL, "ْنَا")
    )

    fun generate(root: String, verbClass: FormIClass): List<GeneratedFiniteVerbForm> {
        val stemResult = MorphologyEngine.apply(
            root,
            MorphologyPattern(
                verbClass.perfectivePattern,
                "Form I perfective active stem"
            )
        ) ?: return emptyList()

        val base = stemResult.form
        val stem = base.dropLastWhile { it in '\u064B'..'\u065F' || it == '\u0670' }
        if (stem.isEmpty()) return emptyList()

        return slots.map { slot ->
            GeneratedFiniteVerbForm(
                features = FiniteVerbFeatures(
                    aspect = VerbAspect.PERFECTIVE,
                    person = slot.person,
                    gender = slot.gender,
                    number = slot.number
                ),
                surface = if (slot.suffix.isEmpty()) base else stem + slot.suffix
            )
        }
    }
}


/**
 * Sound-root Form I imperfective conjugation across all thirteen slots.
 * Each mood is generated separately; dual and masculine plural endings
 * apply the classical حذف النون rule outside the indicative.
 */
internal object SoundRootFormIImperfectiveConjugator {
    private data class Slot(
        val person: GrammaticalPerson,
        val gender: GrammaticalGender,
        val number: GrammaticalNumber,
        val prefix: String,
        val indicativeEnding: String,
        val nonIndicativeEnding: String
    )

    private val slots = listOf(
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.SINGULAR, "يَ", "ُ", "َ"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.DUAL, "يَ", "َانِ", "َا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.MASCULINE, GrammaticalNumber.PLURAL, "يَ", "ُونَ", "ُوا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.SINGULAR, "تَ", "ُ", "َ"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.DUAL, "تَ", "َانِ", "َا"),
        Slot(GrammaticalPerson.THIRD, GrammaticalGender.FEMININE, GrammaticalNumber.PLURAL, "يَ", "ْنَ", "ْنَ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.MASCULINE, GrammaticalNumber.SINGULAR, "تَ", "ُ", "َ"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.COMMON, GrammaticalNumber.DUAL, "تَ", "َانِ", "َا"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.MASCULINE, GrammaticalNumber.PLURAL, "تَ", "ُونَ", "ُوا"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.FEMININE, GrammaticalNumber.SINGULAR, "تَ", "ِينَ", "ِي"),
        Slot(GrammaticalPerson.SECOND, GrammaticalGender.FEMININE, GrammaticalNumber.PLURAL, "تَ", "ْنَ", "ْنَ"),
        Slot(GrammaticalPerson.FIRST, GrammaticalGender.COMMON, GrammaticalNumber.SINGULAR, "أَ", "ُ", "َ"),
        Slot(GrammaticalPerson.FIRST, GrammaticalGender.COMMON, GrammaticalNumber.PLURAL, "نَ", "ُ", "َ")
    )

    fun generate(root: String, verbClass: FormIClass, mood: VerbMood): List<GeneratedFiniteVerbForm> {
        require(mood == VerbMood.INDICATIVE || mood == VerbMood.SUBJUNCTIVE || mood == VerbMood.JUSSIVE) {
            "Imperfective conjugation requires indicative, subjunctive, or jussive mood."
        }
        if (MorphologyEngine.classifyRoot(root) != RootClass.SOUND_TRILITERAL) return emptyList()

        val applied = MorphologyEngine.apply(
            root,
            MorphologyPattern(verbClass.imperfectivePattern, "Form I imperfective stem")
        ) ?: return emptyList()

        // The template begins with يَ; remove that prefix and the final mood vowel.
        val templated = applied.form
        if (!templated.startsWith("يَ")) return emptyList()
        val stem = templated.substring(2)
            .dropLastWhile { it in '\u064B'..'\u065F' || it == '\u0670' }
        if (stem.isEmpty()) return emptyList()

        return slots.map { slot ->
            val ending = when (mood) {
                VerbMood.INDICATIVE -> slot.indicativeEnding
                VerbMood.SUBJUNCTIVE, VerbMood.JUSSIVE -> slot.nonIndicativeEnding
                VerbMood.NONE -> error("Mood was validated above.")
            }
            GeneratedFiniteVerbForm(
                features = FiniteVerbFeatures(
                    aspect = VerbAspect.IMPERFECTIVE,
                    person = slot.person,
                    gender = slot.gender,
                    number = slot.number,
                    mood = mood
                ),
                surface = slot.prefix + stem + ending
            )
        }
    }
}


/**
 * Sound-root Form I imperative (فِعْلُ الْأَمْرِ).
 * The five second-person forms are derived from the selected imperfective
 * class. Hamzat al-waṣl takes ḍamma when the imperfective عين is ḍamma,
 * otherwise kasra. This remains a generated template, not lexical proof.
 */
internal object SoundRootFormIImperativeConjugator {
    private data class Slot(
        val gender: GrammaticalGender,
        val number: GrammaticalNumber,
        val suffix: String
    )

    private val slots = listOf(
        Slot(GrammaticalGender.MASCULINE, GrammaticalNumber.SINGULAR, "ْ"),
        Slot(GrammaticalGender.COMMON, GrammaticalNumber.DUAL, "َا"),
        Slot(GrammaticalGender.MASCULINE, GrammaticalNumber.PLURAL, "ُوا"),
        Slot(GrammaticalGender.FEMININE, GrammaticalNumber.SINGULAR, "ِي"),
        Slot(GrammaticalGender.FEMININE, GrammaticalNumber.PLURAL, "ْنَ")
    )

    fun generate(root: String, verbClass: FormIClass): List<GeneratedFiniteVerbForm> {
        if (MorphologyEngine.classifyRoot(root) != RootClass.SOUND_TRILITERAL) return emptyList()

        val applied = MorphologyEngine.apply(
            root,
            MorphologyPattern(verbClass.imperfectivePattern, "Form I imperative derivation stem")
        ) ?: return emptyList()

        val templated = applied.form
        if (!templated.startsWith("يَ")) return emptyList()
        val stem = templated.substring(2)
            .dropLastWhile { it in '\u064B'..'\u065F' || it == '\u0670' }
        if (stem.isEmpty()) return emptyList()

        val hamzatAlWasl = if (verbClass.imperfectivePattern.contains("عُ")) "اُ" else "اِ"

        return slots.map { slot ->
            GeneratedFiniteVerbForm(
                features = FiniteVerbFeatures(
                    aspect = VerbAspect.IMPERATIVE,
                    person = GrammaticalPerson.SECOND,
                    gender = slot.gender,
                    number = slot.number
                ),
                surface = hamzatAlWasl + stem + slot.suffix
            )
        }
    }
}


/** A generated non-finite form; case endings are supplied by syntax, not this pattern. */
internal data class GeneratedParticipleForm(
    val kind: PatternKind,
    val surface: String,
    val evidence: PatternEvidence = PatternEvidence.GENERATED_TEMPLATE_ONLY
)

/**
 * Form I participles for sound triliteral roots:
 * active فَاعِل and passive مَفْعُول.
 *
 * The returned surfaces omit syntactic case endings (إِعْرَاب); they are
 * pattern outputs, not claims that a corresponding lexical sense is attested.
 */
internal object SoundRootFormIParticipleGenerator {
    fun generate(root: String): List<GeneratedParticipleForm> {
        if (MorphologyEngine.classifyRoot(root) != RootClass.SOUND_TRILITERAL) {
            return emptyList()
        }

        val active = MorphologyEngine.apply(
            root,
            MorphologyPattern("فَاعِل", "Form I active participle pattern")
        ) ?: return emptyList()

        val passive = MorphologyEngine.apply(
            root,
            MorphologyPattern("مَفْعُول", "Form I passive participle pattern")
        ) ?: return emptyList()

        return listOf(
            GeneratedParticipleForm(PatternKind.ACTIVE_PARTICIPLE, active.form),
            GeneratedParticipleForm(PatternKind.PASSIVE_PARTICIPLE, passive.form)
        )
    }
}
