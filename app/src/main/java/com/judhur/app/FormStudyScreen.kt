package com.judhur.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FormPurple = Color(0xFF7050A8)
private val FormDeepPurple = Color(0xFF4D347B)
private val FormPalePurple = Color(0xFFF0EAF8)
private val FormInk = Color(0xFF292432)
private val FormMuted = Color(0xFF777180)

@Composable
internal fun FormStudyScreen() {
    var selectedForm by remember { mutableIntStateOf(1) }
    var root by remember { mutableStateOf("كتب") }
    var showPatternReference by remember { mutableStateOf(false) }
    val study = formStudyByNumber(selectedForm)!!
    val analysis = MorphologyEngine.analyzeRoot(root)
    val canGenerate = analysis.isTriliteral &&
        analysis.primaryClass == RootClass.SOUND_TRILITERAL
    val lexicalEntries = lexicalEntriesForDerivedForm(analysis.root, selectedForm)
    val inflectionMeanings = inflectionMeaningsForDerivedForm(analysis.root, selectedForm)
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("THE TEN DERIVED FORMS", color = FormPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text("الأَوْزَانُ الصَّرْفِيَّة", color = FormDeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Study the common patterns of the ten derived triliteral forms. For sound roots, the selected pattern can now be applied to the root.", color = FormMuted, fontSize = 14.sp)
        OutlinedTextField(
            value = root, onValueChange = { root = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Triliteral root (جذر)") },
            placeholder = { Text("كتب") }
        )
        Text("Choose a form", color = FormInk, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..10).chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { number ->
                        if (selectedForm == number) {
                            Button(onClick = { selectedForm = number }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) { Text(number.toString()) }
                        } else {
                            OutlinedButton(onClick = { selectedForm = number }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) { Text(number.toString()) }
                        }
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(study.name, color = FormDeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Root entered: ${analysis.root.ifBlank { "—" }}", color = FormMuted, fontSize = 12.sp)
                TextButton(
                    onClick = { showPatternReference = !showPatternReference },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (showPatternReference) "Hide pattern reference · وَزْنُ الْبَابِ"
                        else "Show pattern reference · وَزْنُ الْبَابِ",
                        color = FormPurple,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (showPatternReference) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FormPalePurple),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FormPatternLine("Past · المَاضِي", study.past)
                            FormPatternLine("Present · المُضَارِع", study.present)
                            FormPatternLine("Verbal noun · المَصْدَر", study.verbalNoun)
                            FormPatternLine("Active participle · اِسْمُ الفَاعِل", study.activeParticiple)
                            FormPatternLine("Passive participle · اِسْمُ المَفْعُول", study.passiveParticiple)
                        }
                    }
                }
                Divider(color = FormPalePurple)
                Text("Applied to this root · التَّطْبِيق", color = FormPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                when {
                    !analysis.isTriliteral -> Text("Enter exactly three Arabic root letters. Diacritics and spaces are ignored.", color = FormMuted, fontSize = 13.sp)
                    !canGenerate -> Text("Automatic application is not enabled for this root class yet. This root may require weak-letter, hamza, or doubled-root rules. The patterns remain available in the reference panel.", color = FormMuted, fontSize = 13.sp)
                    selectedForm == 1 -> Text("Form I is not generated automatically: its past/present vowel patterns and verbal nouns are lexical and must be verified for each verb. The participle patterns remain available in the reference panel.", color = FormMuted, fontSize = 13.sp)
                    else -> {
                        FormGeneratedLine("Past · المَاضِي", applyDerivedFormPattern(analysis.root, study.past), inflectionMeanings?.past)
                        FormGeneratedLine("Present · المُضَارِع", applyDerivedFormPattern(analysis.root, study.present), inflectionMeanings?.present)
                        FormGeneratedLine("Verbal noun · المَصْدَر", applyDerivedFormPattern(analysis.root, study.verbalNoun), inflectionMeanings?.verbalNoun)
                        FormGeneratedLine("Active participle · اِسْمُ الفَاعِل", applyDerivedFormPattern(analysis.root, study.activeParticiple), inflectionMeanings?.activeParticiple)
                        FormGeneratedLine("Passive participle · اِسْمُ المَفْعُول", applyDerivedFormPattern(analysis.root, study.passiveParticiple), inflectionMeanings?.passiveParticiple)
                        if (inflectionMeanings == null) {
                            Text(
                                "Meanings for these individual forms have not yet been curated for this root and pattern. The generated spelling alone cannot establish a word's lexical meaning.",
                                color = FormMuted, fontSize = 12.sp
                            )
                        } else {
                            Text(inflectionMeanings.note, color = FormMuted, fontSize = 12.sp)
                        }
                        Text("Pattern application only: this does not prove that a word is attested. Form VIII assimilation and other lexical exceptions still need review.", color = FormMuted, fontSize = 11.sp)
                    }
                }
                Divider(color = FormPalePurple)
                Text("General pattern function", color = FormPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(study.note, color = FormInk, fontSize = 14.sp)
                Divider(color = FormPalePurple)
                Text("Attested lexical meanings · المَعَانِي المُعْجَمِيَّة", color = FormPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (lexicalEntries.isEmpty()) {
                    Text(
                        "No source-verified lexical entry is loaded yet for this root in Form $selectedForm. The pattern explanation above is general guidance, not a substitute for a dictionary meaning.",
                        color = FormMuted, fontSize = 13.sp
                    )
                } else {
                    lexicalEntries.forEach { entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.verb, color = FormDeepPurple, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text(entry.gloss, color = FormInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.usageNote, color = FormMuted, fontSize = 12.sp)
                            TextButton(onClick = { uriHandler.openUri(entry.sourceUrl) }) {
                                Text("Source: ${entry.sourceName}", color = FormPurple, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        Text("Automatic application currently supports sound triliteral roots only. Weak, hamzated, and doubled roots are deliberately held back until their specific rules are implemented; no guessed forms are displayed.", color = FormMuted, fontSize = 12.sp)
    }
}

@Composable
private fun FormGeneratedLine(label: String, forms: List<String>, meaning: FormMeaning?) {
    if (forms.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = FormMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(forms.joinToString(" / "), color = FormDeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Medium)
            if (meaning != null) {
                Text(meaning.meaning, color = FormInk, fontSize = 14.sp)
                Text(meaning.basis, color = FormMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun FormPatternLine(label: String, pattern: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = FormMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(pattern, color = FormDeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Medium)
    }
}
