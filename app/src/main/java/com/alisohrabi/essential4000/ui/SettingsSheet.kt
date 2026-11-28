package com.alisohrabi.essential4000.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alisohrabi.essential4000.AppState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(state: AppState, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Rtl {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("تنظیمات تلفظ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                val percent = (state.speechRate * 100).roundToInt()
                Text("سرعت پخش: ${percent.toFaDigits()}٪", style = MaterialTheme.typography.bodyLarge)
                Slider(
                    value = state.speechRate,
                    onValueChange = { state.updateRate(it) },
                    valueRange = 0.4f..1.4f,
                    steps = 9
                )

                Text("لهجه", style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = !state.accentUk,
                        onClick = { state.updateAccent(false) },
                        label = { Text("آمریکایی") }
                    )
                    FilterChip(
                        selected = state.accentUk,
                        onClick = { state.updateAccent(true) },
                        label = { Text("بریتانیایی") }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("پخش خودکار تلفظ", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "با رفتن به هر کارت، تلفظ لغت پخش شود",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = state.autoPlay, onCheckedChange = { state.updateAutoPlay(it) })
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { state.speaker.speak("Hello! Welcome to four thousand essential English words.", "test") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Text("  آزمایش صدا")
                }
            }
        }
    }
}
