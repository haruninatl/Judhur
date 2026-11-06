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

private val FormPurple = Color(0xFF7050A8)
private val FormDeepPurple = Color(0xFF4D347B)
private val FormPalePurple = Color(0xFFF0EAF8)
private val FormInk = Color(0xFF292432)
private val FormMuted = Color(0xFF777180)

@Composable
internal fun FormStudyScreen() {
    var selectedForm by remember { mutableIntStateOf(1) }
    var root by remember { mutableStateOf("كتب") }
    val study = formStudyByNumber(selectedForm)!!
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("THE TEN DERIVED FORMS", color = FormPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text("الأَوْزَانُ الصَّرْفِيَّة", color = FormDeepPurple, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("A reference for the common patterns of the ten derived triliteral forms. Select a form to study its principal patterns.", color = FormMuted, fontSize = 14.sp)
        OutlinedTextField(
            value = root, onValueChange = { root = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Root for reference (جذر)") },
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
                Text("Root entered: ${root.ifBlank { "—" }}", color = FormMuted, fontSize = 12.sp)
                FormPatternLine("Past · المَاضِي", study.past)
                FormPatternLine("Present · المُضَارِع", study.present)
                FormPatternLine("Verbal noun · المَصْدَر", study.verbalNoun)
                FormPatternLine("Active participle · اِسْمُ الفَاعِل", study.activeParticiple)
                FormPatternLine("Passive participle · اِسْمُ المَفْعُول", study.passiveParticiple)
                Divider(color = FormPalePurple)
                Text("Meaning and usage", color = FormPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(study.note, color = FormInk, fontSize = 14.sp)
            }
        }
        Text("Important: these are وزن patterns, not automatically generated conjugations for the entered root. Form I has multiple lexical patterns; weak, hamzated, and doubled roots can require additional changes. A form’s meaning must be checked against actual usage.", color = FormMuted, fontSize = 12.sp)
    }
}

@Composable
private fun FormPatternLine(label: String, pattern: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = FormMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(pattern, color = FormDeepPurple, fontSize = 21.sp, fontWeight = FontWeight.Medium)
    }
}
