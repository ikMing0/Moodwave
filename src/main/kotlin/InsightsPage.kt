import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun InsightsPage() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp, 22.dp, 24.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top stats (from real data)
        val monthCount = AppViewModel.currentMonthEntries.size
        val streakCount = AppViewModel.streak
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("📝", MwTheme.accentLight, "$monthCount", I18n.s.entriesThisMonth, "", MwTheme.teal, Modifier.weight(1f))
            StatCard("🔥", Color(0xFFFFF8E8), "$streakCount", I18n.s.currentStreak, I18n.s.daysInRow, MwTheme.text3, Modifier.weight(1f))
            StatCard("🎵", MwTheme.tealLight, "${AppViewModel.entries.size}", I18n.s.totalEntries, I18n.s.allTime, MwTheme.text3, Modifier.weight(1f))
        }
        // Mid row
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            InsightCard(Modifier.weight(1.2f)) { MoodDistribution() }
            InsightCard(Modifier.weight(1f)) { TopSoundscapes() }
        }
        // Bottom 2x2
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            InsightCard(Modifier.weight(1f)) { WeeklyTrend() }
            InsightCard(Modifier.weight(1f)) { Heatmap() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            MemoryQuoteCard(Modifier.weight(1f))
            InsightCard(Modifier.weight(1f)) { MoodOverTime() }
        }
    }
}

@Composable
private fun InsightCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerLg))
            .border(1.dp, MwTheme.border, RoundedCornerShape(MwTheme.cornerLg))
            .padding(18.dp, 20.dp),
        content = content
    )
}

@Composable
private fun CardLabel(text: String) {
    Text(
        text.uppercase(),
        fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.9.sp,
        color = MwTheme.text3, modifier = Modifier.padding(bottom = 13.dp)
    )
}

@Composable
private fun StatCard(icon: String, iconBg: Color, value: String, label: String, delta: String, deltaColor: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerLg))
            .border(1.dp, MwTheme.border, RoundedCornerShape(MwTheme.cornerLg))
            .padding(18.dp, 20.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 18.sp) }
        Spacer(Modifier.height(11.dp))
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.Light, color = MwTheme.text1)
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 12.sp, color = MwTheme.text2)
        Spacer(Modifier.height(4.dp))
        Text(delta, fontSize = 11.sp, color = deltaColor)
    }
}

@Composable
private fun MoodDistribution() {
    CardLabel(I18n.s.moodDistribution)
    val dist = AppViewModel.moodDistribution
    val moodColors = mapOf(
        "Calm" to ("😌" to Color(0xFF9B94E0)), "Happy" to ("😄" to Color(0xFF5DCAA5)),
        "Elated" to ("🤩" to Color(0xFFEF9F27)), "Meh" to ("😕" to Color(0xFFB4B2A9)),
        "Low" to ("😔" to Color(0xFFF0997B))
    )
    val moodDisplayNames = mapOf(
        "Calm" to I18n.s.moodCalm, "Happy" to I18n.s.moodHappy,
        "Elated" to I18n.s.moodElated, "Meh" to I18n.s.moodMeh,
        "Low" to I18n.s.moodLow
    )
    val moods = listOf("Calm", "Happy", "Elated", "Meh", "Low").map { mood ->
        val (emoji, color) = moodColors[mood] ?: ("❓" to Color.Gray)
        emoji to Triple(moodDisplayNames[mood] ?: mood, dist[mood] ?: 0f, color)
    }
    moods.forEach { (emoji, data) ->
        val (label, pct, color) = data
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 15.sp, modifier = Modifier.width(20.dp))
            Spacer(Modifier.width(9.dp))
            Text(label, fontSize = 12.sp, color = MwTheme.text2, modifier = Modifier.width(48.dp))
            Box(
                modifier = Modifier.weight(1f).height(6.dp)
                    .background(MwTheme.surface2, RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier.fillMaxHeight().fillMaxWidth(pct)
                        .background(color, RoundedCornerShape(3.dp))
                )
            }
            Spacer(Modifier.width(6.dp))
            Text("${(pct * 100).toInt()}%", fontSize = 11.sp, color = MwTheme.text3, modifier = Modifier.width(30.dp))
        }
    }
}

@Composable
private fun TopSoundscapes() {
    CardLabel(I18n.s.topSoundscapesLabel)
    val soundIcons = mapOf("Rain forest" to "🌿", "Deep space" to "🌌", "Ocean cliff" to "🌊", "Café window" to "☕", "Japanese morning" to "🌸", "Cyber city" to "⚡")
    val topList = AppViewModel.topSoundscapes
    val maxPlays = topList.maxOfOrNull { it.second } ?: 1
    val sounds = topList.map { (name, plays) ->
        Triple(soundIcons[name] ?: "🎵", name, "$plays ${I18n.s.plays}") to (plays.toFloat() / maxPlays)
    }
    sounds.forEachIndexed { i, (info, barPct) ->
        val (emoji, name, plays) = info
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 8.dp)
                .then(if (i < sounds.lastIndex) Modifier.border(width = 0.dp, color = Color.Transparent) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MwTheme.text3, modifier = Modifier.width(16.dp))
            Text(emoji, fontSize = 18.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
                Text(plays, fontSize = 11.sp, color = MwTheme.text3)
            }
            Box(modifier = Modifier.width(70.dp).height(4.dp).background(MwTheme.surface2, RoundedCornerShape(2.dp))) {
                Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(barPct).background(MwTheme.accent, RoundedCornerShape(2.dp)))
            }
        }
        if (i < sounds.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))
    }
}

@Composable
private fun WeeklyTrend() {
    CardLabel(I18n.s.weeklyTrend)
    val days = listOf(I18n.s.dayMon to 0.4f, I18n.s.dayTue to 0.7f, I18n.s.dayWed to 0.55f, I18n.s.dayThu to 0.9f, I18n.s.dayFri to 0.6f, I18n.s.daySat to 0.3f, I18n.s.daySun to 0.45f)
    Row(
        modifier = Modifier.fillMaxWidth().height(70.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { (label, h) ->
            val isThu = label == I18n.s.dayThu
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .fillMaxHeight(h)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(if (isThu) MwTheme.accent else MwTheme.accentLight)
                        .then(if (!isThu) Modifier.border(1.dp, Color(0xFFD0CDF0), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)) else Modifier)
                )
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        days.forEach { (label, _) ->
            Text(
                label, fontSize = 9.5.sp,
                color = if (label == I18n.s.dayThu) MwTheme.accent else MwTheme.text3,
                fontWeight = if (label == I18n.s.dayThu) FontWeight.Medium else FontWeight.Normal,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun Heatmap() {
    CardLabel(I18n.s.activityHeatmap)
    val levels = listOf(MwTheme.surface2, Color(0xFFD4D0F2), Color(0xFFAFA9EC), Color(0xFF8680DD), Color(0xFF5B52C8))
    val cells = remember {
        val rng = Random(42)
        List(91) { if (rng.nextFloat() > 0.45f) levels[rng.nextInt(1, 5)] else levels[0] }
    }

    // 7 rows x 13 columns
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        for (row in 0 until 7) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 13) {
                    val idx = col * 7 + row
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                            .background(if (idx < 91) cells[idx] else MwTheme.surface2, RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(9.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(I18n.s.less, fontSize = 10.sp, color = MwTheme.text3)
        levels.forEach { c ->
            Box(Modifier.size(10.dp).background(c, RoundedCornerShape(2.dp)))
        }
        Text(I18n.s.more, fontSize = 10.sp, color = MwTheme.text3)
    }
}

@Composable
private fun MemoryQuoteCard(modifier: Modifier) {
    Column(
        modifier = modifier
            .background(
                Brush.linearGradient(listOf(MwTheme.accentLight, MwTheme.tealLight)),
                RoundedCornerShape(MwTheme.cornerLg)
            )
            .border(1.dp, Color(0x21_5B52C8), RoundedCornerShape(MwTheme.cornerLg))
            .padding(18.dp, 20.dp)
    ) {
        Text(I18n.s.memoryOfMonth, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.9.sp, color = MwTheme.accent)
        Spacer(Modifier.height(9.dp))
        Text(
            "\"${I18n.s.memoryQuote}\"",
            fontFamily = MwTheme.serifFont, fontStyle = FontStyle.Italic,
            fontSize = 14.5.sp, color = MwTheme.accentDark, lineHeight = 22.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(I18n.s.memoryQuoteDate, fontSize = 11.sp, color = MwTheme.text3)
    }
}

@Composable
private fun MoodOverTime() {
    CardLabel(I18n.s.moodOverTime)
    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val w = size.width
        val h = size.height
        val curveColor = Color(0xFF9B94E0)

        val points = listOf(
            0f to 0.75f, 0.2f to 0.55f, 0.35f to 0.45f,
            0.5f to 0.5f, 0.65f to 0.42f, 0.8f to 0.25f, 1f to 0.38f
        )

        val path = Path().apply {
            moveTo(points[0].first * w, points[0].second * h)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val cx1 = (prev.first + curr.first) / 2 * w
                cubicTo(cx1, prev.second * h, cx1, curr.second * h, curr.first * w, curr.second * h)
            }
        }

        val fillPath = Path().apply {
            addPath(path)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(fillPath, Brush.verticalGradient(listOf(curveColor.copy(alpha = 0.3f), curveColor.copy(alpha = 0f))))
        drawPath(path, curveColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(Color(0xFF5B52C8), radius = 3.5.dp.toPx(), center = Offset(0.8f * w, 0.25f * h))
    }
    Spacer(Modifier.height(4.dp))
    val now = java.time.LocalDate.now()
    val fmt = java.time.format.DateTimeFormatter.ofPattern("MMM d")
    val startOfMonth = now.withDayOfMonth(1)
    val midOfMonth = now.withDayOfMonth(15.coerceAtMost(now.lengthOfMonth()))
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(startOfMonth.format(fmt), fontSize = 8.sp, color = MwTheme.text3)
        Spacer(Modifier.weight(1f))
        Text(midOfMonth.format(fmt), fontSize = 8.sp, color = MwTheme.text3)
        Spacer(Modifier.weight(1f))
        Text(now.format(fmt), fontSize = 8.sp, color = MwTheme.text3)
    }
}
