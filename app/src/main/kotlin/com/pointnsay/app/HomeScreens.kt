package com.pointnsay.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pointnsay.core.AgeMode
import com.pointnsay.core.Direction
import com.pointnsay.core.ParentalGate

@Composable
fun HomeScreen(
    state: AppState,
    onExplore: () -> Unit,
    onHunt: () -> Unit,
    onCollection: () -> Unit,
    onSettings: () -> Unit,
    onLab: (() -> Unit)?,
) {
    val wobble by rememberInfiniteTransition(label = "title").animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "wobble",
    )
    Column(
        Modifier.fillMaxSize().background(Pal.cream).statusBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Point\n& Say",
            modifier = Modifier.rotate(wobble),
            color = Pal.ink,
            fontSize = 56.sp,
            lineHeight = 58.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Text(
            if (state.direction == Direction.LEARN_URDU) "Learning Urdu" else "Learning English",
            color = Pal.muted,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        ChunkyButton("Hunt", onHunt, Modifier.fillMaxWidth(), color = Pal.coral)
        ChunkyButton("Explore", onExplore, Modifier.fillMaxWidth(), color = Pal.teal)
        ChunkyButton("My words", onCollection, Modifier.fillMaxWidth(), color = Pal.sun)
        ChunkyButton("For grown-ups", onSettings, Modifier.fillMaxWidth(), color = Pal.grape)
        if (onLab != null) ChunkyButton("Lab (debug)", onLab, Modifier.fillMaxWidth(), color = Pal.white)
    }
}

private data class ModeChoice(val mode: AgeMode, val title: String, val ages: String)

private val ModeChoices =
    listOf(
        ModeChoice(AgeMode.LITTLE, "Little explorer", "4 to 7"),
        ModeChoice(AgeMode.EXPLORER, "Explorer", "8 to 12"),
        ModeChoice(AgeMode.PLUS, "Plus", "13 and up"),
    )

/** First-launch picker: who is playing, and which language they are learning. */
@Composable
fun WelcomeScreen(
    state: AppState,
    onDone: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Pal.cream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Who is playing?", color = Pal.ink, fontSize = 32.sp, fontWeight = FontWeight.Black)
        ModeChoices.forEach { choice ->
            ChunkyButton(
                "${choice.title}\n${choice.ages}",
                { state.chooseMode(choice.mode) },
                Modifier.fillMaxWidth(),
                color = if (state.mode == choice.mode) Pal.teal else Pal.white,
            )
        }
        Text("I want to learn", color = Pal.ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
        ChunkyButton(
            "Urdu words",
            { state.chooseDirection(Direction.LEARN_URDU) },
            Modifier.fillMaxWidth(),
            color = if (state.direction == Direction.LEARN_URDU) Pal.sun else Pal.white,
        )
        ChunkyButton(
            "English words",
            { state.chooseDirection(Direction.LEARN_ENGLISH) },
            Modifier.fillMaxWidth(),
            color = if (state.direction == Direction.LEARN_ENGLISH) Pal.sun else Pal.white,
        )
        ChunkyButton("Let's go", {
            state.finishOnboarding()
            onDone()
        }, Modifier.fillMaxWidth(), color = Pal.coral)
    }
}

/** Parent area behind a gate (PRD section 7). Changes mode and language. */
@Composable
fun SettingsScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    var unlocked by remember { mutableStateOf(false) }
    ScreenFrame("For grown-ups", onBack) {
        if (!unlocked) {
            GateStep(onPassed = { unlocked = true })
        } else {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Age mode", color = Pal.ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                ModeChoices.forEach { choice ->
                    ChunkyButton(
                        "${choice.title} (${choice.ages})",
                        { state.chooseMode(choice.mode) },
                        Modifier.fillMaxWidth(),
                        color = if (state.mode == choice.mode) Pal.teal else Pal.white,
                    )
                }
                Text("Language", color = Pal.ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                ChunkyButton(
                    "Learn Urdu",
                    { state.chooseDirection(Direction.LEARN_URDU) },
                    Modifier.fillMaxWidth(),
                    color = if (state.direction == Direction.LEARN_URDU) Pal.sun else Pal.white,
                )
                ChunkyButton(
                    "Learn English",
                    { state.chooseDirection(Direction.LEARN_ENGLISH) },
                    Modifier.fillMaxWidth(),
                    color = if (state.direction == Direction.LEARN_ENGLISH) Pal.sun else Pal.white,
                )
                Text(
                    "Camera pictures are checked on this phone and are never saved or sent anywhere.",
                    color = Pal.muted,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun GateStep(onPassed: () -> Unit) {
    val challenge = remember { ParentalGate.challenge(System.nanoTime()) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Grown-ups only", color = Pal.ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(challenge.question, color = Pal.ink, fontSize = 20.sp)
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                wrong = false
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        if (wrong) Text("Not quite. Try again.", color = Pal.coral, fontSize = 16.sp)
        ChunkyButton(
            "Open",
            { if (ParentalGate.isCorrect(challenge, input)) onPassed() else wrong = true },
            color = Pal.teal,
        )
    }
}
