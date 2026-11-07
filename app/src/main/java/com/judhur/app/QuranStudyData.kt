package com.judhur.app

/**
 * Small, reviewed Qur'an passage starter set.
 * Arabic text for Al-Fatiha (1:1-7), Al-Ikhlas (112:1-4), Al-Falaq (113:1-5),
 * An-Nas (114:1-6), Al-Kawthar (108:1-3), Al-Masad (111:1-5), and Al-'Asr (103:1-3).
 * Al-Fatiha follows the seven-verse numbering used by this app, with the basmala as 1:1.
 *
 * This screen is for verse recall only; no translation or lexical analysis is
 * inferred here. Add further passages only after checking the text and references.
 */
internal data class QuranVerse(
    val reference: String,
    val arabic: String
)

internal val starterQuranVerses = listOf(
    QuranVerse("1:1 · سورة الفاتحة", "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"),
    QuranVerse("1:2 · سورة الفاتحة", "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ"),
    QuranVerse("1:3 · سورة الفاتحة", "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"),
    QuranVerse("1:4 · سورة الفاتحة", "مَٰلِكِ يَوْمِ ٱلدِّينِ"),
    QuranVerse("1:5 · سورة الفاتحة", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"),
    QuranVerse("1:6 · سورة الفاتحة", "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ"),
    QuranVerse("1:7 · سورة الفاتحة", "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ"),
    QuranVerse("112:1 · سورة الإخلاص", "قُلْ هُوَ ٱللَّهُ أَحَدٌ"),
    QuranVerse("112:2 · سورة الإخلاص", "ٱللَّهُ ٱلصَّمَدُ"),
    QuranVerse("112:3 · سورة الإخلاص", "لَمْ يَلِدْ وَلَمْ يُولَدْ"),
    QuranVerse("112:4 · سورة الإخلاص", "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ"),
    QuranVerse("113:1 · سورة الفلق", "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ"),
    QuranVerse("113:2 · سورة الفلق", "مِن شَرِّ مَا خَلَقَ"),
    QuranVerse("113:3 · سورة الفلق", "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ"),
    QuranVerse("113:4 · سورة الفلق", "وَمِن شَرِّ ٱلنَّفَّاثَاتِ فِي ٱلْعُقَدِ"),
    QuranVerse("113:5 · سورة الفلق", "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ"),
    QuranVerse("114:1 · سورة الناس", "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ"),
    QuranVerse("114:2 · سورة الناس", "مَلِكِ ٱلنَّاسِ"),
    QuranVerse("114:3 · سورة الناس", "إِلَٰهِ ٱلنَّاسِ"),
    QuranVerse("114:4 · سورة الناس", "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ"),
    QuranVerse("114:5 · سورة الناس", "ٱلَّذِي يُوَسْوِسُ فِي صُدُورِ ٱلنَّاسِ"),
    QuranVerse("114:6 · سورة الناس", "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ"),
    QuranVerse("108:1 · سورة الكوثر", "إِنَّآ أَعْطَيْنَـٰكَ ٱلْكَوْثَرَ"),
    QuranVerse("108:2 · سورة الكوثر", "فَصَلِّ لِرَبِّكَ وَٱنْحَرْ"),
    QuranVerse("108:3 · سورة الكوثر", "إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ"),
    QuranVerse("111:1 · سورة المسد", "تَبَّتْ يَدَآ أَبِى لَهَبٍۢ وَتَبَّ"),
    QuranVerse("111:2 · سورة المسد", "مَآ أَغْنَىٰ عَنْهُ مَالُهُۥ وَمَا كَسَبَ"),
    QuranVerse("111:3 · سورة المسد", "سَيَصْلَىٰ نَارًۭا ذَاتَ لَهَبٍۢ"),
    QuranVerse("111:4 · سورة المسد", "وَٱمْرَأَتُهُۥ حَمَّالَةَ ٱلْحَطَبِ"),
    QuranVerse("111:5 · سورة المسد", "فِى جِيدِهَا حَبْلٌۭ مِّن مَّسَدٍۭ"),
    QuranVerse("103:1 · سورة العصر", "وَٱلْعَصْرِ"),
    QuranVerse("103:2 · سورة العصر", "إِنَّ ٱلْإِنسَـٰنَ لَفِى خُسْرٍ"),
    QuranVerse("103:3 · سورة العصر", "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّـٰلِحَـٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ"),
    QuranVerse("105:1 · سورة الفيل", "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَـٰبِ ٱلْفِيلِ"),
    QuranVerse("105:2 · سورة الفيل", "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِى تَضْلِيلٍۢ"),
    QuranVerse("105:3 · سورة الفيل", "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ"),
    QuranVerse("105:4 · سورة الفيل", "تَرْمِيهِم بِحِجَارَةٍۢ مِّن سِجِّيلٍۢ"),
    QuranVerse("105:5 · سورة الفيل", "فَجَعَلَهُمْ كَعَصْفٍۢ مَّأْكُولٍۭ"),
    QuranVerse("106:1 · سورة قريش", "لِإِيلَـٰفِ قُرَيْشٍ"),
    QuranVerse("106:2 · سورة قريش", "إِۦلَـٰفِهِمْ رِحْلَةَ ٱلشِّتَآءِ وَٱلصَّيْفِ"),
    QuranVerse("106:3 · سورة قريش", "فَلْيَعْبُدُوا۟ رَبَّ هَـٰذَا ٱلْبَيْتِ"),
    QuranVerse("106:4 · سورة قريش", "ٱلَّذِىٓ أَطْعَمَهُم مِّن جُوعٍۢ وَءَامَنَهُم مِّنْ خَوْفٍۭ"),
    QuranVerse("107:1 · سورة الماعون", "أَرَءَيْتَ ٱلَّذِى يُكَذِّبُ بِٱلدِّينِ"),
    QuranVerse("107:2 · سورة الماعون", "فَذَٰلِكَ ٱلَّذِى يَدُعُّ ٱلْيَتِيمَ"),
    QuranVerse("107:3 · سورة الماعون", "وَلَا يَحُضُّ عَلَىٰ طَعَامِ ٱلْمِسْكِينِ"),
    QuranVerse("107:4 · سورة الماعون", "فَوَيْلٌۭ لِّلْمُصَلِّينَ"),
    QuranVerse("107:5 · سورة الماعون", "ٱلَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ"),
    QuranVerse("107:6 · سورة الماعون", "ٱلَّذِينَ هُمْ يُرَآءُونَ"),
    QuranVerse("107:7 · سورة الماعون", "وَيَمْنَعُونَ ٱلْمَاعُونَ")
)

/** Keeps the reviewed verse bank grouped in its authored surah order. */
internal fun quranVersesGroupedBySurah(): List<List<QuranVerse>> =
    starterQuranVerses.groupBy { it.reference.substringBefore(":") }.values.toList()

internal fun buildQuranStudyPrompts(selectedReferences: Set<String>): List<StudyPrompt> =
    starterQuranVerses
        .filter { it.reference in selectedReferences }
        .map { verse ->
            StudyPrompt(
                kind = "QUR'AN VERSE",
                question = verse.reference,
                answer = verse.arabic,
                detail = "Recite this verse from memory, then compare the Arabic text."
            )
        }
