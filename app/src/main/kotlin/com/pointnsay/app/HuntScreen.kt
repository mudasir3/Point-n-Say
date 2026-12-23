package com.pointnsay.app

import android.os.SystemClock
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pointnsay.core.HuntPlanner
import com.pointnsay.core.HuntRound
import com.pointnsay.core.HuntSession
import com.pointnsay.core.HuntStatus
import com.pointnsay.core.Stabilizer
import com.pointnsay.core.WordList
import com.pointnsay.core.WordMatcher
import kotlinx.coroutines.delay

private const val TICK_MS = 250L

/** The core game: the app names a word, the player finds that object with the camera. */
@Composable
fun HuntScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    val matcher = remember { WordMatcher(WordList.ALL) }
    val stabilizer = remember { Stabilizer() }
    val foundBefore = remember { state.foundIds }
    val session =
        remember {
            val plan =
                HuntPlanner.plan(WordList.ALL, state.mode, state.unlockedPacks(), state.foundIds, System.nanoTime())
            HuntSession(plan, state.mode)
        }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var round by remember { mutableStateOf(session.startRound(now)) }
    var done by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(TICK_MS)
            now = SystemClock.elapsedRealtime()
        }
    }

    fun foundNow() {
        val current = round ?: return
        val t = SystemClock.elapsedRealtime()
        if (current.status(t) is HuntStatus.Running && current.found(t) == HuntStatus.Found) {
            state.markFound(current.target.id)
            speaker.speak(current.target.target(state.direction), state.direction)
        }
        now = t
    }

    fun skipNow() {
        val t = SystemClock.elapsedRealtime()
        round?.skip(t)
        now = t
    }

    fun next() {
        val current = round ?: return
        session.finishRound(current.status(now))
        stabilizer.reset()
        done++
        round = session.startRound(SystemClock.elapsedRealtime())
    }

    ScreenFrame("Hunt", onBack) {
        val current = round
        if (current == null) {
            HuntSummary(session, state, foundBefore, onBack)
        } else {
            CameraGate {
                HuntRoundView(
                    round = current,
                    state = state,
                    speaker = speaker,
                    position = done + 1,
                    total = session.targets.size,
                    now = now,
                    onDetections = { detections ->
                        if (current.status(SystemClock.elapsedRealtime()) is HuntStatus.Running) {
                            val key = matcher.best(detections, setOf(current.target.id))?.id
                            if (stabilizer.onFrame(SystemClock.elapsedRealtime(), key) == current.target.id) foundNow()
                        }
                    },
                    onManualFound = ::foundNow,
                    onSkip = ::skipNow,
                    onNext = ::next,
                )
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun HuntRoundView(
    round: HuntRound,
    state: AppState,
    speaker: Speaker,
    position: Int,
    total: Int,
    now: Long,
    onDetections: (List<com.pointnsay.core.Detection>) -> Unit,
    onManualFound: () -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val status = round.status(now)
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$position of $total", color = Pal.ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
            val left = (status as? HuntStatus.Running)?.secondsLeft
            if (left != null) {
                Text(
                    "${left}s",
                    color = if (left <= 10) Pal.coral else Pal.ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
        WordCard(round.target, state.direction, speaker)
        if ((status as? HuntStatus.Running)?.hintVisible == true) {
            Text(
                "Hint: it is a ${round.target.known(state.direction)}. Try the ${round.target.pack.title.lowercase()}.",
                color = Pal.ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        CameraLabelView(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(3.dp, Pal.ink, RoundedCornerShape(24.dp)),
            onDetections,
        )
        when (status) {
            is HuntStatus.Running ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.mode.manualConfirm) {
                        ChunkyButton("I found it", onManualFound, Modifier.weight(1f), color = Pal.teal)
                    }
                    if (status.canSkip) ChunkyButton("Skip", onSkip, Modifier.weight(1f), color = Pal.white)
                }
            HuntStatus.Found -> ResultRow("Found it!", Pal.teal, onNext)
            HuntStatus.TimedOut -> ResultRow("Time is up", Pal.sun, onNext)
            HuntStatus.Skipped -> ResultRow("Skipped", Pal.white, onNext)
        }
    }
}

@Composable
private fun ResultRow(
    message: String,
    color: androidx.compose.ui.graphics.Color,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(message, color = Pal.ink, fontSize = 28.sp, fontWeight = FontWeight.Black)
        ChunkyButton("Next", onNext, Modifier.fillMaxWidth(), color = color)
    }
}

@Composable
private fun HuntSummary(
    session: HuntSession,
    state: AppState,
    foundBefore: Set<String>,
    onDone: () -> Unit,
) {
    val newWords = session.finishedRounds.count { it.second == HuntStatus.Found && it.first.id !in foundBefore }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            if (session.targets.isEmpty()) {
                "No words to hunt yet."
            } else {
                "You found ${session.foundCount} of ${session.targets.size}!"
            },
            color = Pal.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
        )
        if (newWords > 0) {
            Text(
                "$newWords new words in your collection",
                color = Pal.teal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        session.finishedRounds.forEach { (word, status) ->
            val mark = if (status == HuntStatus.Found) "✓" else "·"
            Text(
                "$mark  ${word.target(state.direction)}  ${word.known(state.direction)}",
                color = Pal.ink,
                fontSize = 20.sp,
            )
        }
        ChunkyButton("Done", onDone, Modifier.fillMaxWidth(), color = Pal.coral)
    }
}
