import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Dimension

private fun pageConfig(): Map<Page, Triple<String, String, String>> {
    val now = java.time.LocalDate.now()
    val dayOfWeek = now.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault())
    val dateStr = "$dayOfWeek, ${now.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d"))}"
    val entryCount = AppViewModel.entries.size
    val favCount = AppViewModel.entries.count { it.isFavourite }
    val monthYear = now.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"))
    return mapOf(
        Page.TODAY to Triple(I18n.s.todayTitle, dateStr, I18n.s.newEntry),
        Page.JOURNAL to Triple(I18n.s.journalTitle, "$entryCount ${I18n.s.entries}", I18n.s.writeNow),
        Page.INSIGHTS to Triple(I18n.s.insightsTitle, monthYear, I18n.s.fullReport),
        Page.SOUNDSCAPES to Triple(I18n.s.soundscapesTitle, I18n.s.packsAvailable, I18n.s.customMix),
        Page.FAVOURITES to Triple(I18n.s.favouritesTitle, "$favCount ${I18n.s.saved}", I18n.s.browse),
        Page.SETTINGS to Triple(I18n.s.settingsTitle, I18n.s.moodwaveProLabel, I18n.s.saveChanges)
    )
}

fun main() = application {
    val windowState = rememberWindowState(
        placement = WindowPlacement.Floating,
        width = 1120.dp,
        height = 760.dp
    )
    Window(
        onCloseRequest = { Database.close(); exitApplication() },
        title = "",
        state = windowState,
        undecorated = true,
        transparent = true
    ) {
        window.minimumSize = Dimension(960, 640)

        LaunchedEffect(Unit) { AppViewModel.init() }

        var currentPage by remember { mutableStateOf(Page.TODAY) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(MwTheme.bg)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Sidebar(currentPage) { currentPage = it }
                Box(Modifier.width(1.dp).fillMaxHeight().background(MwTheme.border))

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TopBar(
                        currentPage = currentPage,
                        onClose = ::exitApplication,
                        onMinimize = { window.isMinimized = true },
                        onMaximize = {
                            windowState.placement = if (windowState.placement == WindowPlacement.Maximized)
                                WindowPlacement.Floating else WindowPlacement.Maximized
                        }
                    )
                    Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AnimatedContent(
                            targetState = currentPage,
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInVertically(tween(200)) { 20 })
                                    .togetherWith(fadeOut(tween(150)))
                            }
                        ) { page ->
                            when (page) {
                                Page.TODAY -> TodayPage()
                                Page.JOURNAL -> JournalPage()
                                Page.INSIGHTS -> InsightsPage()
                                Page.SOUNDSCAPES -> SoundscapesPage()
                                Page.FAVOURITES -> FavouritesPage(onNavigate = { currentPage = it })
                                Page.SETTINGS -> SettingsPage()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowScope.TopBar(
    currentPage: Page,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit
) {
    val config = pageConfig()[currentPage] ?: Triple("", "", "")

    WindowDraggableArea {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(MwTheme.topbarHeight)
                .background(MwTheme.surface)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrafficLights(onClose, onMinimize, onMaximize)
            Spacer(Modifier.width(16.dp))

            Text(config.first, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
            Text(" · ", fontSize = 14.sp, color = MwTheme.text3)
            Text(config.second, fontSize = 13.sp, color = MwTheme.text3)
            Spacer(Modifier.weight(1f))

            TopBarButton(config.third, primary = true)
        }
    }
}

@Composable
private fun TrafficLights(onClose: () -> Unit, onMinimize: () -> Unit, onMaximize: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TrafficDot(Color(0xFFFF5F57), onClose)
        TrafficDot(Color(0xFFFFBD2E), onMinimize)
        TrafficDot(Color(0xFF28C840), onMaximize)
    }
}

@Composable
private fun TrafficDot(color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(12.dp)
            .background(color, CircleShape)
            .border(0.5.dp, Color.Black.copy(alpha = 0.1f), CircleShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable { onClick() }
    )
}

@Composable
private fun TopBarButton(text: String, primary: Boolean = false, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bg = when {
        primary && isHovered -> MwTheme.accentDark
        primary -> MwTheme.accent
        isHovered -> MwTheme.surface2
        else -> MwTheme.surface
    }
    val textColor = if (primary) Color.White else MwTheme.text2
    val borderColor = if (primary) Color.Transparent else MwTheme.borderMd

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(if (primary) 0.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(14.dp, 6.dp)
    ) {
        Text(
            "+ $text", fontSize = 12.5.sp, color = textColor,
            fontWeight = if (primary) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun FavouritesPage(onNavigate: (Page) -> Unit = {}) {
    val favourites = AppViewModel.entries.filter { it.isFavourite }

    if (favourites.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("💜", fontSize = 44.sp)
                Spacer(Modifier.height(14.dp))
                Text(I18n.s.favTitle, fontFamily = MwTheme.serifFont, fontSize = 20.sp, color = MwTheme.text1)
                Spacer(Modifier.height(7.dp))
                Text(
                    I18n.s.favSub,
                    fontSize = 13.5.sp, color = MwTheme.text2, lineHeight = 22.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TopBarButton(I18n.s.browseJournal) { onNavigate(Page.JOURNAL) }
                    TopBarButton(I18n.s.exploreSoundscapes, primary = true) { onNavigate(Page.SOUNDSCAPES) }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "${favourites.size} ${I18n.s.favouritesTitle}",
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp, color = MwTheme.text3
            )
            favourites.forEach { entry ->
                FavouriteCard(entry)
            }
        }
    }
}

@Composable
private fun FavouriteCard(entry: JournalEntryModel) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val timeStr = AppViewModel.formatTime(entry.time)

    Box(
        modifier = Modifier.fillMaxWidth()
            .background(MwTheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, if (isHovered) MwTheme.borderMd else MwTheme.border, RoundedCornerShape(16.dp))
            .hoverable(interactionSource)
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(entry.emoji, fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.title, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
                    Spacer(Modifier.width(8.dp))
                    Text("♥", fontSize = 10.sp, color = Color(0xFFC85040))
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "${entry.date} · $timeStr",
                    fontSize = 11.sp, color = MwTheme.text3
                )
            }
            val (moodBg, moodFg) = moodChipColors(entry.mood)
            MwSmallChip(entry.mood, moodBg, moodFg)
        }
    }
}
