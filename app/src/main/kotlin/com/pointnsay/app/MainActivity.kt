package com.pointnsay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class Screen { HOME, EXPLORE, HUNT, COLLECTION, SETTINGS, LAB }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = AppState(ProgressStore(this))
        setContent { App(state) }
    }
}

@Composable
fun App(state: AppState) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
    val home = { screen = Screen.HOME }
    if (!state.onboarded) {
        WelcomeScreen(state, onDone = home)
        return
    }
    when (screen) {
        Screen.HOME ->
            HomeScreen(
                state = state,
                onExplore = { screen = Screen.EXPLORE },
                onHunt = { screen = Screen.HUNT },
                onCollection = { screen = Screen.COLLECTION },
                onSettings = { screen = Screen.SETTINGS },
                onLab = if (BuildConfig.DEBUG) ({ screen = Screen.LAB }) else null,
            )
        Screen.EXPLORE -> ExploreScreen(state, home)
        Screen.HUNT -> HuntScreen(state, home)
        Screen.COLLECTION -> CollectionScreen(state, home)
        Screen.SETTINGS -> SettingsScreen(state, home)
        Screen.LAB -> LabScreen(state, home)
    }
}
