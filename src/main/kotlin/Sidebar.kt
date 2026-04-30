import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Sidebar(currentPage: Page, onPageSelected: (Page) -> Unit) {
    Column(
        modifier = Modifier
            .width(MwTheme.sidebarWidth)
            .fillMaxHeight()
            .background(MwTheme.surface)
            .border(width = 0.dp, color = Color.Transparent)
    ) {
        SidebarHeader()
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MwTheme.border)
        )
        Column(
            modifier = Modifier.weight(1f).padding(12.dp, 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SectionLabel(I18n.s.navMain)
            NavItem("🕐", I18n.s.navToday, currentPage == Page.TODAY) { onPageSelected(Page.TODAY) }
            NavItem("📓", I18n.s.navJournal, currentPage == Page.JOURNAL, badge = "${AppViewModel.entries.size}") { onPageSelected(Page.JOURNAL) }
            NavItem("📊", I18n.s.navInsights, currentPage == Page.INSIGHTS) { onPageSelected(Page.INSIGHTS) }
            Spacer(Modifier.height(2.dp))
            SectionLabel(I18n.s.navLibrary)
            NavItem("🎵", I18n.s.navSoundscapes, currentPage == Page.SOUNDSCAPES) { onPageSelected(Page.SOUNDSCAPES) }
            NavItem("💜", I18n.s.navFavourites, currentPage == Page.FAVOURITES) { onPageSelected(Page.FAVOURITES) }
            Spacer(Modifier.height(2.dp))
            SectionLabel(I18n.s.navAccount)
            NavItem("⚙️", I18n.s.navSettings, currentPage == Page.SETTINGS) { onPageSelected(Page.SETTINGS) }
        }
        SidebarFooter()
    }
}

@Composable
private fun SidebarHeader() {
    Row(
        modifier = Modifier.padding(18.dp, 22.dp, 18.dp, 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF8A84D8), MwTheme.accent))
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(17.dp)) {
                drawCircle(Color.White.copy(alpha = 0.15f), radius = size.minDimension / 2.3f)
                drawCircle(Color.White, radius = size.minDimension / 5f, center = Offset(size.width * 0.5f, size.height * 0.68f))
            }
        }
        Column {
            Text(I18n.s.appName, fontFamily = MwTheme.serifFont, fontSize = 17.sp, color = MwTheme.text1, lineHeight = 17.sp)
            Text(I18n.s.appTagline, fontSize = 10.sp, color = MwTheme.text3)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        color = MwTheme.text3,
        modifier = Modifier.padding(8.dp, 10.dp, 8.dp, 4.dp)
    )
}

@Composable
private fun NavItem(
    icon: String,
    label: String,
    active: Boolean,
    badge: String? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bg = when {
        active -> MwTheme.accentLight
        isHovered -> MwTheme.surface2
        else -> Color.Transparent
    }
    val textColor = if (active) MwTheme.accent else if (isHovered) MwTheme.text1 else MwTheme.text2

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MwTheme.cornerSm))
            .background(bg)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(icon, fontSize = 13.sp)
        Text(
            label,
            fontSize = 13.sp,
            color = textColor,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .background(MwTheme.accent, RoundedCornerShape(9.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(badge, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun SidebarFooter() {
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))
        MiniPlayer()
        Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))
        UserRow()
    }
}

@Composable
private fun MiniPlayer() {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val trackKey = AudioPlayer.currentTrackKey
    val playing = AudioPlayer.isPlaying
    val trackName = trackKey ?: I18n.s.quietAfternoon

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHovered) MwTheme.surface2 else Color.Transparent)
            .hoverable(interactionSource)
            .clickable(interactionSource = interactionSource, indication = null) { AudioPlayer.togglePlay() }
            .padding(14.dp, 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WaveBars(animate = playing)
        Column(modifier = Modifier.weight(1f)) {
            Text(trackName, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1, maxLines = 1)
            Text(if (playing) "${AudioPlayer.formatTime(AudioPlayer.currentTimeSec)} / ${AudioPlayer.formatTime(AudioPlayer.totalTimeSec)}" else I18n.s.miniPlayerSub, fontSize = 10.sp, color = MwTheme.text3)
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(5.dp))
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable { AudioPlayer.togglePlay() },
            contentAlignment = Alignment.Center
        ) {
            Text(if (playing) "⏸" else "▶", fontSize = 11.sp, color = MwTheme.accent)
        }
    }
}

@Composable
private fun WaveBars(animate: Boolean = true) {
    val transition = rememberInfiniteTransition()
    val durations = listOf(450, 550, 400, 500)
    val baseFractions = listOf(0.25f, 0.55f, 0.35f, 0.7f)
    val bars = durations.zip(baseFractions).map { (dur, base) ->
        transition.animateFloat(
            initialValue = base,
            targetValue = 1f - base + 0.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(dur, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Canvas(modifier = Modifier.size(20.dp, 18.dp)) {
        val barWidth = 2.5.dp.toPx()
        val gap = 2.dp.toPx()
        bars.forEachIndexed { i, anim ->
            val h = anim.value * size.height
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = Color(0xFF5B52C8),
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(1.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun UserRow() {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHovered) MwTheme.surface2 else Color.Transparent)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null) {}
            .padding(14.dp, 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFA09AD8), MwTheme.accent))),
            contentAlignment = Alignment.Center
        ) {
            Text("YL", fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = Color.White)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(I18n.s.userName, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
            Text(I18n.s.proMember, fontSize = 10.sp, color = MwTheme.text3)
        }
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(Color(0xFFF0C040), Color(0xFFE08020))),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text("PRO", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White, letterSpacing = 0.4.sp)
        }
    }
}
