package com.judhur.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

internal data class QuranMorphologyOccurrence(
    val chapter: Int,
    val verse: Int,
    val word: Int,
    val segmentCount: Int,
    val buckwalter: String,
    val root: String?,
    val lemma: String?,
    val partOfSpeech: String?,
    val segments: String
)

internal data class QuranMorphologySearchPage(val totalCount: Int, val occurrences: List<QuranMorphologyOccurrence>)

internal object QuranMorphologyRepository {
    private const val DATABASE_NAME = "quranic_morphology.db"

    private fun databaseFile(context: Context): File {
        val target = context.getDatabasePath(DATABASE_NAME)
        if (!target.exists()) {
            target.parentFile?.mkdirs()
            context.assets.open(DATABASE_NAME).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return target
    }

    fun search(context: Context, searchType: String, arabicInput: String, offset: Int = 0): QuranMorphologySearchPage {
        val normalized = arabicInput.replace(Regex("[\\u064B-\\u065F\\u0670\\u0640\\u0610-\\u061A\\u06D6-\\u06ED\\s]"), "")
        if (normalized.isBlank()) return QuranMorphologySearchPage(0, emptyList())
        val buckwalter = BuckwalterArabic.encode(normalized)
        if (buckwalter.isBlank()) return QuranMorphologySearchPage(0, emptyList())
        val column = if (searchType == "Root") "root" else "lemma_key"
        val file = databaseFile(context)
        val db = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val totalCount = db.rawQuery("SELECT COUNT(*) FROM quran_word WHERE $column = ?", arrayOf(buckwalter)).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
            val sql = """
                SELECT w.chapter, w.verse, w.word, w.segment_count, w.buckwalter,
                       w.root, w.lemma, w.pos,
                       COALESCE((
                         SELECT GROUP_CONCAT(
                           s.segment || ' · ' || s.form || ' · ' || s.tag || ' · ' || s.features,
                           char(10)
                         )
                         FROM quran_segment s
                         WHERE s.chapter=w.chapter AND s.verse=w.verse AND s.word=w.word
                       ), '')
                FROM quran_word w
                WHERE w.$column = ?
                ORDER BY w.chapter, w.verse, w.word
                LIMIT 100 OFFSET ?
            """.trimIndent()
            db.rawQuery(sql, arrayOf(buckwalter, offset.coerceAtLeast(0).toString())).use { cursor ->
                val results = ArrayList<QuranMorphologyOccurrence>()
                while (cursor.moveToNext()) {
                    results.add(QuranMorphologyOccurrence(
                        cursor.getInt(0), cursor.getInt(1), cursor.getInt(2),
                        cursor.getInt(3), cursor.getString(4), cursor.getString(5),
                        cursor.getString(6), cursor.getString(7), cursor.getString(8)
                    ))
                }
                return QuranMorphologySearchPage(totalCount, results)
            }
        } finally {
            db.close()
        }
    }
}

internal object BuckwalterArabic {
    private val encodeMap = mapOf(
        'ء' to "'", 'آ' to "|", 'أ' to ">", 'ؤ' to "&", 'إ' to "<", 'ئ' to "}",
        'ا' to "A", 'ب' to "b", 'ت' to "t", 'ث' to "v", 'ج' to "j",
        'ح' to "H", 'خ' to "x", 'د' to "d", 'ذ' to "*", 'ر' to "r",
        'ز' to "z", 'س' to "s", 'ش' to "\$", 'ص' to "S", 'ض' to "D",
        'ط' to "T", 'ظ' to "Z", 'ع' to "E", 'غ' to "g", 'ف' to "f",
        'ق' to "q", 'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n",
        'ه' to "h", 'و' to "w", 'ى' to "Y", 'ي' to "y", 'ة' to "p",
        'ٱ' to "{", 'ٰ' to "`"
    )
    private val decodeMap = encodeMap.entries.associate { it.value.single() to it.key } + mapOf(
        'a' to 'َ', 'i' to 'ِ', 'u' to 'ُ',
        'F' to 'ً', 'N' to 'ٌ', 'K' to 'ٍ',
        '~' to 'ّ', 'o' to 'ْ', '`' to 'ٰ'
    )

    fun encode(arabic: String): String = arabic.mapNotNull { encodeMap[it] }.joinToString("")

    fun decode(value: String?): String {
        if (value.isNullOrBlank()) return "—"
        return value.map { decodeMap[it] ?: it }.joinToString("")
    }
}
