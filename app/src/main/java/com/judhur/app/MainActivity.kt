package com.judhur.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF7050A8)
private val DeepPurple = Color(0xFF4D347B)
private val PalePurple = Color(0xFFF0EAF8)
private val Ink = Color(0xFF292432)
private val Muted = Color(0xFF777180)
private val Paper = Color(0xFFFCFAFE)

private data class Word(val arabic: String, val pattern: String, val meaning: String)
private data class Root(val letters: String, val gloss: String, val words: List<Word>)

private val roots = listOf(
    Root("كتب", "writing and recording", listOf(
        Word("كَتَبَ", "فَعَلَ", "he wrote"),
        Word("كِتَاب", "فِعَال", "book"),
        Word("كَاتِب", "فَاعِل", "writer"),
        Word("مَكْتُوب", "مَفْعُول", "written")
    )),
    Root("علم", "knowledge and knowing", listOf(
        Word("عَلِمَ", "فَعِلَ", "he knew"),
        Word("عِلْم", "فِعْل", "knowledge"),
        Word("عَالِم", "فَاعِل", "scholar / one who knows"),
        Word("مَعْلُوم", "مَفْعُول", "known")
    )),
    Root("درس", "studying and learning", listOf(
        Word("دَرَسَ", "فَعَلَ", "he studied"),
        Word("دَرْس", "فَعْل", "lesson"),
        Word("دَارِس", "فَاعِل", "one who studies"),
        Word("مَدْرُوس", "مَفْعُول", "studied")
    ))
)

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
    var tab by remember { mutableStateOf("Explore") }
    var selected by remember { mutableStateOf<Root?>(null) }
    val letters = query.filter { it.isLetter() }
    val match = roots.firstOrNull { it.letters == letters }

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
            listOf("Explore", "Patterns", "Practice").forEach { label ->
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
                    Text("Try كتب, علم, or درس.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it; selected = null },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text("اكتب الجذر هنا", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { selected = match }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text("Explore root")
                    }
                    Spacer(Modifier.height(18.dp))
                    if (selected != null) {
                        RootDetail(selected!!)
                    } else if (query.isNotBlank()) {
                        if (match != null) RootCard(match) { selected = match }
                        else InfoCard("This starter dictionary is intentionally small. This root has not been added yet.")
                    } else {
                        Text("START EXPLORING", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.height(10.dp))
                        roots.forEach { root ->
                            RootCard(root) { selected = root; query = root.letters }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
                "Patterns" -> {
                    Text("MORPHOLOGY PATTERNS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("See the pattern beneath the word", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Patterns (أوزان) help describe how root letters are shaped into words. They are useful guides, not automatic translations.", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))
                    PatternCard("فَعَلَ", "Basic past-tense verb", "كَتَبَ · دَرَسَ")
                    PatternCard("فَاعِل", "Often an active participle", "كَاتِب · دَارِس")
                    PatternCard("مَفْعُول", "Often a passive participle", "مَكْتُوب · مَدْرُوس")
                    PatternCard("فِعَال", "A noun pattern", "كِتَاب")
                }
                else -> PracticeScreen()
            }
        }
        Divider(color = PalePurple)
        Text("Judhur is a growing study tool. Starter entries are introductory, not an exhaustive lexicon.", modifier = Modifier.fillMaxWidth().padding(18.dp), color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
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

@Composable
private fun PracticeScreen() {
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    val items = listOf(
        Triple("كَاتِب", "ك ت ب", "Writer — related to writing"),
        Triple("مَدْرُوس", "د ر س", "Studied — passive participle"),
        Triple("عِلْم", "ع ل م", "Knowledge")
    )
    val item = items[index]
    Text("PRACTICE", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    Spacer(Modifier.height(8.dp))
    Text("Build recognition, one root at a time", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("WHAT ROOT DO YOU SEE?", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text(item.first, color = DeepPurple, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            if (revealed) {
                Text(item.second, color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(item.third, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
            } else {
                Text("Think about the root letters.", color = Muted, fontSize = 14.sp)
            }
            Spacer(Modifier.height(18.dp))
            Button(onClick = { if (revealed) index = (index + 1) % items.size; revealed = !revealed }) {
                Text(if (revealed) "Next word" else "Reveal answer")
            }
        }
    }
}
