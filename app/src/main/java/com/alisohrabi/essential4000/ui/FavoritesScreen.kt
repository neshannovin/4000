package com.alisohrabi.essential4000.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alisohrabi.essential4000.AppState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    state: AppState,
    onBack: () -> Unit,
    onOpenStudy: (List<Int>, Int, String) -> Unit
) {
    val words = state.words.filter { state.isFavorite(it.id) }
    val speaker = state.speaker
    val title = "نشان‌شده‌ها"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("$title (${words.size.toFaDigits()})", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF4F46E5),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (words.isEmpty()) {
                item { EmptyState("هنوز لغتی نشان نکرده‌اید. روی ستارهٔ کنار هر لغت بزنید.") }
            }
            itemsIndexed(words, key = { _, w -> w.id }) { index, w ->
                WordRow(
                    word = w,
                    badge = w.unit.toFaDigits(),
                    isFavorite = true,
                    isSpeaking = speaker.speakingId == "w-${w.id}",
                    onSpeak = { speaker.speak(w.word, "w-${w.id}") },
                    onToggleFavorite = { state.toggleFavorite(w.id) },
                    onClick = { onOpenStudy(words.map { it.id }, index, title) }
                )
            }
        }
    }
}
