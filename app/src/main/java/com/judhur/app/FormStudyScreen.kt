package com.judhur.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun FormStudyScreen() {
    var selectedForm by remember { mutableIntStateOf(1) }
    var root by remember { mutableStateOf("كتب") }
    val study = formStudyByNumber(selectedForm)!!
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("THE TEN DERIVED FORMS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text("الأَوْزَانُ الصَّرْفِيَّة", color = DeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("A reference for the common patterns of the ten derived triliteral forms. Select a form to study its principal patterns.", color = Muted, fontSize = 14.sp)
        OutlinedTextField(
            value = root, onValueChange = { root = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Root for reference (جذر)") },
            placeholder = { Text("كتب") }
        )
        Text("Choose a form", color = Ink, fontWeight = FontWeight.SemiBold)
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
                Text(study.name, color = DeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Root entered: ${root.ifBlank { "—" }}", color = Muted, fontSize = 12.sp)
                FormPatternLine("Past · المَاضِي", study.past)
                FormPatternLine("Present · المُضَارِع", study.present)
                FormPatternLine("Verbal noun · المَصْدَر", study.verbalNoun)
                FormPatternLine("Active participle · اِسْمُ الفَاعِل", study.activeParticiple)
                FormPatternLine("Passive participle · اِسْمُ المَفْعُول", study.passiveParticiple)
                Divider(color = PalePurple)
                Text("Meaning and usage", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(study.note, color = Ink, fontSize = 14.sp)
            }
        }
        Text("Important: these are وزن patterns, not automatically generated conjugations for the entered root. Form I has multiple lexical patterns; weak, hamzated, and doubled roots can require additional changes. A form’s meaning must be checked against actual usage.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun FormPatternLine(label: String, pattern: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(pattern, color = DeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Medium)
    }
}
