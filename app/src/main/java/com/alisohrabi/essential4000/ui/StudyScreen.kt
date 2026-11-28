package com.alisohrabi.essential4000.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alisohrabi.essential4000.AppState
import com.alisohrabi.essential4000.data.Word
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun StudyScreen(
    state: AppState,
    ids: List<Int>,
    start: Int,
    title: String,
    onBack: () -> Unit
) {
    val words = remember(ids) { ids.mapNotNull { state.wordById[it] } }
    if (words.isEmpty()) {
        EmptyState("لغتی برای نمایش وجود ندارد")
        return
    }

    val pagerState = rememberPagerState(initialPage = start.coerceIn(0, words.size - 1)) { words.size }
    val scope = rememberCoroutineScope()
    val speaker = state.speaker
    val page = pagerState.currentPage.coerceIn(0, words.size - 1)
    val current = words[page]

    LaunchedEffect(page) {
        if (state.autoPlay) {
            delay(350)
            speaker.speak(words[page].word, "w-${words[page].id}")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, fontWeight = FontWeight.Bold)
                        Text(
                            "${(page + 1).toFaDigits()} از ${words.size.toFaDigits()}",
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
                    val fav = state.isFavorite(current.id)
                    IconButton(onClick = { state.toggleFavorite(current.id) }) {
                        Icon(
                            imageVector = if (fav) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "نشان‌گذاری",
                            tint = if (fav) Amber else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF4F46E5),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
                Ltr {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                            enabled = page > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                            Text("قبلی")
                        }
                        FilledTonalIconButton(
                            onClick = { speaker.speak(current.word, "w-${current.id}") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "تلفظ")
                        }
                        Button(
                            onClick = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
                            enabled = page < words.size - 1,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("بعدی")
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Ltr {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                LinearProgressIndicator(
                    progress = { (page + 1f) / words.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = Amber
                )
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp
                ) { index ->
                    WordCard(state = state, word = words[index])
                }
            }
        }
    }
}

@Composable
private fun WordCard(state: AppState, word: Word) {
    val speaker = state.speaker
    val wordId = "w-${word.id}"
    val definitionId = "d-${word.id}"
    val exampleId = "e-${word.id}"
    val wordSpeaking = speaker.speakingId == wordId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---------- Hero card: word + IPA + Persian meaning ----------
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(unitBrush(word.unit))
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "UNIT ${word.unit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = word.word,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { speaker.speak(word.word, wordId) }
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "/${word.ipa}/",
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.4f))
                    )
                    Spacer(Modifier.height(14.dp))
                    Rtl {
                        Text(
                            text = word.fa,
                            fontSize = 24.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { speaker.speak(word.word, wordId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF312E81)
                            )
                        ) {
                            Icon(
                                imageVector = if (wordSpeaking) Icons.Filled.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("تلفظ")
                        }
                        OutlinedButton(
                            onClick = { speaker.speak(word.word, wordId, slow = true) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("آهسته")
                        }
                    }
                }
            }
        }

        // ---------- Sentence 1: definition ----------
        SentenceCard(
            title = "Definition",
            subtitle = "جملهٔ توضیح لغت",
            icon = Icons.Filled.Lightbulb,
            accent = Color(0xFF0EA5E9),
            text = word.definition,
            word = word.word,
            speaking = speaker.speakingId == definitionId,
            onClick = { speaker.speak(word.definition, definitionId) }
        )

        // ---------- Sentence 2: example of usage ----------
        SentenceCard(
            title = "Example",
            subtitle = "کاربرد لغت در جمله",
            icon = Icons.Filled.FormatQuote,
            accent = Color(0xFF10B981),
            text = word.example,
            word = word.word,
            speaking = speaker.speakingId == exampleId,
            onClick = { speaker.speak(word.example, exampleId) }
        )

        Rtl {
            Text(
                text = "برای شنیدن تلفظ، روی لغت یا هر جمله بزنید",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SentenceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    text: String,
    word: String,
    speaking: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (speaking) BorderStroke(2.dp, accent) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    imageVector = if (speaking) Icons.Filled.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "پخش جمله",
                    tint = accent
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = highlightWord(text, word, accent),
                fontSize = 19.sp,
                lineHeight = 29.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
