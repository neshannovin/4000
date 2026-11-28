package com.alisohrabi.essential4000.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alisohrabi.essential4000.AppState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitScreen(
    state: AppState,
    unit: Int,
    onBack: () -> Unit,
    onOpenStudy: (List<Int>, Int, String) -> Unit
) {
    val words = state.units[unit].orEmpty()
    val ids = remember(unit) { words.map { it.id } }
    val title = "درس ${unit.toFaDigits()}"
    val speaker = state.speaker

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, fontWeight = FontWeight.Bold)
                        Text(
                            "Unit $unit • ${words.size.toFaDigits()} لغت",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = { if (ids.isNotEmpty()) onOpenStudy(ids, 0, title) }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "شروع مرور")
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
            item {
                Card(
                    onClick = { if (ids.isNotEmpty()) onOpenStudy(ids, 0, title) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(unitBrush(unit))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Style, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مرور فلش‌کارتی این درس", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "لغت، معنی، تلفظ و دو جمله برای هر واژه",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                    }
                }
            }
            itemsIndexed(words, key = { _, w -> w.id }) { index, w ->
                WordRow(
                    word = w,
                    badge = (index + 1).toFaDigits(),
                    isFavorite = state.isFavorite(w.id),
                    isSpeaking = speaker.speakingId == "w-${w.id}",
                    onSpeak = { speaker.speak(w.word, "w-${w.id}") },
                    onToggleFavorite = { state.toggleFavorite(w.id) },
                    onClick = { onOpenStudy(ids, index, title) }
                )
            }
        }
    }
}
