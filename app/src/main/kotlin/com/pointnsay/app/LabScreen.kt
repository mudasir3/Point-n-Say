package com.pointnsay.app

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pointnsay.core.Detection
import com.pointnsay.core.Lab
import com.pointnsay.core.LabSample
import com.pointnsay.core.WordList
import com.pointnsay.core.WordMatcher

private const val GATE_TARGET_WORDS = 80

/**
 * Phase 0 recognition test (PRD section 10, Gate 1). Debug builds only: it shows raw recognizer
 * labels, which players never see. Pick a word, point at that object, capture. Repeat at least
 * three times per object in different light, then share the CSV.
 */
@Composable
fun LabScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val matcher = remember { WordMatcher(WordList.ALL) }
    var index by remember { mutableIntStateOf(0) }
    var live by remember { mutableStateOf(emptyList<Detection>()) }
    val word = WordList.ALL[index]
    val samples = state.labSamples.toList()
    val stats = Lab.evaluate(samples, matcher)
    val passing = Lab.passing(stats).size

    ScreenFrame("Lab (Gate 1)", onBack) {
        CameraGate {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CameraLabelView(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(3.dp, Pal.ink, RoundedCornerShape(24.dp)),
                ) { live = it.sortedByDescending { d -> d.confidence }.take(LIVE_ROWS) }
                live.forEach { Text("${it.label}  ${"%.2f".format(it.confidence)}", color = Pal.ink, fontSize = 14.sp) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChunkyButton("‹", { index = (index - 1 + WordList.ALL.size) % WordList.ALL.size }, color = Pal.sun)
                    Text(
                        "${word.en} (${samples.count { it.wordId == word.id }})",
                        color = Pal.ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                    )
                    ChunkyButton("›", { index = (index + 1) % WordList.ALL.size }, color = Pal.sun)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChunkyButton(
                        "Capture",
                        { state.labSamples.add(LabSample(word.id, live)) },
                        Modifier.weight(1f),
                        color = Pal.teal,
                    )
                    ChunkyButton("Share CSV", { shareCsv(context, samples) }, Modifier.weight(1f), color = Pal.white)
                    ChunkyButton("Clear", { state.labSamples.clear() }, Modifier.weight(1f), color = Pal.coral)
                }
                Text(
                    "Gate 1: $passing of ${stats.size} tested words pass (need $GATE_TARGET_WORDS)",
                    color = Pal.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                LazyColumn(Modifier.weight(0.6f)) {
                    items(stats, key = { it.wordId }) { s ->
                        val rate = "%.0f".format(s.correctRate * PERCENT)
                        val falseRate = "%.1f".format(s.falseAcceptRate * PERCENT)
                        Text(
                            "${if (s.passes()) "PASS" else "----"} ${s.wordId}: " +
                                "$rate% correct, $falseRate% false (${s.samples})",
                            fontSize = 13.sp,
                            color = Pal.ink,
                        )
                    }
                }
            }
        }
    }
}

private const val LIVE_ROWS = 4
private const val PERCENT = 100

private fun shareCsv(
    context: android.content.Context,
    samples: List<LabSample>,
) {
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, Lab.toCsv(samples))
        }
    context.startActivity(Intent.createChooser(send, "Share Lab CSV"))
}
