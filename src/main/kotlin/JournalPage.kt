import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter

@Composable
fun moodChipColors(mood: String): Pair<Color, Color> = when (mood) {
    "Calm" -> MwTheme.accentLight to MwTheme.accent
    "Happy" -> MwTheme.tealLight to MwTheme.teal
    "Elated" -> MwTheme.amberLight to MwTheme.amber
    "Low" -> MwTheme.coralLight to MwTheme.coral
    "Meh" -> MwTheme.surface2 to MwTheme.text2
    else -> MwTheme.surface2 to MwTheme.text2
}

private fun List<JournalEntryModel>.applyFilter(filter: String, query: String): List<JournalEntryModel> {
    val moodMap = mapOf(
        "😌 ${I18n.s.moodCalm}" to "Calm", "😄 ${I18n.s.moodHappy}" to "Happy",
        "😕 ${I18n.s.moodMeh}" to "Meh", "😔 ${I18n.s.moodLow}" to "Low"
    )
    val now = java.time.LocalDate.now()
    val filtered = when (filter) {
        I18n.s.all -> this
        I18n.s.withSound -> filter { it.soundscape != null }
        I18n.s.thisMonth -> filter { it.date.month == now.month && it.date.year == now.year }
        else -> {
            val mood = moodMap[filter]
            if (mood != null) filter { it.mood == mood } else this
        }
    }
    if (query.isBlank()) return filtered
    return filtered.filter {
        it.title.contains(query, ignoreCase = true) || it.text.contains(query, ignoreCase = true)
    }
}

@Composable
fun JournalPage() {
    val entries = AppViewModel.entries
    var searchQuery by remember { mutableStateOf("") }
    val filterLabels = listOf(I18n.s.all, "😌 ${I18n.s.moodCalm}", "😄 ${I18n.s.moodHappy}", "😕 ${I18n.s.moodMeh}", "😔 ${I18n.s.moodLow}", I18n.s.withSound, I18n.s.thisMonth)
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedEntry by remember { mutableStateOf<JournalEntryModel?>(null) }

    val filtered = remember(entries, selectedFilter, searchQuery) {
        entries.applyFilter(selectedFilter, searchQuery)
    }
    val grouped = remember(filtered) {
        filtered.groupBy { "${it.date.format(DateTimeFormatter.ofPattern("MMMM yyyy")).uppercase()}" }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filterLabels.forEach { label ->
                        MwFilterChip(label = label, selected = label == selectedFilter, onClick = { selectedFilter = label })
                    }
                }
                Spacer(Modifier.width(12.dp))
                MwSearchField(value = searchQuery, onValueChange = { searchQuery = it }, placeholder = I18n.s.searchEntries, modifier = Modifier.width(200.dp))
            }

            Spacer(Modifier.height(24.dp))

            if (grouped.isEmpty()) {
                Spacer(Modifier.height(60.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📝", fontSize = 36.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(I18n.s.noEntriesMatch, fontSize = 14.sp, color = MwTheme.text2)
                    }
                }
            } else {
                grouped.forEach { (monthLabel, monthEntries) ->
                    Text(
                        monthLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp, color = MwTheme.text3
                    )
                    Spacer(Modifier.height(12.dp))
                    monthEntries.forEachIndexed { i, entry ->
                        JournalCard(entry, onClick = { selectedEntry = entry })
                        if (i < monthEntries.lastIndex) Spacer(Modifier.height(12.dp))
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = selectedEntry != null,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200))
        ) {
            DetailOverlay(
                entry = selectedEntry,
                onDismiss = { selectedEntry = null },
                onDelete = { id -> AppViewModel.deleteEntry(id); selectedEntry = null },
                onToggleFav = { id -> AppViewModel.toggleFavourite(id) }
            )
        }
    }
}

@Composable
private fun JournalCard(entry: JournalEntryModel, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val elevation by animateDpAsState(if (isHovered) 6.dp else 0.dp, tween(150))
    val timeStr = AppViewModel.formatTime(entry.time)
    val monthAbbr = AppViewModel.formatMonthAbbr(entry.date)

    Box(
        modifier = Modifier.fillMaxWidth()
            .shadow(elevation, RoundedCornerShape(16.dp))
            .background(MwTheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, MwTheme.border, RoundedCornerShape(16.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .hoverable(interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.width(38.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(entry.date.dayOfMonth.toString(), fontSize = 21.sp, fontWeight = FontWeight.Light, color = MwTheme.text1)
                Text(monthAbbr, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, color = MwTheme.text3)
            }
            Box(modifier = Modifier.padding(horizontal = 12.dp).width(1.dp).height(72.dp).background(MwTheme.border))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.emoji, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(entry.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MwTheme.text1, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    Text(timeStr, fontSize = 10.5.sp, color = MwTheme.text3)
                    if (entry.isFavourite) {
                        Spacer(Modifier.width(4.dp))
                        Text("♥", fontSize = 10.sp, color = MwTheme.coral)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(entry.text, fontSize = 13.sp, color = MwTheme.text2, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val (moodBg, moodFg) = moodChipColors(entry.mood)
                    MwSmallChip(entry.mood, moodBg, moodFg)
                    if (entry.soundscape != null) MwSmallChip(entry.soundscape, MwTheme.accentLight, MwTheme.accent)
                    entry.tags.forEach { tag -> MwSmallChip(tag, MwTheme.surface2, MwTheme.text2) }
                }
            }
        }
    }
}

@Composable
private fun DetailOverlay(
    entry: JournalEntryModel?,
    onDismiss: () -> Unit,
    onDelete: (Long) -> Unit,
    onToggleFav: (Long) -> Unit
) {
    if (entry == null) return
    val soundIcons = mapOf("Rain forest" to "🌿", "Deep space" to "🌌", "Café window" to "☕", "Ocean cliff" to "🌊")
    val timeStr = AppViewModel.formatTime(entry.time)
    val monthAbbr = AppViewModel.formatMonthAbbr(entry.date)
    val favLabel = if (entry.isFavourite) I18n.s.favourited else I18n.s.favourite

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier.width(420.dp).fillMaxHeight().align(Alignment.CenterEnd)
                .background(MwTheme.surface)
                .border(1.dp, MwTheme.border)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(18.dp, 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(entry.emoji, fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Text(entry.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier.size(28.dp)
                        .background(MwTheme.surface2, RoundedCornerShape(8.dp))
                        .border(1.dp, MwTheme.border, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp)).pointerHoverIcon(PointerIcon.Hand).clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) { Text("✕", fontSize = 14.sp, color = MwTheme.text2) }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val (mBg, mFg) = moodChipColors(entry.mood)
                    MwSmallChip(entry.mood, mBg, mFg)
                    MwSmallChip("$monthAbbr ${entry.date.dayOfMonth}", MwTheme.surface2, MwTheme.text2)
                    MwSmallChip(timeStr, MwTheme.surface2, MwTheme.text2)
                }
                Spacer(Modifier.height(16.dp))
                Text(entry.text, fontSize = 14.sp, color = MwTheme.text1, lineHeight = 24.sp)
                if (entry.soundscape != null) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(MwTheme.accentLight, RoundedCornerShape(MwTheme.cornerMd))
                            .border(1.dp, Color(0x26_5B52C8), RoundedCornerShape(MwTheme.cornerMd))
                            .padding(14.dp, 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(soundIcons[entry.soundscape] ?: "🎵", fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.soundscape, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MwTheme.accentDark)
                            Text(I18n.s.playedWithEntry, fontSize = 11.5.sp, color = MwTheme.accent)
                        }
                    }
                }
            }

            Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp, 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailButton(favLabel, Modifier.weight(1f)) { onToggleFav(entry.id) }
                DetailButton(I18n.s.delete, danger = true) { onDelete(entry.id) }
            }
        }
    }
}

@Composable
private fun DetailButton(text: String, modifier: Modifier = Modifier, danger: Boolean = false, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bg = if (danger && isHovered) MwTheme.coralLight else if (isHovered) MwTheme.surface2 else MwTheme.surface
    val fg = if (danger) MwTheme.coral else MwTheme.text2
    val bc = if (danger) MwTheme.coralLight else MwTheme.borderMd

    Box(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).background(bg)
            .border(1.dp, bc, RoundedCornerShape(20.dp))
            .hoverable(interactionSource).pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(11.dp, 5.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 11.5.sp, color = fg) }
}
