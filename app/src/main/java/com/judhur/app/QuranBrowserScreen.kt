package com.judhur.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val QuranBrowserPurple = Color(0xFF7050A8)
private val QuranBrowserDeep = Color(0xFF4D347B)
private val QuranBrowserMuted = Color(0xFF777180)
private val QuranBrowserPale = Color(0xFFF0EAF8)

@Composable
internal fun QuranBrowserScreen() {
    var query by remember { mutableStateOf("") }
    var expandedSurahs by remember { mutableStateOf(emptySet<String>()) }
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
                            Text("Surah ${surahId} · ${allVerses.size} ayahs", color = QuranBrowserMuted, fontSize = 12.sp)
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
