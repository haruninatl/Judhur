package com.judhur.app

/**
 * Manually curated starter word-study set for Qur'an 112:1–4, 113:1–5, 114:1–6, 108:1–3, 103:1–3, and selected words from 111:1–3.
 *
 * Word-level grammar and root assignments checked against the Quranic Arabic
 * Corpus (https://corpus.quran.com/wordbyword.jsp?chapter=112&verse=1) and its
 * word-by-word analyses for verses 2–4. Al-Kawthar's text is checked against Quran.com;
 * its concise lexical notes are manually curated. No root is assigned to pronouns,
 * particles, or the divine proper name in this study set.
 * This app's short glosses are study aids, not a full Qur'an translation.
 * A null root means no triliteral root is assigned for this token in this set.
 */
internal data class QuranWordStudyEntry(
    val reference: String,
    val arabic: String,
    val gloss: String,
    val root: String?,
    val grammar: String
) {
    /**
     * Provenance is separated by what was actually checked:
     * the first three surahs use Quranic Arabic Corpus word analysis, while
     * Al-Kawthar and Al-Asr notes are manually curated. English glosses are
     * concise app-authored study aids, not copied translations.
     */
    val sourceNote: String
        get() = when (reference.substringBefore(":")) {
            "112", "113", "114" ->
                "Root/grammar cross-check: Quranic Arabic Corpus. English gloss: app-authored study aid."
            "108", "103" ->
                "Lexical/grammar note: manually curated. Verse text checked against Quran.com. English gloss: app-authored study aid."
            "1", "111" ->
                "Root/grammar cross-check: Quranic Arabic Corpus. English gloss: app-authored study aid."
            else -> "Source not yet recorded; entry requires review."
        }
}

internal val starterQuranWordStudy = listOf(
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "قُلْ",
        gloss = "Say",
        root = "قول",
        grammar = "فعل أمر؛ للمخاطب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "هُوَ",
        gloss = "He",
        root = null,
        grammar = "ضمير منفصل؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "ٱللَّهُ",
        gloss = "Allah",
        root = null,
        grammar = "اسم الجلالة؛ اسم علم مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "أَحَدٌ",
        gloss = "The One",
        root = "أحد",
        grammar = "اسم نكرة مذكر مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:2 · سورة الإخلاص",
        arabic = "ٱللَّهُ",
        gloss = "Allah",
        root = null,
        grammar = "اسم الجلالة؛ اسم علم مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:2 · سورة الإخلاص",
        arabic = "ٱلصَّمَدُ",
        gloss = "The Eternal Refuge",
        root = "صمد",
        grammar = "اسم معرف؛ مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "لَمْ",
        gloss = "Not",
        root = null,
        grammar = "حرف نفي وجزم"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "يَلِدْ",
        gloss = "He begets",
        root = "ولد",
        grammar = "فعل مضارع مجزوم؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "وَلَمْ",
        gloss = "And not",
        root = null,
        grammar = "واو عطف + حرف نفي وجزم"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "يُولَدْ",
        gloss = "He is born",
        root = "ولد",
        grammar = "فعل مضارع مبني للمجهول مجزوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "وَلَمْ",
        gloss = "And not",
        root = null,
        grammar = "واو عطف + حرف نفي"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "يَكُنْ",
        gloss = "Is",
        root = "كون",
        grammar = "فعل مضارع مجزوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "لَهُۥ",
        gloss = "For Him",
        root = null,
        grammar = "لام جر + ضمير متصل للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "كُفُوًا",
        gloss = "An equal",
        root = "كفأ",
        grammar = "اسم نكرة مذكر منصوب"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "أَحَدٌۢ",
        gloss = "Anyone",
        root = "أحد",
        grammar = "اسم نكرة مذكر مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "113:1 · سورة الفلق",
        arabic = "قُلْ",
        gloss = "Say",
        root = "قول",
        grammar = "فعل أمر؛ للمخاطب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "113:1 · سورة الفلق",
        arabic = "أَعُوذُ",
        gloss = "I seek refuge",
        root = "عوذ",
        grammar = "فعل مضارع مرفوع؛ للمتكلم المفرد"
    ),
    QuranWordStudyEntry(
        reference = "113:1 · سورة الفلق",
        arabic = "بِرَبِّ",
        gloss = "In the Lord",
        root = "ربب",
        grammar = "باء الجر + اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "113:1 · سورة الفلق",
        arabic = "ٱلْفَلَقِ",
        gloss = "The daybreak",
        root = "فلق",
        grammar = "اسم معرف؛ مجرور"
    ),
    QuranWordStudyEntry(
        reference = "113:2 · سورة الفلق",
        arabic = "مِن",
        gloss = "From",
        root = null,
        grammar = "حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "113:2 · سورة الفلق",
        arabic = "شَرِّ",
        gloss = "The evil",
        root = "شرر",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "113:2 · سورة الفلق",
        arabic = "مَا",
        gloss = "Whatever",
        root = null,
        grammar = "اسم موصول"
    ),
    QuranWordStudyEntry(
        reference = "113:2 · سورة الفلق",
        arabic = "خَلَقَ",
        gloss = "He created",
        root = "خلق",
        grammar = "فعل ماضٍ؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "113:3 · سورة الفلق",
        arabic = "وَمِن",
        gloss = "And from",
        root = null,
        grammar = "واو عطف + حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "113:3 · سورة الفلق",
        arabic = "شَرِّ",
        gloss = "The evil",
        root = "شرر",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "113:3 · سورة الفلق",
        arabic = "غَاسِقٍ",
        gloss = "Darkness / night",
        root = "غسق",
        grammar = "اسم نكرة مذكر مجرور"
    ),
    QuranWordStudyEntry(
        reference = "113:3 · سورة الفلق",
        arabic = "إِذَا",
        gloss = "When",
        root = null,
        grammar = "ظرف زمان"
    ),
    QuranWordStudyEntry(
        reference = "113:3 · سورة الفلق",
        arabic = "وَقَبَ",
        gloss = "It settles / grows dark",
        root = "وقب",
        grammar = "فعل ماضٍ؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "113:4 · سورة الفلق",
        arabic = "وَمِن",
        gloss = "And from",
        root = null,
        grammar = "واو عطف + حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "113:4 · سورة الفلق",
        arabic = "شَرِّ",
        gloss = "The evil",
        root = "شرر",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "113:4 · سورة الفلق",
        arabic = "ٱلنَّفَّاثَاتِ",
        gloss = "Those who blow",
        root = "نفث",
        grammar = "اسم فاعل مؤنث جمع؛ معرف ومجرور"
    ),
    QuranWordStudyEntry(
        reference = "113:4 · سورة الفلق",
        arabic = "فِي",
        gloss = "In",
        root = null,
        grammar = "حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "113:4 · سورة الفلق",
        arabic = "ٱلْعُقَدِ",
        gloss = "The knots",
        root = "عقد",
        grammar = "اسم جمع معرف؛ مجرور"
    ),
    QuranWordStudyEntry(
        reference = "113:5 · سورة الفلق",
        arabic = "وَمِن",
        gloss = "And from",
        root = null,
        grammar = "واو عطف + حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "113:5 · سورة الفلق",
        arabic = "شَرِّ",
        gloss = "The evil",
        root = "شرر",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "113:5 · سورة الفلق",
        arabic = "حَاسِدٍ",
        gloss = "An envier",
        root = "حسد",
        grammar = "اسم فاعل نكرة مذكر مجرور"
    ),
    QuranWordStudyEntry(
        reference = "113:5 · سورة الفلق",
        arabic = "إِذَا",
        gloss = "When",
        root = null,
        grammar = "ظرف زمان"
    ),
    QuranWordStudyEntry(
        reference = "113:5 · سورة الفلق",
        arabic = "حَسَدَ",
        gloss = "He envies",
        root = "حسد",
        grammar = "فعل ماضٍ؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "114:1 · سورة الناس",
        arabic = "قُلْ",
        gloss = "Say",
        root = "قول",
        grammar = "فعل أمر؛ للمخاطب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "114:1 · سورة الناس",
        arabic = "أَعُوذُ",
        gloss = "I seek refuge",
        root = "عوذ",
        grammar = "فعل مضارع مرفوع؛ للمتكلم المفرد"
    ),
    QuranWordStudyEntry(
        reference = "114:1 · سورة الناس",
        arabic = "بِرَبِّ",
        gloss = "In the Lord",
        root = "ربب",
        grammar = "باء الجر + اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "114:1 · سورة الناس",
        arabic = "ٱلنَّاسِ",
        gloss = "Mankind",
        root = "أنس",
        grammar = "اسم معرف؛ مجرور بالإضافة"
    ),
    QuranWordStudyEntry(
        reference = "114:2 · سورة الناس",
        arabic = "مَلِكِ",
        gloss = "King",
        root = "ملك",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "114:2 · سورة الناس",
        arabic = "ٱلنَّاسِ",
        gloss = "Mankind",
        root = "أنس",
        grammar = "اسم معرف؛ مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:3 · سورة الناس",
        arabic = "إِلَٰهِ",
        gloss = "God",
        root = "أله",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "114:3 · سورة الناس",
        arabic = "ٱلنَّاسِ",
        gloss = "Mankind",
        root = "أنس",
        grammar = "اسم معرف؛ مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:4 · سورة الناس",
        arabic = "مِن",
        gloss = "From",
        root = null,
        grammar = "حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "114:4 · سورة الناس",
        arabic = "شَرِّ",
        gloss = "The evil",
        root = "شرر",
        grammar = "اسم مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:4 · سورة الناس",
        arabic = "ٱلْوَسْوَاسِ",
        gloss = "The whisperer / whispering",
        root = "وسوس",
        grammar = "اسم معرف؛ مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:4 · سورة الناس",
        arabic = "ٱلْخَنَّاسِ",
        gloss = "The one who withdraws",
        root = "خنس",
        grammar = "صيغة مبالغة؛ اسم معرف ومجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:5 · سورة الناس",
        arabic = "ٱلَّذِي",
        gloss = "Who",
        root = null,
        grammar = "اسم موصول للمفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "114:5 · سورة الناس",
        arabic = "يُوَسْوِسُ",
        gloss = "Whispers",
        root = "وسوس",
        grammar = "فعل مضارع مرفوع؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "114:5 · سورة الناس",
        arabic = "فِي",
        gloss = "In",
        root = null,
        grammar = "حرف جر"
    ),
    QuranWordStudyEntry(
        reference = "114:5 · سورة الناس",
        arabic = "صُدُورِ",
        gloss = "Chests",
        root = "صدر",
        grammar = "جمع تكسير؛ مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "114:5 · سورة الناس",
        arabic = "ٱلنَّاسِ",
        gloss = "Mankind",
        root = "أنس",
        grammar = "اسم معرف؛ مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:6 · سورة الناس",
        arabic = "مِنَ",
        gloss = "From / among",
        root = null,
        grammar = "حرف جر؛ حُرِّكت النون بالكسر للتخلص من التقاء الساكنين"
    ),
    QuranWordStudyEntry(
        reference = "114:6 · سورة الناس",
        arabic = "ٱلْجِنَّةِ",
        gloss = "The jinn",
        root = "جنن",
        grammar = "اسم جمع معرف؛ مجرور"
    ),
    QuranWordStudyEntry(
        reference = "114:6 · سورة الناس",
        arabic = "وَٱلنَّاسِ",
        gloss = "And mankind",
        root = "أنس",
        grammar = "واو عطف + اسم معرف مجرور معطوف"
    ),
    QuranWordStudyEntry(
        reference = "108:1 · سورة الكوثر",
        arabic = "إِنَّآ",
        gloss = "Indeed, We",
        root = null,
        grammar = "إِنَّ: حرف توكيد ونصب؛ نا: ضمير متصل في محل نصب اسم إنَّ"
    ),
    QuranWordStudyEntry(
        reference = "108:1 · سورة الكوثر",
        arabic = "أَعْطَيْنَـٰكَ",
        gloss = "We granted you",
        root = "عطي",
        grammar = "فعل ماضٍ؛ نا ضمير متصل في محل رفع فاعل؛ والكاف ضمير متصل في محل نصب مفعول به"
    ),
    QuranWordStudyEntry(
        reference = "108:1 · سورة الكوثر",
        arabic = "ٱلْكَوْثَرَ",
        gloss = "Al-Kawthar; abundant goodness",
        root = "كثر",
        grammar = "اسم إنَّ مؤخر منصوب"
    ),
    QuranWordStudyEntry(
        reference = "108:2 · سورة الكوثر",
        arabic = "فَصَلِّ",
        gloss = "So pray",
        root = "صلو",
        grammar = "الفاء للتفريع؛ فعل أمر مبني على حذف حرف العلة؛ والفاعل ضمير مستتر وجوبًا تقديره أنت"
    ),
    QuranWordStudyEntry(
        reference = "108:2 · سورة الكوثر",
        arabic = "لِرَبِّكَ",
        gloss = "To your Lord",
        root = "ربب",
        grammar = "لام الجر + ربِّ اسم مجرور وهو مضاف؛ والكاف ضمير متصل في محل جر مضاف إليه"
    ),
    QuranWordStudyEntry(
        reference = "108:2 · سورة الكوثر",
        arabic = "وَٱنْحَرْ",
        gloss = "And sacrifice",
        root = "نحر",
        grammar = "الواو للعطف؛ فعل أمر مبني على السكون؛ والفاعل ضمير مستتر وجوبًا تقديره أنت"
    ),
    QuranWordStudyEntry(
        reference = "108:3 · سورة الكوثر",
        arabic = "إِنَّ",
        gloss = "Indeed",
        root = null,
        grammar = "حرف توكيد ونصب"
    ),
    QuranWordStudyEntry(
        reference = "108:3 · سورة الكوثر",
        arabic = "شَانِئَكَ",
        gloss = "Your hater / enemy",
        root = "شنأ",
        grammar = "اسم إنَّ منصوب وهو مضاف؛ والكاف ضمير متصل في محل جر مضاف إليه"
    ),
    QuranWordStudyEntry(
        reference = "108:3 · سورة الكوثر",
        arabic = "هُوَ",
        gloss = "He",
        root = null,
        grammar = "ضمير فصل على أحد أوجه الإعراب"
    ),
    QuranWordStudyEntry(
        reference = "108:3 · سورة الكوثر",
        arabic = "ٱلْأَبْتَرُ",
        gloss = "The one cut off",
        root = "بتر",
        grammar = "خبر إنَّ مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "103:1 · سورة العصر",
        arabic = "وَٱلْعَصْرِ",
        gloss = "By time",
        root = "عصر",
        grammar = "واو القسم + اسم مجرور بواو القسم"
    ),
    QuranWordStudyEntry(
        reference = "103:2 · سورة العصر",
        arabic = "إِنَّ",
        gloss = "Indeed",
        root = null,
        grammar = "حرف توكيد ونصب"
    ),
    QuranWordStudyEntry(
        reference = "103:2 · سورة العصر",
        arabic = "ٱلْإِنسَـٰنَ",
        gloss = "The human being",
        root = "أنس",
        grammar = "اسم إنَّ منصوب"
    ),
    QuranWordStudyEntry(
        reference = "103:2 · سورة العصر",
        arabic = "لَفِى",
        gloss = "Surely in",
        root = null,
        grammar = "لام التوكيد المزحلقة + حرف الجر في"
    ),
    QuranWordStudyEntry(
        reference = "103:2 · سورة العصر",
        arabic = "خُسْرٍ",
        gloss = "Loss",
        root = "خسر",
        grammar = "اسم مجرور بفي؛ نكرة"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "إِلَّا",
        gloss = "Except",
        root = null,
        grammar = "أداة استثناء"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "ٱلَّذِينَ",
        gloss = "Those who",
        root = null,
        grammar = "اسم موصول لجمع المذكر"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "ءَامَنُوا۟",
        gloss = "They believed",
        root = "أمن",
        grammar = "فعل ماضٍ؛ مزيد بالهمزة؛ واو الجماعة فاعل"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "وَعَمِلُوا۟",
        gloss = "And they did",
        root = "عمل",
        grammar = "الواو للعطف؛ فعل ماضٍ؛ واو الجماعة فاعل"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "ٱلصَّـٰلِحَـٰتِ",
        gloss = "Righteous deeds",
        root = "صلح",
        grammar = "مفعول به منصوب؛ وعلامة نصبه الكسرة نيابة عن الفتحة لأنه جمع مؤنث سالم"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "وَتَوَاصَوْا۟",
        gloss = "And they urged one another",
        root = "وصي",
        grammar = "الواو للعطف؛ فعل ماضٍ على وزن تفاعل؛ واو الجماعة فاعل"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "بِٱلْحَقِّ",
        gloss = "To the truth",
        root = "حقق",
        grammar = "الباء حرف جر؛ الحق اسم مجرور"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "وَتَوَاصَوْا۟",
        gloss = "And they urged one another",
        root = "وصي",
        grammar = "الواو للعطف؛ فعل ماضٍ على وزن تفاعل؛ واو الجماعة فاعل"
    ),
    QuranWordStudyEntry(
        reference = "103:3 · سورة العصر",
        arabic = "بِٱلصَّبْرِ",
        gloss = "To patience",
        root = "صبر",
        grammar = "الباء حرف جر؛ الصبر اسم مجرور"
    ),
    QuranWordStudyEntry(
        reference = "1:1 · سورة الفاتحة",
        arabic = "بِسْمِ",
        gloss = "In the name",
        root = "سمو",
        grammar = "باء الجر + اسم مجرور؛ والجار والمجرور متعلقان بمحذوف"
    ),
    QuranWordStudyEntry(
        reference = "1:1 · سورة الفاتحة",
        arabic = "اللَّهِ",
        gloss = "Allah",
        root = null,
        grammar = "لفظ الجلالة؛ مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "1:1 · سورة الفاتحة",
        arabic = "الرَّحْمَٰنِ",
        gloss = "The Entirely Merciful",
        root = "رحم",
        grammar = "صفة مجرورة؛ صيغة مبالغة على وزن فَعْلَان"
    ),
    QuranWordStudyEntry(
        reference = "1:1 · سورة الفاتحة",
        arabic = "الرَّحِيمِ",
        gloss = "The Especially Merciful",
        root = "رحم",
        grammar = "صفة مجرورة؛ على وزن فَعِيل"
    ),
    QuranWordStudyEntry(
        reference = "1:2 · سورة الفاتحة",
        arabic = "الْحَمْدُ",
        gloss = "All praise",
        root = "حمد",
        grammar = "مبتدأ مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "1:2 · سورة الفاتحة",
        arabic = "لِلَّهِ",
        gloss = "Belongs to Allah",
        root = null,
        grammar = "لام الجر + لفظ الجلالة مجرور؛ والجار والمجرور خبر"
    ),
    QuranWordStudyEntry(
        reference = "1:2 · سورة الفاتحة",
        arabic = "رَبِّ",
        gloss = "Lord",
        root = "ربب",
        grammar = "اسم مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "1:2 · سورة الفاتحة",
        arabic = "الْعَالَمِينَ",
        gloss = "The worlds",
        root = "علم",
        grammar = "مضاف إليه مجرور؛ جمع مذكر سالم"
    ),
    QuranWordStudyEntry(
        reference = "1:3 · سورة الفاتحة",
        arabic = "الرَّحْمَٰنِ",
        gloss = "The Entirely Merciful",
        root = "رحم",
        grammar = "صفة مجرورة"
    ),
    QuranWordStudyEntry(
        reference = "1:3 · سورة الفاتحة",
        arabic = "الرَّحِيمِ",
        gloss = "The Especially Merciful",
        root = "رحم",
        grammar = "صفة مجرورة"
    ),
    QuranWordStudyEntry(
        reference = "1:4 · سورة الفاتحة",
        arabic = "مَالِكِ",
        gloss = "Master / Owner",
        root = "ملك",
        grammar = "مضاف إليه مجرور؛ اسم فاعل"
    ),
    QuranWordStudyEntry(
        reference = "1:4 · سورة الفاتحة",
        arabic = "يَوْمِ",
        gloss = "The Day",
        root = null,
        grammar = "مضاف إليه مجرور؛ مضاف"
    ),
    QuranWordStudyEntry(
        reference = "1:4 · سورة الفاتحة",
        arabic = "الدِّينِ",
        gloss = "Judgment / Recompense",
        root = "دين",
        grammar = "مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "1:5 · سورة الفاتحة",
        arabic = "إِيَّاكَ",
        gloss = "You alone",
        root = null,
        grammar = "ضمير منفصل مبني في محل نصب مفعول به مقدم"
    ),
    QuranWordStudyEntry(
        reference = "1:5 · سورة الفاتحة",
        arabic = "نَعْبُدُ",
        gloss = "We worship",
        root = "عبد",
        grammar = "فعل مضارع مرفوع؛ والفاعل ضمير مستتر تقديره نحن"
    ),
    QuranWordStudyEntry(
        reference = "1:5 · سورة الفاتحة",
        arabic = "وَإِيَّاكَ",
        gloss = "And You alone",
        root = null,
        grammar = "الواو عاطفة + ضمير منفصل في محل نصب مفعول به مقدم"
    ),
    QuranWordStudyEntry(
        reference = "1:5 · سورة الفاتحة",
        arabic = "نَسْتَعِينُ",
        gloss = "We ask for help",
        root = "عون",
        grammar = "فعل مضارع مرفوع؛ من استعان يستعين؛ والفاعل نحن"
    ),
    QuranWordStudyEntry(
        reference = "1:6 · سورة الفاتحة",
        arabic = "اهْدِنَا",
        gloss = "Guide us",
        root = "هدي",
        grammar = "فعل أمر؛ والفاعل ضمير مستتر تقديره أنت؛ ونا مفعول به"
    ),
    QuranWordStudyEntry(
        reference = "1:6 · سورة الفاتحة",
        arabic = "الصِّرَاطَ",
        gloss = "The path",
        root = "صرط",
        grammar = "مفعول به ثانٍ منصوب"
    ),
    QuranWordStudyEntry(
        reference = "1:6 · سورة الفاتحة",
        arabic = "الْمُسْتَقِيمَ",
        gloss = "Straight",
        root = "قوم",
        grammar = "صفة منصوبة؛ اسم فاعل من استقام"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "صِرَاطَ",
        gloss = "The path",
        root = "صرط",
        grammar = "بدل أو عطف بيان منصوب؛ وهو مضاف"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "الَّذِينَ",
        gloss = "Those who",
        root = null,
        grammar = "اسم موصول مبني في محل جر مضاف إليه"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "أَنْعَمْتَ",
        gloss = "You bestowed favor",
        root = "نعم",
        grammar = "فعل ماضٍ؛ والتاء ضمير متصل في محل رفع فاعل"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "غَيْرِ",
        gloss = "Not / other than",
        root = null,
        grammar = "بدل أو صفة مجرورة؛ وهو مضاف"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "الْمَغْضُوبِ",
        gloss = "Those who incurred wrath",
        root = "غضب",
        grammar = "اسم مفعول مجرور"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "عَلَيْهِمْ",
        gloss = "Upon them",
        root = null,
        grammar = "على حرف جر + هم ضمير متصل في محل جر"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "وَلَا",
        gloss = "And not",
        root = null,
        grammar = "الواو عاطفة + لا النافية"
    ),
    QuranWordStudyEntry(
        reference = "1:7 · سورة الفاتحة",
        arabic = "الضَّالِّينَ",
        gloss = "Those who are astray",
        root = "ضلل",
        grammar = "اسم فاعل جمع مذكر سالم؛ مجرور بالياء"
    )

    ,
    QuranWordStudyEntry(
        reference = "111:1 · سورة المسد",
        arabic = "تَبَّتْ",
        gloss = "Perished",
        root = "تبب",
        grammar = "فعل ماضٍ؛ والتاء للتأنيث الساكنة"
    ),
    QuranWordStudyEntry(
        reference = "111:1 · سورة المسد",
        arabic = "يَدَآ",
        gloss = "The two hands",
        root = null,
        grammar = "اسم مثنى مؤنث مرفوع بالألف؛ وهو مضاف"
    ),
    QuranWordStudyEntry(
        reference = "111:1 · سورة المسد",
        arabic = "أَبِى",
        gloss = "Of Abu",
        root = null,
        grammar = "اسم مجرور بالياء؛ وهو مضاف"
    ),
    QuranWordStudyEntry(
        reference = "111:1 · سورة المسد",
        arabic = "لَهَبٍۢ",
        gloss = "Lahab",
        root = null,
        grammar = "مضاف إليه مجرور"
    ),
    QuranWordStudyEntry(
        reference = "111:1 · سورة المسد",
        arabic = "وَتَبَّ",
        gloss = "And he perished",
        root = "تبب",
        grammar = "الواو عاطفة + فعل ماضٍ؛ والفاعل ضمير مستتر تقديره هو"
    )

    ,
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "مَآ",
        gloss = "Not",
        root = null,
        grammar = "ما نافية لا محل لها من الإعراب"
    ),
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "أَغْنَىٰ",
        gloss = "It availed / benefited",
        root = "غني",
        grammar = "فعل ماضٍ؛ مزيد بالهمزة على وزن أفعل؛ والفاعل ما بعده"
    ),
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "عَنْهُ",
        gloss = "From him",
        root = null,
        grammar = "عن حرف جر؛ والهاء ضمير متصل في محل جر"
    ),
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "مَالُهُۥ",
        gloss = "His wealth",
        root = "مول",
        grammar = "فاعل مرفوع؛ وهو مضاف والهاء مضاف إليه"
    ),
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "وَمَا",
        gloss = "And what",
        root = null,
        grammar = "الواو عاطفة؛ وما اسم موصول بمعنى الذي"
    ),
    QuranWordStudyEntry(
        reference = "111:2 · سورة المسد",
        arabic = "كَسَبَ",
        gloss = "He earned",
        root = "كسب",
        grammar = "فعل ماضٍ؛ والفاعل ضمير مستتر تقديره هو؛ والجملة صلة الموصول"
    )

    ,
    QuranWordStudyEntry(
        reference = "111:3 · سورة المسد",
        arabic = "سَيَصْلَىٰ",
        gloss = "He will burn / be burnt",
        root = "صلي",
        grammar = "السين للاستقبال؛ فعل مضارع مرفوع؛ والفاعل ضمير مستتر تقديره هو"
    ),
    QuranWordStudyEntry(
        reference = "111:3 · سورة المسد",
        arabic = "نَارًا",
        gloss = "A Fire",
        root = "نور",
        grammar = "مفعول به منصوب؛ اسم مؤنث نكرة"
    ),
    QuranWordStudyEntry(
        reference = "111:3 · سورة المسد",
        arabic = "ذَاتَ",
        gloss = "Possessing / having",
        root = null,
        grammar = "نعت منصوب لـ نارًا؛ وهو مضاف"
    ),
    QuranWordStudyEntry(
        reference = "111:3 · سورة المسد",
        arabic = "لَهَبٍ",
        gloss = "Flame",
        root = "لهب",
        grammar = "مضاف إليه مجرور"
    )

)

/**
 * Creates recall cards only for selected verses. Each card retains the verse
 * reference in its question so progress keys remain stable and unambiguous.
 */
internal fun buildQuranWordStudyPrompts(selectedReferences: Set<String>): List<StudyPrompt> =
    starterQuranWordStudy
        .filter { it.reference in selectedReferences }
        .flatMap { entry ->
            buildList {
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD MEANING",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.gloss,
                        detail = "Word-by-word study gloss; compare it with the whole verse. ${entry.sourceNote}"
                    )
                )
                if (entry.root != null) {
                    add(
                        StudyPrompt(
                            kind = "QUR'AN WORD ROOT",
                            question = "${entry.reference} · ${entry.arabic}",
                            answer = entry.root,
                            detail = "Curated root assignment. ${entry.sourceNote}"
                        )
                    )
                }
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD GRAMMAR",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.grammar,
                        detail = "Concise morphology/grammar note; not a full i'rab analysis. ${entry.sourceNote}"
                    )
                )
            }
        }


/** Qur'anic word occurrences already reviewed in the curated word-study bank. */
internal fun quranOccurrencesForRoot(root: String): List<QuranWordStudyEntry> =
    starterQuranWordStudy
        .filter { it.root == root }
        .distinctBy { it.reference to it.arabic }
