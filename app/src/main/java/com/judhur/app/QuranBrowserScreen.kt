package com.judhur.app

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val QuranBrowserPurple = Color(0xFF7050A8)
private val QuranBrowserDeep = Color(0xFF4D347B)
private val QuranBrowserMuted = Color(0xFF777180)
private val QuranBrowserPale = Color(0xFFF0EAF8)

private fun morphologyTagLabel(tag: String): String = when (tag.trim()) {
    "N" -> "Noun"; "V" -> "Verb"; "P" -> "Preposition"; "PRON" -> "Pronoun"
    "PN" -> "Proper noun"; "ADJ" -> "Adjective"; "DEM" -> "Demonstrative"
    "REL" -> "Relative pronoun"; "T" -> "Time adverb"; "LOC" -> "Location adverb"
    "CONJ" -> "Conjunction"; "DET" -> "Determiner"; "NEG" -> "Negative particle"
    "INTG" -> "Interrogative particle"; "ACC" -> "Accusative particle"
    "VOC" -> "Vocative particle"; "COND" -> "Conditional particle"
    "F" -> "Particle"; "INL" -> "Disjointed letter"
    else -> tag.ifBlank { "Unspecified" }
}

private fun morphologyFeatureLabel(feature: String): String {
    val parts = feature.split(":", limit = 2)
    if (parts.size != 2) return when (feature) {
        "PREFIX" -> "Prefix"; "STEM" -> "Stem"; "SUFFIX" -> "Suffix"
        else -> feature
    }
    val key = parts[0]
    val value = parts[1]
    val label = when (key) {
        "POS" -> morphologyTagLabel(value)
        "ROOT" -> "Root"
        "LEM" -> "Lemma"
        "FORM" -> "Verb form"
        "DERIV" -> "Derived noun type"
        "GEN" -> "Gender: " + when (value) { "M" -> "masculine"; "F" -> "feminine"; else -> value }
        "NUM" -> "Number: " + when (value) { "S" -> "singular"; "D" -> "dual"; "P" -> "plural"; else -> value }
        "CASE" -> "Case: " + when (value) { "NOM" -> "nominative"; "ACC" -> "accusative"; "GEN" -> "genitive"; else -> value }
        "STATE" -> "State: " + when (value) { "DEF" -> "definite"; "INDEF" -> "indefinite"; else -> value }
        "PERSON" -> "Person: " + when (value) { "1" -> "first"; "2" -> "second"; "3" -> "third"; else -> value }
        "MOOD" -> "Mood: " + when (value) { "IND" -> "indicative"; "SUBJ" -> "subjunctive"; "JUS" -> "jussive"; else -> value }
        "VOICE" -> "Voice: " + when (value) { "ACT" -> "active"; "PASS" -> "passive"; else -> value }
        "PRON" -> "Attached pronoun"
        "PREFIX" -> "Prefix"; "SUFFIX" -> "Suffix"
        else -> "$key: $value"
    }
    return "$label ($feature)"
}

@Composable
internal fun QuranBrowserScreen() {
    var query by remember { mutableStateOf("") }
    var expandedSurahs by remember { mutableStateOf(emptySet<String>()) }
    var morphologyMode by remember { mutableStateOf("Root") }
    var morphologyQuery by remember { mutableStateOf("") }
    var morphologyResults by remember { mutableStateOf<List<QuranMorphologyOccurrence>>(emptyList()) }
    var morphologyTotalCount by remember { mutableIntStateOf(0) }
    var morphologyMessage by remember { mutableStateOf("") }
    var morphologyLoading by remember { mutableStateOf(false) }
    var selectedOccurrence by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val surahGroups = remember { quranVersesGroupedBySurah() }
    val normalizedQuery = normalizeArabic(query.trim())
    val matchingGroups = remember(normalizedQuery, surahGroups) {
        if (normalizedQuery.isBlank()) surahGroups.map { it to it }
        else surahGroups.mapNotNull { verses ->
            val first = verses.first()
            val surahName = normalizeArabic(first.reference.substringAfter("·").trim())
            val matchingVerses = verses.filter { verse ->
                normalizeArabic(verse.reference).contains(normalizedQuery) ||
                    normalizeArabic(verse.arabic).contains(normalizedQuery) ||
                    surahName.contains(normalizedQuery)
            }
            if (matchingVerses.isEmpty()) null else verses to matchingVerses
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("الْقُرْآنُ الْكَرِيمُ", color = QuranBrowserDeep, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("The complete Qur'an · 114 surahs · 6,236 ayahs · available offline", color = QuranBrowserMuted, fontSize = 13.sp)

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("QUR'ANIC MORPHOLOGY", color = QuranBrowserPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Find Qur'anic words by their annotated root or lemma.", color = QuranBrowserMuted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = morphologyMode == "Root", onClick = { morphologyMode = "Root"; morphologyResults = emptyList(); morphologyTotalCount = 0; morphologyMessage = "" }, label = { Text("Root · جذر") })
                    FilterChip(selected = morphologyMode == "Lemma", onClick = { morphologyMode = "Lemma"; morphologyResults = emptyList(); morphologyTotalCount = 0; morphologyMessage = "" }, label = { Text("Lemma · لَفْظ") })
                }
                OutlinedTextField(
                    value = morphologyQuery,
                    onValueChange = { morphologyQuery = it; morphologyResults = emptyList(); morphologyTotalCount = 0; morphologyMessage = "" },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(if (morphologyMode == "Root") "Enter an Arabic root" else "Enter an Arabic lemma") },
                    placeholder = { Text(if (morphologyMode == "Root") "كتب" else "كتاب") },
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = {
                        if (!isValidArabicSearchInput(morphologyQuery) || normalizeArabic(morphologyQuery).isBlank()) {
                            morphologyMessage = "Enter Arabic letters only."
                            morphologyResults = emptyList()
                            morphologyTotalCount = 0
                        } else {
                            morphologyLoading = true
                            morphologyMessage = ""
                            morphologyResults = emptyList()
                            morphologyTotalCount = 0
                            scope.launch {
                                try {
                                    val page = withContext(Dispatchers.IO) {
                                        QuranMorphologyRepository.search(context, morphologyMode, morphologyQuery)
                                    }
                                    morphologyResults = page.occurrences
                                    morphologyTotalCount = page.totalCount
                                    morphologyMessage = if (page.totalCount == 0) "No exact $morphologyMode match was found in the corpus." else ""
                                } catch (error: Exception) {
                                    morphologyMessage = if (error is java.io.FileNotFoundException || error is SQLiteException) {
                                        "The morphology database could not be opened. Please check the build."
                                    } else {
                                        "Search failed: ${error.localizedMessage ?: "unknown error"}"
                                    }
                                } finally {
                                    morphologyLoading = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !morphologyLoading,
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (morphologyLoading) "Searching…" else "Search Qur'anic occurrences") }
                Text("Source: Quranic Arabic Corpus v0.4 · morphological annotation, not a translation dictionary.", color = QuranBrowserMuted, fontSize = 11.sp)
                TextButton(onClick = { uriHandler.openUri("https://corpus.quran.com/") }) {
                    Text("Corpus documentation and source")
                }
                if (morphologyMessage.isNotBlank()) Text(morphologyMessage, color = QuranBrowserMuted, fontSize = 12.sp)
                if (morphologyResults.isNotEmpty()) {
                    Text("Showing ${morphologyResults.size} of $morphologyTotalCount occurrences", color = QuranBrowserMuted, fontSize = 12.sp)
                    morphologyResults.forEach { item ->
                        val key = "${item.chapter}:${item.verse}:${item.word}"
                        val verse = remember(item.chapter, item.verse) {
                            starterQuranVerses.firstOrNull { it.reference.startsWith("${item.chapter}:${item.verse} ") }
                        }
                        Column(Modifier.fillMaxWidth().clickable {
                            selectedOccurrence = if (selectedOccurrence == key) null else key
                        }.padding(vertical = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(verse?.reference ?: "${item.chapter}:${item.verse}", color = QuranBrowserDeep, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Word ${item.word} · ${item.segmentCount} segments · POS: ${morphologyTagLabel(item.partOfSpeech ?: "")}", color = QuranBrowserMuted, fontSize = 11.sp)
                                }
                                Text(if (selectedOccurrence == key) "−" else "+", color = QuranBrowserPurple, fontSize = 20.sp)
                            }
                            if (verse != null) {
                                Text(verse.arabic, color = QuranBrowserDeep, fontSize = 20.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            }
                            if (selectedOccurrence == key) {
                                Divider(color = QuranBrowserPale)
                                Text("Root: ${BuckwalterArabic.decode(item.root)}   ·   Lemma: ${BuckwalterArabic.decode(item.lemma)}", color = QuranBrowserDeep, fontSize = 13.sp)
                                Text("Grammatical analysis", color = QuranBrowserPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                item.segments.split("\n").filter { it.isNotBlank() }.forEach { segment ->
                                    val parts = segment.split(" · ", limit = 4)
                                    if (parts.size == 4) {
                                        val form = BuckwalterArabic.decode(parts[1])
                                        val tag = parts[2]
                                        val features = parts[3].split("|").filter { it.isNotBlank() }
                                        val segmentKind = features.firstOrNull { it in listOf("PREFIX", "STEM", "SUFFIX") }
                                            ?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Segment"
                                        val segmentType = "$segmentKind · ${parts[0]}"
                                        Column(
                                            Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text("$segmentType · $form", color = QuranBrowserDeep, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                            Text("Corpus tag: ${morphologyTagLabel(tag)} ($tag)", color = QuranBrowserMuted, fontSize = 11.sp)
                                            features.forEach { feature ->
                                                Text("• ${morphologyFeatureLabel(feature)}", color = QuranBrowserMuted, fontSize = 11.sp)
                                            }
                                        }
                                    } else {
                                        Text(segment, color = QuranBrowserMuted, fontSize = 11.sp)
                                    }
                                }
                                Text(
                                    "These labels describe grammatical annotation; they do not supply a contextual translation.",
                                    color = QuranBrowserMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Divider(color = QuranBrowserPale)
                    }
                    if (morphologyResults.size < morphologyTotalCount) {
                        OutlinedButton(
                            onClick = {
                                morphologyLoading = true
                                scope.launch {
                                    try {
                                        val nextPage = withContext(Dispatchers.IO) {
                                            QuranMorphologyRepository.search(context, morphologyMode, morphologyQuery, morphologyResults.size)
                                        }
                                        morphologyResults = morphologyResults + nextPage.occurrences
                                    } catch (error: Exception) {
                                        morphologyMessage = "Could not load more results: ${error.localizedMessage ?: "unknown error"}"
                                    } finally {
                                        morphologyLoading = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !morphologyLoading,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (morphologyLoading) "Loading…" else "Load next 100")
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it; expandedSurahs = emptySet() },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Find a surah, reference, or Arabic phrase") },
            placeholder = { Text("البقرة  ·  2:255  ·  الْحَمْدُ") },
            shape = RoundedCornerShape(14.dp)
        )
        if (query.isNotBlank()) {
            Text(
                if (matchingGroups.isEmpty()) "No matching surah or ayah found."
                else "${matchingGroups.sumOf { it.second.size }} matching ayahs in ${matchingGroups.size} surahs",
                color = QuranBrowserMuted,
                fontSize = 12.sp
            )
        } else {
            Text("Choose a surah to browse its ayahs.", color = QuranBrowserMuted, fontSize = 13.sp)
        }
        matchingGroups.forEach { group ->
            val allVerses = group.first
            val displayedVerses = if (normalizedQuery.isBlank()) allVerses else group.second
            val first = allVerses.first()
            val surahId = first.reference.substringBefore(":")
            val surahName = first.reference.substringAfter("·").trim()
            val expanded = normalizedQuery.isNotBlank() || surahId in expandedSurahs
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            expandedSurahs = if (surahId in expandedSurahs) expandedSurahs - surahId else expandedSurahs + surahId
                        }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(surahName, color = QuranBrowserDeep, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Surah $surahId · ${allVerses.size} ayahs", color = QuranBrowserMuted, fontSize = 12.sp)
                        }
                        Text(if (expanded) "−" else "+", color = QuranBrowserPurple, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    if (expanded) {
                        displayedVerses.forEach { verse ->
                            Divider(color = QuranBrowserPale)
                            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                                Text(verse.arabic, color = QuranBrowserDeep, fontSize = 24.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                Text(verse.reference, color = QuranBrowserMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
