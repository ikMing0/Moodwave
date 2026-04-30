import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.random.Random

/* ───────────────────────────────────────────
   TodayPage — main two-column layout
   ─────────────────────────────────────────── */

@Composable
fun TodayPage() {
    var selectedPack by remember { mutableStateOf(0) }
    var showAiSuggestion by remember { mutableStateOf(true) }
    var selectedMood by remember { mutableStateOf(2) }
    var energy by remember { mutableStateOf(0.65f) }
    var noteText by remember { mutableStateOf("") }
    val packNames = listOf("Rain forest", "Deep space", "Café window", "Ocean cliff")

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(start = 28.dp, end = 16.dp, top = 28.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HeroCard()
            MoodSelectorCard(selectedMood = selectedMood, onMoodSelected = { selectedMood = it }, energy = energy, onEnergyChanged = { energy = it })
            TodaysNoteCard(noteText = noteText, onNoteChanged = { noteText = it }, onSave = {
                if (noteText.isNotBlank()) {
                    val mood = moods()[selectedMood]
                    AppViewModel.addEntry(
                        emoji = mood.emoji,
                        title = noteText.take(30).trim(),
                        text = noteText,
                        mood = mood.key,
                        energy = (energy * 100).toInt(),
                        soundscape = packNames.getOrNull(selectedPack)
                    )
                    noteText = ""
                }
            })
            SoundscapePackCard(selectedPack = selectedPack, onSelectPack = { selectedPack = it })
        }

        Column(
            modifier = Modifier.width(272.dp).fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(end = 28.dp, top = 28.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            NowPlayingCard()
            MiniCalendarCard()
            MoodDistributionCard()
            if (showAiSuggestion) {
                AiSuggestionCard(
                    onDismiss = { showAiSuggestion = false },
                    onTryIt = { selectedPack = 3; showAiSuggestion = false }
                )
            }
        }
    }
}

/* ───────────────────────────────────────────
   Section label helper
   ─────────────────────────────────────────── */

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = MwTheme.text3,
        fontFamily = MwTheme.sansFont
    )
}

/* ───────────────────────────────────────────
   LEFT 1 — Hero Card
   ─────────────────────────────────────────── */

@Composable
private fun HeroCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MwTheme.accentLight,
                        MwTheme.tealLight,
                        MwTheme.amberLight
                    )
                ),
                shape = RoundedCornerShape(MwTheme.cornerXl)
            )
            .padding(22.dp)
    ) {
        Column {
            val now = java.time.LocalDateTime.now()
            val hour = now.hour
            val timeIcon = when { hour < 6 -> "🌙"; hour < 12 -> "☀️"; hour < 18 -> "🌤️"; else -> "🌙" }
            val greeting = when { hour < 12 -> I18n.s.goodMorning; hour < 18 -> I18n.s.goodAfternoon; else -> I18n.s.goodEvening }
            val timeStr = now.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
            val dayStr = now.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault())
            Text(
                text = "$timeIcon $dayStr · $timeStr",
                fontSize = 11.5.sp,
                color = MwTheme.accent,
                fontFamily = MwTheme.sansFont,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${greeting}\n${I18n.s.howAreYou}",
                fontSize = 24.sp,
                fontFamily = MwTheme.serifFont,
                fontWeight = FontWeight.SemiBold,
                color = MwTheme.accentDark,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = I18n.s.heroSub,
                fontSize = 13.sp,
                color = MwTheme.text2,
                fontFamily = MwTheme.sansFont
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Streak pill
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(MwTheme.cornerXl))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🔥 ${AppViewModel.streak}-${I18n.s.streakKeepGoing}",
                        fontSize = 11.5.sp,
                        color = MwTheme.text1,
                        fontFamily = MwTheme.sansFont,
                        fontWeight = FontWeight.Medium
                    )
                }
                // Check-in pill
                Box(
                    modifier = Modifier
                        .background(MwTheme.tealLight, RoundedCornerShape(MwTheme.cornerXl))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "✓ ${I18n.s.checkInDone}",
                        fontSize = 11.5.sp,
                        color = MwTheme.teal,
                        fontFamily = MwTheme.sansFont,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ───────────────────────────────────────────
   LEFT 2 — Mood Selector Card
   ─────────────────────────────────────────── */

private data class MoodOption(val emoji: String, val key: String, val displayLabel: String)

private fun moods() = listOf(
    MoodOption("😔", "Low", I18n.s.moodLow),
    MoodOption("😕", "Meh", I18n.s.moodMeh),
    MoodOption("😌", "Calm", I18n.s.moodCalm),
    MoodOption("😄", "Happy", I18n.s.moodHappy),
    MoodOption("🤩", "Elated", I18n.s.moodElated)
)

@Composable
private fun MoodSelectorCard(selectedMood: Int = 2, onMoodSelected: (Int) -> Unit = {}, energy: Float = 0.65f, onEnergyChanged: (Float) -> Unit = {}) {

    CardContainer {
        SectionLabel(I18n.s.pickYourMood.uppercase())
        Spacer(Modifier.height(12.dp))

        // Mood row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            moods().forEachIndexed { index, mood ->
                val isSelected = index == selectedMood
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) MwTheme.accentLight else Color.Transparent,
                            RoundedCornerShape(MwTheme.cornerMd)
                        )
                        .then(
                            if (isSelected) Modifier.border(
                                1.dp, MwTheme.accent2,
                                RoundedCornerShape(MwTheme.cornerMd)
                            ) else Modifier
                        )
                        .clickable { onMoodSelected(index) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = mood.emoji,
                            fontSize = 22.sp,
                            modifier = if (isSelected) Modifier.scale(1.1f) else Modifier
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = mood.displayLabel,
                            fontSize = 11.sp,
                            color = if (isSelected) MwTheme.accent else MwTheme.text2,
                            fontFamily = MwTheme.sansFont,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Energy slider row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = I18n.s.energyLevel,
                fontSize = 12.sp,
                color = MwTheme.text2,
                fontFamily = MwTheme.sansFont,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${I18n.s.moodCalm} · ${(energy * 100).roundToInt()}%",
                fontSize = 12.sp,
                color = MwTheme.accent,
                fontFamily = MwTheme.sansFont,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = energy,
            onValueChange = { onEnergyChanged(it) },
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = MwTheme.accent,
                activeTrackColor = MwTheme.accent,
                inactiveTrackColor = MwTheme.surface3
            )
        )
    }
}

/* ───────────────────────────────────────────
   LEFT 3 — Today's Note Card
   ─────────────────────────────────────────── */

@Composable
private fun TodaysNoteCard(noteText: String = "", onNoteChanged: (String) -> Unit = {}, onSave: () -> Unit = {}) {
    val maxLen = 500

    CardContainer {
        SectionLabel(I18n.s.todaysNote.uppercase())
        Spacer(Modifier.height(12.dp))

        // Text field area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .background(MwTheme.surface2, RoundedCornerShape(MwTheme.cornerSm))
                .padding(12.dp)
        ) {
            if (noteText.isEmpty()) {
                Text(
                    text = I18n.s.notePlaceholder,
                    fontSize = 13.sp,
                    color = MwTheme.text3,
                    fontFamily = MwTheme.sansFont
                )
            }
            BasicTextField(
                value = noteText,
                onValueChange = { if (it.length <= maxLen) onNoteChanged(it) },
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    color = MwTheme.text1,
                    fontFamily = MwTheme.sansFont,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(MwTheme.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))

        // Footer: char count + add tag
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${noteText.length} / $maxLen",
                fontSize = 11.sp,
                color = MwTheme.text3,
                fontFamily = MwTheme.sansFont
            )
            Box(
                modifier = Modifier
                    .background(MwTheme.surface2, RoundedCornerShape(MwTheme.cornerSm))
                    .clickable { }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = I18n.s.addTag,
                    fontSize = 11.sp,
                    color = MwTheme.text2,
                    fontFamily = MwTheme.sansFont,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Generate soundscape button
        var generateState by remember { mutableStateOf(0) }
        LaunchedEffect(generateState) {
            if (generateState == 1) { kotlinx.coroutines.delay(2200); generateState = 2; onSave() }
        }
        val genBg = when (generateState) { 2 -> MwTheme.teal; 1 -> MwTheme.accent2; else -> MwTheme.accent }
        val genText = when (generateState) { 2 -> I18n.s.soundscapeReady; 1 -> I18n.s.generating; else -> I18n.s.generateSoundscape }
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(genBg, RoundedCornerShape(MwTheme.cornerMd))
                .clickable(enabled = generateState == 0) { generateState = 1 }
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(genText, fontSize = 13.5.sp, color = Color.White, fontFamily = MwTheme.sansFont, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ───────────────────────────────────────────
   LEFT 4 — Soundscape Pack Card
   ─────────────────────────────────────────── */

private data class SoundscapePack(
    val emoji: String,
    val name: String,
    val description: String
)

private fun soundscapePacks() = listOf(
    SoundscapePack("🌿", I18n.s.scRainForest, I18n.s.scRainForestDesc),
    SoundscapePack("🌌", I18n.s.scDeepSpace, I18n.s.scDeepSpaceDesc),
    SoundscapePack("☕", I18n.s.scCafeWindow, I18n.s.scCafeWindowDesc),
    SoundscapePack("🌊", I18n.s.scOceanCliff, I18n.s.scOceanCliffDesc)
)

@Composable
private fun SoundscapePackCard(selectedPack: Int = 0, onSelectPack: (Int) -> Unit = {}) {

    CardContainer {
        SectionLabel(I18n.s.soundscapePack.uppercase())
        Spacer(Modifier.height(12.dp))

        // 2x2 grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0..1) {
                        val idx = row * 2 + col
                        val pack = soundscapePacks()[idx]
                        val isSelected = idx == selectedPack

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSelected) MwTheme.accentLight else MwTheme.surface2,
                                    RoundedCornerShape(MwTheme.cornerMd)
                                )
                                .then(
                                    if (isSelected) Modifier.border(
                                        1.dp, MwTheme.accent2,
                                        RoundedCornerShape(MwTheme.cornerMd)
                                    ) else Modifier
                                )
                                .clickable { onSelectPack(idx) }
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = pack.emoji,
                                    fontSize = 20.sp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = pack.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) MwTheme.accent else MwTheme.text1,
                                    fontFamily = MwTheme.sansFont
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = pack.description,
                                    fontSize = 10.5.sp,
                                    color = MwTheme.text3,
                                    fontFamily = MwTheme.sansFont
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ───────────────────────────────────────────
   RIGHT 1 — Now Playing Card
   ─────────────────────────────────────────── */

@Composable
private fun NowPlayingCard() {
    val darkGrad = Brush.verticalGradient(listOf(Color(0xFF302A80), Color(0xFF4E46B0), Color(0xFF6258C4)))
    val soundIcons = mapOf("Rain forest" to "🌿", "Deep space" to "🌌", "Café window" to "☕", "Ocean cliff" to "🌊", "Japanese morning" to "🌸", "Cyber city" to "⚡")
    val trackKey = AudioPlayer.currentTrackKey
    val currentIcon = soundIcons[trackKey] ?: "🌿"
    val playing = AudioPlayer.isPlaying
    val prog = AudioPlayer.progress
    val curSec = AudioPlayer.currentTimeSec
    val totalSec = AudioPlayer.totalTimeSec

    Box(
        modifier = Modifier.fillMaxWidth().background(darkGrad, RoundedCornerShape(MwTheme.cornerXl)).padding(20.dp)
    ) {
        Column {
            Text(I18n.s.nowPlaying.uppercase(), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color.White.copy(alpha = 0.45f))
            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(MwTheme.cornerMd)),
                    contentAlignment = Alignment.Center
                ) { Text(currentIcon, fontSize = 22.sp) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(I18n.s.quietAfternoon, fontSize = 18.sp, fontFamily = MwTheme.serifFont, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Spacer(Modifier.height(2.dp))
                    Text("${I18n.s.generated} · ${trackKey ?: "—"}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.50f))
                }
            }

            Spacer(Modifier.height(18.dp))

            // Waveform — bars shift based on progress
            val barHeights = remember { List(40) { Random.nextFloat() * 0.7f + 0.15f } }
            Canvas(modifier = Modifier.fillMaxWidth().height(32.dp)) {
                val barCount = barHeights.size
                val gap = 2.dp.toPx()
                val barWidth = (size.width - (barCount - 1) * gap) / barCount
                val playedBars = (prog * barCount).toInt()
                barHeights.forEachIndexed { i, h ->
                    val barH = h * size.height
                    val x = i * (barWidth + gap)
                    val alpha = if (i <= playedBars) 0.8f else 0.25f
                    drawRoundRect(Color.White.copy(alpha = alpha), Offset(x, size.height - barH), Size(barWidth, barH), CornerRadius(barWidth / 2f))
                }
            }

            Spacer(Modifier.height(10.dp))

            // Progress bar
            Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(2.dp))) {
                Box(modifier = Modifier.fillMaxWidth(prog.coerceIn(0f, 1f)).fillMaxHeight().background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(2.dp)))
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(AudioPlayer.formatTime(curSec), fontSize = 10.sp, color = Color.White.copy(alpha = 0.50f))
                Text(AudioPlayer.formatTime(totalSec), fontSize = 10.sp, color = Color.White.copy(alpha = 0.50f))
            }

            Spacer(Modifier.height(14.dp))

            // Controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Text("🔀", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.clickable { })
                Text("⏮️", fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.clickable { AudioPlayer.playPrev() })
                Box(
                    modifier = Modifier.size(40.dp).background(Color.White, CircleShape).clickable { AudioPlayer.togglePlay() },
                    contentAlignment = Alignment.Center
                ) { Text(if (playing) "⏸" else "▶", fontSize = 16.sp, color = Color(0xFF302A80)) }
                Text("⏭️", fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.clickable { AudioPlayer.playNext() })
                Text("🔁", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.clickable { })
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NowPlayingPill("$currentIcon ${trackKey ?: ""}")
                NowPlayingPill(AudioPlayer.formatTime(totalSec))
            }
        }
    }
}

@Composable
private fun NowPlayingPill(label: String) {
    Box(
        modifier = Modifier
            .background(
                Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(MwTheme.cornerSm)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.70f),
            fontFamily = MwTheme.sansFont
        )
    }
}

/* ───────────────────────────────────────────
   RIGHT 2 — Mini Calendar Card
   ─────────────────────────────────────────── */

@Composable
private fun MiniCalendarCard() {
    val nowDate = java.time.LocalDate.now()
    val firstOfMonth = nowDate.withDayOfMonth(1)
    val startDayOfWeek = firstOfMonth.dayOfWeek.value % 7 // Monday=1..Sunday=7 -> Sun=0
    val daysInMonth = nowDate.lengthOfMonth()
    val today = nowDate.dayOfMonth
    val entryDays = AppViewModel.entries
        .filter { it.date.month == nowDate.month && it.date.year == nowDate.year }
        .map { it.date.dayOfMonth }.toSet()
    val highlightedDays = entryDays
    val dayHeaders = listOf(I18n.s.daySun, I18n.s.dayMon, I18n.s.dayTue, I18n.s.dayWed, I18n.s.dayThu, I18n.s.dayFri, I18n.s.daySat)

    CardContainer {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = nowDate.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MwTheme.text1,
                fontFamily = MwTheme.sansFont
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalendarNavButton("‹")
                CalendarNavButton("›")
            }
        }

        Spacer(Modifier.height(12.dp))

        // Day-of-week headers
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = d,
                        fontSize = 10.sp,
                        color = MwTheme.text3,
                        fontFamily = MwTheme.sansFont,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Calendar grid
        val totalCells = startDayOfWeek + daysInMonth
        val rows = (totalCells + 6) / 7

        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0..6) {
                    val cellIndex = row * 7 + col
                    val dayNum = cellIndex - startDayOfWeek + 1

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNum in 1..daysInMonth) {
                            val isToday = dayNum == today
                            val isHighlighted = dayNum in highlightedDays && !isToday

                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(
                                        when {
                                            isToday -> MwTheme.accent
                                            isHighlighted -> MwTheme.accentLight
                                            else -> Color.Transparent
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontSize = 11.sp,
                                    color = when {
                                        isToday -> Color.White
                                        isHighlighted -> MwTheme.accent
                                        else -> MwTheme.text2
                                    },
                                    fontFamily = MwTheme.sansFont,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarNavButton(symbol: String) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(MwTheme.surface2, RoundedCornerShape(6.dp))
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 14.sp,
            color = MwTheme.text2,
            fontWeight = FontWeight.Bold
        )
    }
}

/* ───────────────────────────────────────────
   RIGHT 3 — This Month Mood Distribution
   ─────────────────────────────────────────── */

private data class MoodStat(
    val emoji: String,
    val label: String,
    val percent: Int,
    val color: Color
)

private fun moodStats() = listOf(
    MoodStat("😌", I18n.s.moodCalm, 62, MwTheme.accent),
    MoodStat("😄", I18n.s.moodHappy, 21, MwTheme.teal),
    MoodStat("🤩", I18n.s.moodElated, 10, MwTheme.amber),
    MoodStat("😕", I18n.s.moodMeh, 5, MwTheme.pink),
    MoodStat("😔", I18n.s.moodLow, 2, MwTheme.coral)
)

@Composable
private fun MoodDistributionCard() {
    CardContainer {
        SectionLabel(I18n.s.thisMonth.uppercase())
        Spacer(Modifier.height(12.dp))

        moodStats().forEachIndexed { index, stat ->
            if (index > 0) Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stat.emoji, fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stat.label,
                    fontSize = 11.5.sp,
                    color = MwTheme.text2,
                    fontFamily = MwTheme.sansFont,
                    modifier = Modifier.width(42.dp)
                )
                Spacer(Modifier.width(8.dp))
                // Progress bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(MwTheme.surface3, RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(stat.percent / 100f)
                            .fillMaxHeight()
                            .background(stat.color, RoundedCornerShape(3.dp))
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${stat.percent}%",
                    fontSize = 11.sp,
                    color = MwTheme.text3,
                    fontFamily = MwTheme.sansFont,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

/* ───────────────────────────────────────────
   RIGHT 4 — AI Suggestion Card
   ─────────────────────────────────────────── */

@Composable
private fun AiSuggestionCard(onDismiss: () -> Unit = {}, onTryIt: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(MwTheme.accentLight, MwTheme.tealLight)
                ),
                shape = RoundedCornerShape(MwTheme.cornerXl)
            )
            .padding(18.dp)
    ) {
        Column {
            // Header with pulsing dot
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(MwTheme.teal, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = I18n.s.aiSuggestion.uppercase(),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MwTheme.teal,
                    fontFamily = MwTheme.sansFont
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = I18n.s.aiSuggestionText,
                fontSize = 12.5.sp,
                color = MwTheme.text1,
                fontFamily = MwTheme.sansFont,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(14.dp))

            // Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Maybe later (outlined)
                Box(
                    modifier = Modifier
                        .border(1.dp, MwTheme.borderMd, RoundedCornerShape(MwTheme.cornerSm))
                        .clickable { onDismiss() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = I18n.s.maybeLater,
                        fontSize = 12.sp,
                        color = MwTheme.text2,
                        fontFamily = MwTheme.sansFont,
                        fontWeight = FontWeight.Medium
                    )
                }
                // Try it now (accent)
                Box(
                    modifier = Modifier
                        .background(MwTheme.accent, RoundedCornerShape(MwTheme.cornerSm))
                        .clickable { onTryIt() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = I18n.s.tryItNow,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontFamily = MwTheme.sansFont,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ───────────────────────────────────────────
   Shared card container
   ─────────────────────────────────────────── */

@Composable
private fun CardContainer(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerXl))
            .border(1.dp, MwTheme.border, RoundedCornerShape(MwTheme.cornerXl))
            .padding(20.dp),
        content = content
    )
}
