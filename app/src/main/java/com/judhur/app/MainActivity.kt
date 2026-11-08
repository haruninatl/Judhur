package com.judhur.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest

private val Purple = Color(0xFF7050A8)
private val DeepPurple = Color(0xFF4D347B)
private val PalePurple = Color(0xFFF0EAF8)
private val Ink = Color(0xFF292432)
private val Muted = Color(0xFF777180)
private val Paper = Color(0xFFFCFAFE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JudhurApp() }
    }
}

@Composable
private fun JudhurApp() {
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Purple, secondary = DeepPurple, background = Paper,
        surface = Color.White, onSurface = Ink
    )) {
        Surface(Modifier.fillMaxSize(), color = Paper) { HomeScreen() }
    }
}

@Composable
private fun HomeScreen() {
    var query by remember { mutableStateOf("") }
    var rootToAnalyze by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Explore") }
    var selected by remember { mutableStateOf<Root?>(null) }
    val validSearchInput = isValidArabicSearchInput(query)
    val normalizedQuery = normalizeArabic(query)
    val match = findRootForSearch(query)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(DeepPurple).padding(22.dp)) {
            Text("جُذُور", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Text("JUDHUR  ·  ARABIC ROOTS & MORPHOLOGY", color = Color(0xFFE4D8F7), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(18.dp))
            Text("Discover how Arabic words grow from roots.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            Text("Explore roots, patterns, and related words.", color = Color(0xFFE8E0F1), fontSize = 14.sp)
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 10.dp, vertical = 6.dp)) {
            listOf("Explore", "Qur'an", "Patterns", "Forms I–X", "Practice").forEach { label ->
                TextButton(onClick = { tab = label; selected = null }, modifier = Modifier.weight(1f)) {
                    Text(label, color = if (tab == label) Purple else Muted, fontWeight = if (tab == label) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Column(Modifier.padding(18.dp)) {
            when (tab) {
                "Explore" -> {
                    Text("ROOT EXPLORER", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Start with a root or a word", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Try a root (كتب), a word (كَاتِب), or type without vowel marks.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it; selected = null },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text("اكتب الجذر هنا", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { selected = match }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text("Find root")
                    }
                    Spacer(Modifier.height(18.dp))
                    if (selected != null) {
                        RootDetail(selected!!)
                    } else if (query.isNotBlank()) {
                        if (!validSearchInput) {
                            InfoCard("Use Arabic letters only. Vowel marks, Qur'anic marks, tatweel, and spaces are allowed; Latin letters and punctuation are not.")
                        } else if (match != null) RootCard(match) { selected = match }
                        else InfoCard("This starter dictionary is intentionally small. This root or word has not been added yet.")
                    } else {
                        Text("START EXPLORING", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(10.dp))
                        roots.forEach { root ->
                            RootCard(root) { selected = root; query = root.letters }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
                "Qur'an" -> QuranBrowserScreen()
                "Patterns" -> {
                    Text("MORPHOLOGY PATTERNS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("See the pattern beneath the word", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Patterns (أوزان) help describe how root letters are shaped into words. They are useful guides, not automatic translations.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("ROOT CLASS CHECKER", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Enter the underlying root letters—not a conjugated word. For example, enter قول rather than قال; for a doubled root, enter all three radicals (مدد rather than مدّ). Vowel marks are optional.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rootToAnalyze,
                        onValueChange = { rootToAnalyze = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("مثال: كتب، قول، أكل") },
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (rootToAnalyze.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        RootClassResult(rootToAnalyze)
                    }
                    Spacer(Modifier.height(18.dp))
                    Divider(color = PalePurple)
                    Spacer(Modifier.height(14.dp))
                    Text("TEMPLATE EXPLORER", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("These are template-generated forms, not a guarantee that every form is an attested word or has a predictable meaning.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    roots.forEach { root ->
                        Text(root.letters + "  ·  " + root.gloss, color = DeepPurple, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        MorphologyEngine.generateStarterForms(root.letters).forEach { result ->
                            PatternCard(result.form, result.description, "Root: ${root.letters}   ·   Pattern: ${result.template}")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                "Forms I–X" -> FormStudyScreen()
                else -> PracticeScreen(onOpenRoot = { root ->
                    tab = "Explore"
                    query = root.letters
                    selected = root
                })
            }
        }
        Divider(color = PalePurple)
        Text("Judhur is a growing study tool. Starter entries are introductory, not an exhaustive lexicon.", modifier = Modifier.fillMaxWidth().padding(18.dp), color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

internal fun findRootForSearch(query: String): Root? {
    if (!isValidArabicSearchInput(query)) return null
    val normalizedQuery = normalizeArabic(query)
    if (normalizedQuery.isBlank()) return null

    val starterMatch = roots.firstOrNull { root ->
        normalizeArabic(root.letters) == normalizedQuery ||
            root.words.any { word -> normalizeArabic(word.arabic) == normalizedQuery } ||
            MorphologyEngine.curatedWeakExamples(root.letters).any { example ->
                normalizeArabic(example.form) == normalizedQuery
            } ||
            starterQuranWordStudy.any { entry ->
                entry.root == root.letters && normalizeArabic(entry.arabic) == normalizedQuery
            }
    }
    if (starterMatch != null) return starterMatch

    // Reviewed Qur'an word-study roots may be outside the starter dictionary.
    val quranWordMatch = starterQuranWordStudy.firstOrNull { entry ->
        normalizeArabic(entry.arabic) == normalizedQuery ||
            (entry.root != null && normalizeArabic(entry.root) == normalizedQuery)
    }
    if (quranWordMatch?.root != null) {
        return Root(quranWordMatch.root, "Qur'an word-study root", emptyList())
    }

    // Curated weak roots such as وعد and رمي have reviewed conjugations but
    // are not yet part of the general starter lexicon.
    MorphologyEngine.curatedWeakRootForSearch(query)?.let { root ->
        return Root(root, "Curated weak-root study examples", emptyList())
    }

    // Hamzated examples are also a small reviewed study set, not a full lexicon.
    return MorphologyEngine.curatedHamzaRootForSearch(query)?.let { root ->
        Root(root, "Curated hamzated-root study examples", emptyList())
    }
}

@Composable
private fun RootClassResult(input: String) {
    val analysis = MorphologyEngine.analyzeRoot(input)
    val title = when (analysis.primaryClass) {
        RootClass.SOUND_TRILITERAL -> "Sound triliteral"
        RootClass.WEAK -> "Weak root"
        RootClass.HAMZATED -> "Hamzated root"
        RootClass.DOUBLED -> "Doubled root"
        RootClass.NOT_TRILITERAL -> "Not recognized as three radicals"
    }
    val explanation = when (analysis.primaryClass) {
        RootClass.SOUND_TRILITERAL -> "Starter templates may be demonstrated, but each form still needs lexical verification."
        RootClass.WEAK -> "Generic templates are withheld until dedicated weak-root rules are implemented."
        RootClass.HAMZATED -> "Hamza is present. Dedicated spelling and morphology handling is needed."
        RootClass.DOUBLED -> "The second and third radicals match. Assimilation and spelling need dedicated handling."
        RootClass.NOT_TRILITERAL -> "Enter three Arabic root letters. Vowel marks, tatweel, and spaces are okay; Latin letters and punctuation are not."
    }
    val weakDescription = when (analysis.weakRootType) {
        WeakRootType.INITIAL -> "Initial weak (مثال): weak letter in the first radical"
        WeakRootType.HOLLOW -> "Hollow (أجوف): weak letter in the middle radical"
        WeakRootType.DEFECTIVE -> "Defective (ناقص): weak letter in the final radical"
        WeakRootType.LAFIF_MAFRUQ -> "Lafīf mafrūq (لفيف مفروق): weak letters at the first and final radicals"
        WeakRootType.LAFIF_MAQRUN -> "Lafīf maqrūn (لفيف مقرون): adjacent weak radicals"
        WeakRootType.POSITION_UNCERTAIN -> "Weak-looking spelling detected, but the weak-radical position is uncertain"
        null -> null
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(analysis.root.ifBlank { "—" }, color = DeepPurple, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Primary class is a shortcut; a root can have overlapping features listed below.",
                color = Muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            Text("FEATURES", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            analysis.features.forEach { feature ->
                Text("• $feature", color = Ink, fontSize = 13.sp)
            }
            if (weakDescription != null) {
                Spacer(Modifier.height(6.dp))
                Text(weakDescription, color = DeepPurple, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Text(explanation, color = Muted, fontSize = 13.sp)
            MorphologyEngine.doubledRootExplanation(input)?.let { doubledNote ->
                Spacer(Modifier.height(6.dp))
                Text(doubledNote, color = DeepPurple, fontSize = 13.sp)
            }
            if (analysis.hasWeakRadical) {
                Spacer(Modifier.height(4.dp))
                Text("Weak subtype is a spelling-based study hint, not a complete grammatical diagnosis.", color = Muted, fontSize = 11.sp)
            }
            // Validate the original input; using the cleaned display root could
            // accidentally show examples for contaminated input such as "abcوعد".
            val curatedExamples = MorphologyEngine.curatedWeakExamples(input)
            if (curatedExamples.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("CURATED WEAK-ROOT EXAMPLES", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text("Reviewed forms for this specific root—not forms inferred automatically from a template.", color = Muted, fontSize = 12.sp)
                curatedExamples.forEach { example ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(example.form, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(example.note, color = Muted, fontSize = 12.sp)
                        }
                        Text(example.label, color = Ink, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RootCard(root: Root, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).background(PalePurple, CircleShape), contentAlignment = Alignment.Center) {
                Text(root.letters, color = DeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(root.gloss, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(root.words.size.toString() + " example words", color = Muted, fontSize = 12.sp)
            }
            Text("›", color = Purple, fontSize = 28.sp)
        }
    }
}

@Composable
private fun RootDetail(root: Root) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(17.dp)) {
            Text("ROOT", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text(root.letters, color = DeepPurple, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text(root.gloss, color = Ink, fontSize = 17.sp)
            Spacer(Modifier.height(12.dp))
            root.words.forEach { word ->
                Divider(color = PalePurple)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(word.arabic, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text(word.meaning, color = Ink, fontSize = 13.sp)
                    }
                    Text(word.pattern, color = Purple, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                }
            }
            val verbalNouns = reviewedVerbalNounLexicon.forRoot(root.letters)
            if (verbalNouns.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("VERBAL NOUNS · الْمَصَادِرُ", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(
                    "Dictionary-attested verbal nouns for this root. More than one may be recorded; these are not generated from a pattern.",
                    color = Muted,
                    fontSize = 12.sp
                )
                verbalNouns.forEach { entry ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.lemma, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(entry.meaning, color = Ink, fontSize = 13.sp)
                            Text(entry.sourceName, color = Muted, fontSize = 10.sp)
                            Text(entry.sourceReference, color = Muted, fontSize = 9.sp)
                        }
                        Text(entry.pattern, color = Purple, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            val curatedExamples = MorphologyEngine.curatedWeakExamples(root.letters)
            if (curatedExamples.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("CURATED CONJUGATION EXAMPLES", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Reviewed forms for this weak root; these are not generated by a universal template.", color = Muted, fontSize = 12.sp)
                curatedExamples.forEach { example ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(example.form, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(example.note, color = Muted, fontSize = 12.sp)
                        }
                        Text(example.label, color = Ink, fontSize = 12.sp)
                    }
                }
            }
            val hamzatedExamples = MorphologyEngine.curatedHamzatedExamples(root.letters)
            if (hamzatedExamples.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("HAMZATED-ROOT EXAMPLES · الْمَهْمُوز", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(
                    MorphologyEngine.hamzatedImperativeExplanation(root.letters).orEmpty(),
                    color = Muted,
                    fontSize = 12.sp
                )
                hamzatedExamples.forEach { example ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(example.form, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(example.note, color = Muted, fontSize = 12.sp)
                        }
                        Text(example.label, color = Ink, fontSize = 12.sp)
                    }
                }
            }
            val hamzaPositionExamples = MorphologyEngine.curatedHamzaPositionExamples(root.letters)
            if (hamzaPositionExamples.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("HAMZA POSITION & SPELLING · مَوْضِعُ الْهَمْزَةِ", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(
                    MorphologyEngine.hamzaPositionExplanation(root.letters).orEmpty(),
                    color = Muted,
                    fontSize = 12.sp
                )
                hamzaPositionExamples.forEach { example ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(example.form, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(example.note, color = Muted, fontSize = 12.sp)
                        }
                        Text(example.label, color = Ink, fontSize = 12.sp)
                    }
                }
            }
            val doubledExamples = MorphologyEngine.curatedDoubledExamples(root.letters)
            if (doubledExamples.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("DOUBLED-ROOT EXAMPLES · الْمُضَعَّف", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(
                    MorphologyEngine.doubledRootExplanation(root.letters).orEmpty(),
                    color = Muted,
                    fontSize = 12.sp
                )
                doubledExamples.forEach { example ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(example.form, color = DeepPurple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(example.note, color = Muted, fontSize = 12.sp)
                        }
                        Text(example.label, color = Ink, fontSize = 12.sp)
                    }
                }
            }
            val doubledInflections = MorphologyEngine.doubledInflectionExamples(root.letters)
            if (doubledInflections.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("الإِدْغَامُ وَفَكُّ الإِدْغَامِ", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(
                    "The same two radicals may appear joined (shadda) or separately. The governing environment determines whether joining is required, separation is required, or both are permitted.",
                    color = Muted,
                    fontSize = 12.sp
                )
                doubledInflections.forEach { example ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(example.context, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        if (example.contracted != null) {
                            Text("إِدْغَام:  ${example.contracted}", color = DeepPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("فَكّ:  ${example.uncontracted}", color = DeepPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(example.rule, color = Muted, fontSize = 12.sp)
                    }
                }
            }
            val quranOccurrences = quranOccurrencesForRoot(root.letters)
            if (quranOccurrences.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Divider(color = PalePurple)
                Spacer(Modifier.height(10.dp))
                Text("IN THE QUR'AN", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Reviewed word-study entries from the current Qur'an study set", color = Muted, fontSize = 12.sp)
                quranOccurrences.forEach { occurrence ->
                    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Text(occurrence.arabic, color = DeepPurple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(occurrence.gloss, color = Ink, fontSize = 13.sp)
                        starterQuranVerses.firstOrNull { it.reference == occurrence.reference }?.let { verse ->
                            Text(verse.arabic, color = Ink, fontSize = 16.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                        }
                        Text(occurrence.reference, color = Muted, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            Text("Related words can differ in meaning and usage; a root is a starting point, not a complete definition.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PatternCard(pattern: String, label: String, examples: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(pattern, color = DeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(examples, color = Muted, fontSize = 18.sp)
        }
    }
}

@Composable
private fun InfoCard(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
        Text(message, Modifier.padding(16.dp), color = Muted, fontSize = 14.sp)
    }
}

internal data class StudyPrompt(
    val kind: String,
    val question: String,
    val answer: String,
    val detail: String,
    val rootLetters: String? = null
)

private fun buildStudyPrompts(selectedRoots: List<Root> = roots): List<StudyPrompt> = selectedRoots.flatMap { root ->
    root.words.flatMap { word ->
        listOf(
            StudyPrompt("ROOT", word.arabic, root.letters, word.meaning),
            StudyPrompt("MEANING", word.arabic, word.meaning, "Root: ${root.letters}"),
            StudyPrompt("PATTERN", word.arabic, word.pattern, word.meaning)
        )
    }
}

internal fun studyPromptKey(prompt: StudyPrompt): String {
    // Include answer and detail so repeated words in different verses or contexts
    // keep independent review schedules.
    val source = "${prompt.kind}|${prompt.question}|${prompt.answer}|${prompt.detail}|${prompt.rootLetters.orEmpty()}"
    val bytes = MessageDigest.getInstance("SHA-256").digest(source.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

private fun isPromptDue(prompt: StudyPrompt, prefs: android.content.SharedPreferences, now: Long): Boolean {
    return prefs.getLong("card_${studyPromptKey(prompt)}_due", 0L) <= now
}

private data class SavedPracticeSession(
    val prompts: List<StudyPrompt>,
    val index: Int,
    val revealed: Boolean,
    val knownCount: Int,
    val missedCount: Int,
    val skippedCount: Int,
    val missedPrompts: List<StudyPrompt>,
    val studySource: String,
    val quranStudyMode: String
)

private fun loadPracticeSession(prefs: android.content.SharedPreferences): SavedPracticeSession? {
    val raw = prefs.getString("active_practice_session", null) ?: return null
    return try {
        val saved = org.json.JSONObject(raw)
        fun readPrompts(key: String): List<StudyPrompt> {
            val array = saved.optJSONArray(key) ?: return emptyList()
            return (0 until array.length()).mapNotNull { index ->
                val value = array.optJSONObject(index) ?: return@mapNotNull null
                val kind = value.optString("kind")
                val question = value.optString("question")
                val answer = value.optString("answer")
                val detail = value.optString("detail")
                val rootLetters = value.optString("rootLetters").takeIf { it.isNotBlank() }
                if (kind.isBlank() || question.isBlank() || answer.isBlank()) null
                else StudyPrompt(kind, question, answer, detail, rootLetters)
            }
        }
        val prompts = readPrompts("prompts")
        if (prompts.isEmpty()) return null
        SavedPracticeSession(
            prompts = prompts,
            index = saved.optInt("index", 0).coerceIn(0, prompts.size),
            revealed = saved.optBoolean("revealed", false),
            knownCount = saved.optInt("knownCount", 0).coerceAtLeast(0),
            missedCount = saved.optInt("missedCount", 0).coerceAtLeast(0),
            skippedCount = saved.optInt("skippedCount", 0).coerceAtLeast(0),
            missedPrompts = readPrompts("missedPrompts"),
            studySource = saved.optString("studySource", "Word bank").takeIf { it == "Quran" } ?: "Word bank",
            quranStudyMode = saved.optString("quranStudyMode", "Verse recall").takeIf { it == "Word study" } ?: "Verse recall"
        )
    } catch (_: Exception) {
        null
    }
}

private fun savePracticeSession(
    prefs: android.content.SharedPreferences,
    prompts: List<StudyPrompt>,
    index: Int,
    revealed: Boolean,
    knownCount: Int,
    missedCount: Int,
    skippedCount: Int,
    missedPrompts: List<StudyPrompt>,
    studySource: String,
    quranStudyMode: String
) {
    fun promptArray(items: List<StudyPrompt>) = org.json.JSONArray().apply {
        items.forEach { prompt ->
            put(org.json.JSONObject()
                .put("kind", prompt.kind)
                .put("question", prompt.question)
                .put("answer", prompt.answer)
                .put("detail", prompt.detail)
                .put("rootLetters", prompt.rootLetters))
        }
    }
    val saved = org.json.JSONObject()
        .put("prompts", promptArray(prompts))
        .put("index", index)
        .put("revealed", revealed)
        .put("knownCount", knownCount)
        .put("missedCount", missedCount)
        .put("skippedCount", skippedCount)
        .put("missedPrompts", promptArray(missedPrompts))
        .put("studySource", studySource)
        .put("quranStudyMode", quranStudyMode)
    prefs.edit().putString("active_practice_session", saved.toString()).apply()
}

@Composable
private fun PracticeScreen(onOpenRoot: (Root) -> Unit) {
    val context = LocalContext.current
    val progressPrefs = remember { context.getSharedPreferences("judhur_study_progress", android.content.Context.MODE_PRIVATE) }
    var lifetimeReviewed by remember { mutableIntStateOf(progressPrefs.getInt("lifetime_reviewed", 0)) }
    var lifetimeRemembered by remember { mutableIntStateOf(progressPrefs.getInt("lifetime_remembered", 0)) }
    val allPrompts = remember { buildStudyPrompts() }
    val savedSession = remember { loadPracticeSession(progressPrefs) }
    var sessionSize by remember {
        mutableIntStateOf(progressPrefs.getInt("setting_session_size", 10).let { if (it in listOf(10, 20, 30)) it else 10 })
    }
    var promptMode by remember { mutableStateOf(progressPrefs.getString("setting_prompt_mode", "Mixed") ?: "Mixed") }
    var studySource by remember { mutableStateOf(savedSession?.studySource ?: progressPrefs.getString("setting_study_source", "Word bank") ?: "Word bank") }
    var quranStudyMode by remember { mutableStateOf(savedSession?.quranStudyMode ?: progressPrefs.getString("setting_quran_mode", "Verse recall") ?: "Verse recall") }
    var quranWordFocus by remember { mutableStateOf(progressPrefs.getString("setting_quran_focus", "Mixed") ?: "Mixed") }
    var quranWordBank by remember { mutableStateOf(progressPrefs.getString("setting_quran_word_bank", "Primary") ?: "Primary") }
    var selectedVerseReferences by remember {
        mutableStateOf(progressPrefs.getStringSet("setting_verse_refs", null)?.toSet() ?: starterQuranVerses.map { it.reference }.toSet())
    }
    var expandedSurahIds by remember { mutableStateOf(emptySet<String>()) }
    var dueOnly by remember { mutableStateOf(progressPrefs.getBoolean("setting_due_only", false)) }
    var selectedRootLetters by remember {
        mutableStateOf(progressPrefs.getStringSet("setting_root_letters", null)?.toSet() ?: roots.map { it.letters }.toSet())
    }
    var session by remember { mutableStateOf(savedSession?.prompts ?: allPrompts.shuffled().take(sessionSize)) }
    var index by remember { mutableIntStateOf(savedSession?.index ?: 0) }
    var revealed by remember { mutableStateOf(savedSession?.revealed ?: false) }
    var knownCount by remember { mutableIntStateOf(savedSession?.knownCount ?: 0) }
    var missedCount by remember { mutableIntStateOf(savedSession?.missedCount ?: 0) }
    var skippedCount by remember { mutableIntStateOf(savedSession?.skippedCount ?: 0) }
    var missedPrompts by remember { mutableStateOf(savedSession?.missedPrompts ?: emptyList()) }
    val item = session[index.coerceIn(0, session.lastIndex)]
    SideEffect {
        savePracticeSession(
            progressPrefs, session, index, revealed, knownCount, missedCount, skippedCount,
            missedPrompts, studySource, quranStudyMode
        )
        progressPrefs.edit()
            .putInt("setting_session_size", sessionSize)
            .putString("setting_prompt_mode", promptMode)
            .putString("setting_study_source", studySource)
            .putString("setting_quran_mode", quranStudyMode)
            .putString("setting_quran_focus", quranWordFocus)
            .putString("setting_quran_word_bank", quranWordBank)
            .putStringSet("setting_verse_refs", selectedVerseReferences.toSet())
            .putBoolean("setting_due_only", dueOnly)
            .putStringSet("setting_root_letters", selectedRootLetters.toSet())
            .apply()
    }

    Text("MEMORIZATION", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    Spacer(Modifier.height(8.dp))
    Text("Learn by retrieving, not just rereading", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = PalePurple), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("ALL-TIME PROGRESS", color = DeepPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("$lifetimeRemembered remembered · $lifetimeReviewed reviewed", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(if (lifetimeReviewed == 0) "Begin today" else "${(100 * lifetimeRemembered / lifetimeReviewed.coerceAtLeast(1))}%", color = DeepPurple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(6.dp))
    Text("A word bank can train vocabulary, roots, and patterns together. Choose a session size, try to answer before revealing, then record how it went.", color = Muted, fontSize = 14.sp)
    Spacer(Modifier.height(14.dp))

    Text("STUDY SOURCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (studySource == "Word bank") {
            Button(onClick = { studySource = "Word bank"; dueOnly = false; session = allPrompts.shuffled().take(sessionSize); index = 0; revealed = false }, modifier = Modifier.weight(1f)) { Text("Word bank") }
        } else {
            OutlinedButton(onClick = { studySource = "Word bank"; dueOnly = false; session = allPrompts.shuffled().take(sessionSize); index = 0; revealed = false }, modifier = Modifier.weight(1f)) { Text("Word bank") }
        }
        if (studySource == "Quran") {
            Button(onClick = { studySource = "Quran"; dueOnly = false; if (selectedVerseReferences.isNotEmpty()) session = buildQuranStudyPrompts(selectedVerseReferences); index = 0; revealed = false }, modifier = Modifier.weight(1f)) { Text("Qur'an verses") }
        } else {
            OutlinedButton(onClick = { studySource = "Quran"; dueOnly = false; if (selectedVerseReferences.isNotEmpty()) session = buildQuranStudyPrompts(selectedVerseReferences); index = 0; revealed = false }, modifier = Modifier.weight(1f)) { Text("Qur'an verses") }
        }
    }
    Spacer(Modifier.height(10.dp))
    if (studySource == "Word bank") {
        Text("CHOOSE YOUR WORD BANK", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text("Select the root groups you want to study. Each selected word can prompt you for its root, meaning, and pattern.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { selectedRootLetters = roots.map { it.letters }.toSet() }, modifier = Modifier.weight(1f)) { Text("Select all") }
            OutlinedButton(onClick = { selectedRootLetters = emptySet() }, modifier = Modifier.weight(1f)) { Text("Clear selection") }
        }
        Spacer(Modifier.height(6.dp))
        roots.forEach { root ->
            Row(Modifier.fillMaxWidth().clickable {
                selectedRootLetters = if (root.letters in selectedRootLetters) selectedRootLetters - root.letters else selectedRootLetters + root.letters
            }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = root.letters in selectedRootLetters, onCheckedChange = { checked ->
                    selectedRootLetters = if (checked) selectedRootLetters + root.letters else selectedRootLetters - root.letters
                })
                Column(Modifier.weight(1f)) {
                    Text("${root.letters}  ·  ${root.gloss}", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text("${root.words.size} example words", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("WHAT DO YOU WANT TO RECALL?", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Mixed", "Meaning", "Root", "Pattern").forEach { mode ->
                val active = promptMode == mode
                if (active) {
                    Button(onClick = { promptMode = mode }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) { Text(mode, fontSize = 12.sp) }
                } else {
                    OutlinedButton(onClick = { promptMode = mode }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) { Text(mode, fontSize = 12.sp) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    
    } else {
        Text("QUR'AN STUDY MODE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (quranStudyMode == "Verse recall") {
                Button(onClick = { quranStudyMode = "Verse recall" }, modifier = Modifier.weight(1f)) { Text("Verse recall") }
            } else {
                OutlinedButton(onClick = { quranStudyMode = "Verse recall" }, modifier = Modifier.weight(1f)) { Text("Verse recall") }
            }
            if (quranStudyMode == "Word study") {
                Button(onClick = { quranStudyMode = "Word study" }, modifier = Modifier.weight(1f)) { Text("Word study") }
            } else {
                OutlinedButton(onClick = { quranStudyMode = "Word study" }, modifier = Modifier.weight(1f)) { Text("Word study") }
            }
        }
        if (quranStudyMode == "Word study") {
            Text("WORD BANK", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Primary", "Expanded", "All").forEach { bank ->
                    if (quranWordBank == bank) {
                        Button(onClick = { quranWordBank = bank }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) { Text(bank, fontSize = 11.sp) }
                    } else {
                        OutlinedButton(onClick = { quranWordBank = bank }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) { Text(bank, fontSize = 11.sp) }
                    }
                }
            }
            Text(when (quranWordBank) {
                "Primary" -> "Core vocabulary and useful morphology selected for focused study."
                "Expanded" -> "Additional source-checked entries for exploration; not every word needs a study card."
                else -> "All curated entries, including both the primary and expanded banks."
            }, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text("WORD-STUDY FOCUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Mixed", "Meaning", "Roots", "Grammar").forEach { focus ->
                    if (quranWordFocus == focus) {
                        Button(onClick = { quranWordFocus = focus }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) {
                            Text(focus, fontSize = 11.sp)
                        }
                    } else {
                        OutlinedButton(onClick = { quranWordFocus = focus }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) {
                            Text(focus, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text("SELECT VERSES · 17 REVIEWED SURAHS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            if (quranStudyMode == "Verse recall") {
                "Choose verses to recite from memory. The full verse is revealed on the review card."
            } else {
                "Choose verses to study word by word. Word-study entries are currently available only in selected passages from Al-Fātiḥah, Al-‘Aṣr, Al-Kawthar, Al-Ikhlāṣ, Al-Falaq, and An-Nās. Other selected verses remain available for verse recall."
            },
            color = Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { selectedVerseReferences = starterQuranVerses.map { it.reference }.toSet() }, modifier = Modifier.weight(1f)) { Text("Select all") }
            OutlinedButton(onClick = { selectedVerseReferences = emptySet() }, modifier = Modifier.weight(1f)) { Text("Clear selection") }
        }
        if (quranStudyMode == "Word study") {
            val selectedBank = when (quranWordBank) {
                "Expanded" -> QuranWordStudyBank.EXPANDED
                "All" -> QuranWordStudyBank.ALL
                else -> QuranWordStudyBank.PRIMARY
            }
            val coveredReferences = starterQuranWordStudy
                .asSequence()
                .filter { selectedBank == QuranWordStudyBank.ALL || it.bank == selectedBank }
                .map { it.reference }
                .distinct()
                .toSet()
            val newCoveredVerseCount = coveredReferences.count { it !in selectedVerseReferences }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { selectedVerseReferences = selectedVerseReferences + coveredReferences },
                modifier = Modifier.fillMaxWidth(),
                enabled = newCoveredVerseCount > 0
            ) {
                Text("Add covered word-study verses · $newCoveredVerseCount")
            }
            Text("Adds verses covered by the chosen word bank without removing your existing selections.", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    expandedSurahIds = quranVersesGroupedBySurah()
                        .map { it.first().reference.substringBefore(":") }
                        .toSet()
                },
                modifier = Modifier.weight(1f)
            ) { Text("Expand surahs") }
            OutlinedButton(
                onClick = { expandedSurahIds = emptySet() },
                modifier = Modifier.weight(1f)
            ) { Text("Collapse surahs") }
        }
        quranVersesGroupedBySurah().forEach { surahVerses ->
            val surahReferences = surahVerses.map { it.reference }.toSet()
            val selectedSurahVerseCount = surahReferences.count { it in selectedVerseReferences }
            val surahSelectionState = when (selectedSurahVerseCount) {
                0 -> androidx.compose.ui.state.ToggleableState.Off
                surahReferences.size -> androidx.compose.ui.state.ToggleableState.On
                else -> androidx.compose.ui.state.ToggleableState.Indeterminate
            }
            val surahName = surahVerses.first().reference.substringAfter("·").trim()
            val surahId = surahVerses.first().reference.substringBefore(":")
            val surahExpanded = surahId in expandedSurahIds
            Row(
                Modifier.fillMaxWidth().clickable {
                    expandedSurahIds = if (surahExpanded) expandedSurahIds - surahId else expandedSurahIds + surahId
                }.padding(top = 10.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TriStateCheckbox(
                    state = surahSelectionState,
                    onClick = {
                        selectedVerseReferences = if (surahSelectionState == androidx.compose.ui.state.ToggleableState.On) {
                            selectedVerseReferences - surahReferences
                        } else {
                            selectedVerseReferences + surahReferences
                        }
                    }
                )
                Text(
                    "$surahName  ·  $selectedSurahVerseCount/${surahVerses.size} selected",
                    modifier = Modifier.weight(1f),
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold
                )
                Text(if (surahExpanded) "−" else "+", color = Purple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
            }
            if (surahExpanded) surahVerses.forEach { verse ->
                Row(
                    Modifier.fillMaxWidth().clickable {
                        selectedVerseReferences = if (verse.reference in selectedVerseReferences) {
                            selectedVerseReferences - verse.reference
                        } else {
                            selectedVerseReferences + verse.reference
                        }
                    }.padding(start = 18.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = verse.reference in selectedVerseReferences,
                        onCheckedChange = { checked ->
                            selectedVerseReferences = if (checked) {
                                selectedVerseReferences + verse.reference
                            } else {
                                selectedVerseReferences - verse.reference
                            }
                        }
                    )
                    Text(verse.reference, color = Ink, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Arabic text is kept separate from word-study cards. The current recall bank contains selected passages from 17 surahs, from Al-Fātiḥah through Al-‘Alaq; selection is limited to the verses listed above.", color = Muted, fontSize = 12.sp)
    }
    Text("SESSION SIZE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(10, 20, 30).forEach { size ->
            OutlinedButton(
                onClick = { sessionSize = size },
                border = BorderStroke(1.dp, if (sessionSize == size) Purple else PalePurple),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (sessionSize == size) Purple else Muted)
            ) { Text("$size prompts") }
        }
    }
    Spacer(Modifier.height(8.dp))
    val bankPrompts = buildStudyPrompts(roots.filter { it.letters in selectedRootLetters })
    val modePrompts = if (studySource == "Quran") {
        if (quranStudyMode == "Word study") {
            val selectedBank = when (quranWordBank) {
                "Expanded" -> QuranWordStudyBank.EXPANDED
                "All" -> QuranWordStudyBank.ALL
                else -> QuranWordStudyBank.PRIMARY
            }
            val wordPrompts = buildQuranWordStudyPrompts(selectedVerseReferences, selectedBank)
            when (quranWordFocus) {
                "Meaning" -> wordPrompts.filter { it.kind == "QUR'AN WORD MEANING" }
                "Roots" -> wordPrompts.filter { it.kind == "QUR'AN WORD ROOT" }
                "Grammar" -> wordPrompts.filter { it.kind == "QUR'AN WORD GRAMMAR" }
                else -> wordPrompts
            }
        } else buildQuranStudyPrompts(selectedVerseReferences)
    } else {
        when (promptMode) {
            "Meaning" -> bankPrompts.filter { it.kind == "MEANING" }
            "Root" -> bankPrompts.filter { it.kind == "ROOT" }
            "Pattern" -> bankPrompts.filter { it.kind == "PATTERN" }
            else -> bankPrompts
        }
    }
    val dueCount = modePrompts.count { isPromptDue(it, progressPrefs, System.currentTimeMillis()) }
    Spacer(Modifier.height(10.dp))
    Text("REVIEW QUEUE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (!dueOnly) {
            Button(onClick = { dueOnly = false }, modifier = Modifier.weight(1f)) { Text("All selected") }
        } else {
            OutlinedButton(onClick = { dueOnly = false }, modifier = Modifier.weight(1f)) { Text("All selected") }
        }
        if (dueOnly) {
            Button(onClick = { dueOnly = true }, modifier = Modifier.weight(1f)) { Text("Due now · $dueCount") }
        } else {
            OutlinedButton(onClick = { dueOnly = true }, modifier = Modifier.weight(1f)) { Text("Due now · $dueCount") }
        }
    }
    val selectedPrompts = if (dueOnly) modePrompts.filter { isPromptDue(it, progressPrefs, System.currentTimeMillis()) } else modePrompts
    Text(if (studySource == "Quran") "${selectedVerseReferences.size} verses selected · ${selectedPrompts.size} prompts in this queue" else "${selectedRootLetters.size} root groups selected · ${selectedPrompts.size} prompts in this queue", color = Muted, fontSize = 12.sp)
    if (studySource == "Quran" && quranStudyMode == "Word study") {
        val selectedBank = when (quranWordBank) {
            "Expanded" -> QuranWordStudyBank.EXPANDED
            "All" -> QuranWordStudyBank.ALL
            else -> QuranWordStudyBank.PRIMARY
        }
        val coveredVerseCount = starterQuranWordStudy
            .asSequence()
            .filter { it.reference in selectedVerseReferences }
            .filter { selectedBank == QuranWordStudyBank.ALL || it.bank == selectedBank }
            .filter { quranWordFocus != "Roots" || it.root != null }
            .map { it.reference }
            .distinct()
            .count()
        Spacer(Modifier.height(4.dp))
        Text(
            "${coveredVerseCount} of ${selectedVerseReferences.size} selected verses have entries for this bank and focus. Uncovered verses remain available for verse recall.",
            color = Muted,
            fontSize = 12.sp
        )
    }
    Spacer(Modifier.height(10.dp))
    Button(
        onClick = {
            session = selectedPrompts.shuffled().take(sessionSize.coerceAtMost(selectedPrompts.size))
            index = 0
            revealed = false
            knownCount = 0
            missedCount = 0
            missedPrompts = emptyList()
        },
        enabled = selectedPrompts.isNotEmpty(),
        modifier = Modifier.fillMaxWidth()
    ) { Text("Start session · ${sessionSize.coerceAtMost(selectedPrompts.size)} prompts") }
    Spacer(Modifier.height(14.dp))

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (index >= session.size) {
                Text("SESSION COMPLETE", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(16.dp))
                Text("أحسنت", color = DeepPurple, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Remembered: $knownCount", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Needs review: $missedCount", color = Muted, fontSize = 14.sp)
                Text("Skipped: $skippedCount", color = Muted, fontSize = 14.sp)
                val assessedCount = knownCount + missedCount
                val recallRate = if (assessedCount > 0) 100 * knownCount / assessedCount else 0
                Spacer(Modifier.height(8.dp))
                Text("Recall rate: $recallRate%", color = DeepPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("$assessedCount of ${session.size} prompts assessed", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                if (missedPrompts.isNotEmpty()) {
                    OutlinedButton(onClick = {
                        session = missedPrompts
                        missedPrompts = emptyList()
                        index = 0
                        revealed = false
                        knownCount = 0
                        missedCount = 0
                        skippedCount = 0
                    }) { Text("Retry missed prompts now · ${missedPrompts.size}") }
                    Spacer(Modifier.height(8.dp))
                }
                Button(onClick = {
                    session = session.shuffled()
                    index = 0
                    revealed = false
                    knownCount = 0
                    missedCount = 0
                    skippedCount = 0
                    missedPrompts = emptyList()
                }) { Text("Review this session again") }
            } else {
                Text("PROMPT ${index + 1} OF ${session.size}", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = (index.toFloat() / session.size.toFloat()).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Purple,
                    trackColor = PalePurple
                )
                Spacer(Modifier.height(12.dp))
                Text(item.kind, color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    item.question,
                    color = DeepPurple,
                    fontSize = if (studySource == "Quran" && quranStudyMode == "Verse recall") 25.sp else 38.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = if (studySource == "Quran" && quranStudyMode == "Verse recall") TextAlign.End else TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                if (revealed) {
                    Divider(color = PalePurple)
                    Spacer(Modifier.height(14.dp))
                    Text(item.answer, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    if (studySource == "Quran" && quranStudyMode == "Word study" && item.kind.startsWith("QUR") && item.kind.contains("WORD")) {
                        Text("SOURCE & SCOPE", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(item.detail, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                    val linkedRoot = if (
                        studySource == "Quran" &&
                        quranStudyMode == "Word study"
                    ) {
                        item.rootLetters?.let(::findRootForSearch)
                    } else null
                    if (linkedRoot != null) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { onOpenRoot(linkedRoot) }) {
                            Text("Open root details · ${linkedRoot.letters}")
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("How well did you recall it?", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            missedCount++
                            if (missedPrompts.none { studyPromptKey(it) == studyPromptKey(item) }) {
                                missedPrompts = missedPrompts + item
                            }
                            lifetimeReviewed++
                            val key = "card_${studyPromptKey(item)}"
                            progressPrefs.edit()
                                .putInt("lifetime_reviewed", lifetimeReviewed)
                                .putInt("${key}_interval", 0)
                                .putLong("${key}_due", System.currentTimeMillis() + 10L * 60L * 1000L)
                                .apply()
                            index++
                            revealed = false
                        }) { Text("Review again") }
                        Button(onClick = {
                            knownCount++
                            lifetimeReviewed++
                            lifetimeRemembered++
                            val key = "card_${studyPromptKey(item)}"
                            val previousInterval = progressPrefs.getInt("${key}_interval", 0)
                            val nextInterval = if (previousInterval <= 0) 1 else (previousInterval * 2).coerceAtMost(60)
                            progressPrefs.edit()
                                .putInt("lifetime_reviewed", lifetimeReviewed)
                                .putInt("lifetime_remembered", lifetimeRemembered)
                                .putInt("${key}_interval", nextInterval)
                                .putLong("${key}_due", System.currentTimeMillis() + nextInterval.toLong() * 24L * 60L * 60L * 1000L)
                                .apply()
                            index++
                            revealed = false
                        }) { Text("Remembered") }
                    }
                } else {
                    Text("Try to recall the ${item.kind.lowercase()} before revealing the answer.", color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            skippedCount++
                            index++
                            revealed = false
                        }) { Text("Skip for now") }
                        Button(onClick = { revealed = true }) { Text("Reveal answer") }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("Each prompt has its own review schedule saved on this device. Remembered prompts return in 1, 2, 4, 8… day intervals (up to 60 days); missed prompts return to the due queue in 10 minutes. Qur'an study includes verse recall and curated word study across six reviewed surahs, including Al-Fatiha (1).", color = Muted, fontSize = 12.sp)
}
