package com.pointnsay.app

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pointnsay.core.Direction
import com.pointnsay.core.Stabilizer
import com.pointnsay.core.Word
import com.pointnsay.core.WordList
import com.pointnsay.core.WordMatcher

/** Free camera mode: point at something, tap the card to hear it. No score, no pressure. */
@Composable
fun ExploreScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    val matcher = remember { WordMatcher(WordList.ALL) }
    val stabilizer = remember { Stabilizer() }
    var shown by remember { mutableStateOf<Word?>(null) }

    ScreenFrame("Explore", onBack) {
        CameraGate {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CameraLabelView(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(3.dp, Pal.ink, RoundedCornerShape(24.dp)),
                ) { detections ->
                    val key = matcher.best(detections)?.id
                    stabilizer.onFrame(SystemClock.elapsedRealtime(), key)?.let { id ->
                        WordList.byId(id)?.let { word ->
                            shown = word
                            speaker.speak(word.target(state.direction), state.direction)
                        }
                    }
                }
                WordCard(shown, state.direction, speaker)
            }
        }
    }
}

/** Shows a word in the language being learned, with a bridge word and a tap-to-hear button. */
@Composable
fun WordCard(
    word: Word?,
    direction: Direction,
    speaker: Speaker,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Pal.white)
            .border(3.dp, Pal.ink, shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (word == null) {
            Text("Point at something nearby…", color = Pal.muted, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        } else {
            Text(
                word.target(direction),
                color = Pal.ink,
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
            word.roman(direction)?.let { Text(it, color = Pal.muted, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            Text(word.known(direction), color = Pal.ink, fontSize = 22.sp)
            ChunkyButton("Hear it", { speaker.speak(word.target(direction), direction) }, color = Pal.sun)
            if (!speaker.canSpeak(direction)) {
                Text("No voice for this language on this phone yet.", color = Pal.muted, fontSize = 13.sp)
            }
        }
    }
}
