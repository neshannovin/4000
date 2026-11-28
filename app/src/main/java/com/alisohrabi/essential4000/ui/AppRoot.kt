package com.alisohrabi.essential4000.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.alisohrabi.essential4000.AppState

sealed interface Screen {
    data object Home : Screen
    data object Favorites : Screen
    data class UnitWords(val unit: Int) : Screen
    data class Study(val ids: List<Int>, val start: Int, val title: String) : Screen
}

@Composable
fun AppRoot(state: AppState) {
    var stack by remember { mutableStateOf<List<Screen>>(listOf(Screen.Home)) }
    val push: (Screen) -> Unit = { screen -> stack = stack + screen }
    val pop: () -> Unit = { if (stack.size > 1) stack = stack.dropLast(1) }
    val current = stack.last()
    val holder = rememberSaveableStateHolder()

    BackHandler(enabled = stack.size > 1) { pop() }

    LaunchedEffect(current) { state.speaker.stop() }

    // Persian UI => right-to-left layout
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Crossfade(targetState = current, label = "screen") { screen ->
            holder.SaveableStateProvider(key = screen.toString()) {
                when (screen) {
                    Screen.Home -> HomeScreen(
                        state = state,
                        onOpenUnit = { push(Screen.UnitWords(it)) },
                        onOpenFavorites = { push(Screen.Favorites) },
                        onOpenStudy = { ids, start, title -> push(Screen.Study(ids, start, title)) }
                    )

                    Screen.Favorites -> FavoritesScreen(
                        state = state,
                        onBack = pop,
                        onOpenStudy = { ids, start, title -> push(Screen.Study(ids, start, title)) }
                    )

                    is Screen.UnitWords -> UnitScreen(
                        state = state,
                        unit = screen.unit,
                        onBack = pop,
                        onOpenStudy = { ids, start, title -> push(Screen.Study(ids, start, title)) }
                    )

                    is Screen.Study -> StudyScreen(
                        state = state,
                        ids = screen.ids,
                        start = screen.start,
                        title = screen.title,
                        onBack = pop
                    )
                }
            }
        }
    }
}
