import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Soundscape(
    val key: String,
    val emoji: String,
    val name: String,
    val desc: String,
    val tag: String,
    val tagBg: Color,
    val tagColor: Color,
    val plays: String,
    val gradStart: Color,
    val gradEnd: Color,
    val darkCover: Boolean = false,
    val emojiColor: Color = Color.Unspecified
)

private fun soundscapes() = listOf(
    Soundscape("Rain forest", "🌿", I18n.s.scRainForest, I18n.s.scRainForestDesc, "Nature", Color(0xFFE0F5EE), Color(0xFF0F9B6E), "2.1k ${I18n.s.plays}", Color(0xFFD0F0E4), Color(0xFF9FE1CB)),
    Soundscape("Deep space", "🌌", I18n.s.scDeepSpace, I18n.s.scDeepSpaceDesc, "Space", Color(0xFFEEEDFB), Color(0xFF5B52C8), "1.8k ${I18n.s.plays}", Color(0xFF1A1A2E), Color(0xFF2D2560), darkCover = true, emojiColor = Color(0xFFA09AD8)),
    Soundscape("Café window", "☕", I18n.s.scCafeWindow, I18n.s.scCafeWindowDesc, "Urban", Color(0xFFFEF0DC), Color(0xFFB06820), "3.4k ${I18n.s.plays}", Color(0xFFFEF0DC), Color(0xFFF4D0B0)),
    Soundscape("Ocean cliff", "🌊", I18n.s.scOceanCliff, I18n.s.scOceanCliffDesc, "Nature", Color(0xFFE0F5EE), Color(0xFF0F9B6E), "2.9k ${I18n.s.plays}", Color(0xFFDCEEFB), Color(0xFFB5D4F4)),
    Soundscape("Japanese morning", "🌸", I18n.s.scJapaneseMorning, I18n.s.scJapaneseMorningDesc, "Focus", Color(0xFFFCEAF4), Color(0xFFB04880), "1.2k ${I18n.s.plays}", Color(0xFFFCEAF4), Color(0xFFF4C0D8)),
    Soundscape("Cyber city", "⚡", I18n.s.scCyberCity, I18n.s.scCyberCityDesc, "Urban", Color(0xFFEEEDFB), Color(0xFF5B52C8), "987 ${I18n.s.plays}", Color(0xFF1A1030), Color(0xFF2D1B69), darkCover = true, emojiColor = Color(0xFFC4B5FD))
)

@Composable
fun SoundscapesPage() {
    var selectedFilter by remember { mutableStateOf("All") }
    var searchText by remember { mutableStateOf("") }
    val filters = listOf(
        I18n.s.all to "All",
        I18n.s.catNature to "Nature",
        I18n.s.catUrban to "Urban",
        I18n.s.catSpace to "Space",
        I18n.s.catFocus to "Focus",
        I18n.s.catSleep to "Sleep"
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp, 22.dp, 24.dp, 32.dp)
    ) {
        // Filter row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            filters.forEach { (display, key) ->
                val selected = key == selectedFilter
                val interactionSource = remember { MutableInteractionSource() }
                val isHovered by interactionSource.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when {
                                selected -> MwTheme.accent
                                isHovered -> MwTheme.surface2
                                else -> MwTheme.surface
                            }
                        )
                        .border(if (selected) 0.dp else 1.dp, if (selected) Color.Transparent else MwTheme.borderMd, RoundedCornerShape(20.dp))
                        .hoverable(interactionSource)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { selectedFilter = key }
                        .padding(13.dp, 5.dp)
                ) {
                    Text(display, fontSize = 12.sp, color = if (selected) Color.White else MwTheme.text2, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .background(MwTheme.surface, RoundedCornerShape(20.dp))
                    .border(1.dp, MwTheme.borderMd, RoundedCornerShape(20.dp))
                    .padding(13.dp, 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("🔍", fontSize = 12.sp)
                BasicTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 12.5.sp, color = MwTheme.text1),
                    cursorBrush = SolidColor(MwTheme.accent),
                    modifier = Modifier.width(100.dp),
                    decorationBox = { inner ->
                        Box {
                            if (searchText.isEmpty()) Text(I18n.s.find, fontSize = 12.5.sp, color = MwTheme.text3)
                            inner()
                        }
                    }
                )
            }
        }

        // Filter soundscapes
        val filtered = soundscapes().filter { sc ->
            (selectedFilter == "All" || sc.tag == selectedFilter) &&
            (searchText.isBlank() || sc.name.contains(searchText, true) || sc.desc.contains(searchText, true))
        }

        // 3-column grid
        val rows = filtered.chunked(3)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                row.forEach { sc -> SoundscapeCard(sc, Modifier.weight(1f)) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SoundscapeCard(sc: Soundscape, modifier: Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isCurrentTrack = AudioPlayer.currentTrackKey == sc.key
    val isThisPlaying = isCurrentTrack && AudioPlayer.isPlaying
    val elevation by animateDpAsState(if (isHovered) 8.dp else if (isThisPlaying) 4.dp else 0.dp)

    Column(
        modifier = modifier
            .shadow(elevation, RoundedCornerShape(MwTheme.cornerLg))
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerLg))
            .border(
                if (isThisPlaying) 2.dp else 1.dp,
                if (isThisPlaying) MwTheme.accent else if (isHovered) MwTheme.borderMd else MwTheme.border,
                RoundedCornerShape(MwTheme.cornerLg)
            )
            .clip(RoundedCornerShape(MwTheme.cornerLg))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null) { AudioPlayer.play(sc.key) }
    ) {
        // Cover
        Box(
            modifier = Modifier.fillMaxWidth().height(96.dp)
                .background(Brush.linearGradient(listOf(sc.gradStart, sc.gradEnd))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                sc.emoji, fontSize = 34.sp,
                color = if (sc.darkCover && sc.emojiColor != Color.Unspecified) sc.emojiColor else Color.Unspecified
            )
        }
        // Body
        Column(modifier = Modifier.padding(13.dp, 15.dp)) {
            Text(sc.name, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
            Spacer(Modifier.height(3.dp))
            Text(sc.desc, fontSize = 11.5.sp, color = MwTheme.text2, lineHeight = 17.sp)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.background(sc.tagBg, RoundedCornerShape(8.dp)).padding(8.dp, 3.dp)
                ) {
                    val tagDisplay = when (sc.tag) {
                        "Nature" -> I18n.s.catNature
                        "Urban" -> I18n.s.catUrban
                        "Space" -> I18n.s.catSpace
                        "Focus" -> I18n.s.catFocus
                        "Sleep" -> I18n.s.catSleep
                        else -> sc.tag
                    }
                    Text(tagDisplay, fontSize = 10.sp, color = sc.tagColor)
                }
                Spacer(Modifier.weight(1f))
                Text(sc.plays, fontSize = 11.sp, color = MwTheme.text3)
                Spacer(Modifier.width(8.dp))
                PlayButton(isThisPlaying) { AudioPlayer.play(sc.key) }
            }
        }
    }
}

@Composable
private fun PlayButton(playing: Boolean, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bg = when {
        playing -> MwTheme.accent
        isHovered -> MwTheme.accent
        else -> MwTheme.surface
    }
    val iconColor = if (playing || isHovered) Color.White else MwTheme.text2
    val borderC = if (playing || isHovered) Color.Transparent else MwTheme.borderMd

    Box(
        modifier = Modifier.size(28.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderC, CircleShape)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(if (playing) "⏸" else "▶", fontSize = 10.sp, color = iconColor)
    }
}
