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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsPage() {
    var activeSection by remember { mutableStateOf("General") }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxSize().padding(22.dp, 22.dp, 24.dp, 32.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(modifier = Modifier.width(180.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(I18n.s.general to "General", I18n.s.soundAndAudio to "Sound & audio", I18n.s.notifications to "Notifications", I18n.s.privacyAndData to "Privacy & data").forEach { (label, key) ->
                    SettingsNavItem(label, key == activeSection) { activeSection = key }
                }
                Box(Modifier.padding(vertical = 6.dp).fillMaxWidth().height(1.dp).background(MwTheme.border))
                SettingsNavItem(I18n.s.subscription, "Subscription" == activeSection) { activeSection = "Subscription" }
                SettingsNavItem(I18n.s.signOut, false, danger = true) { showSignOutDialog = true }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeSection) {
                    "General" -> {
                        val s = AppViewModel.settings
                        ProfileCard()
                        SettingsGroup(I18n.s.appearance) {
                            SettingsRow(I18n.s.theme, I18n.s.themeDesc) { ThemeSelector() }
                            SettingsRow(I18n.s.language, I18n.s.languageDesc) { LanguageSelector() }
                            SettingsRow(I18n.s.compactView, I18n.s.compactViewDesc) { ToggleSwitch(s.compactView, "compactView") }
                        }
                        SettingsGroup(I18n.s.dailyCheckIn) {
                            SettingsRow(I18n.s.reminderTime, I18n.s.reminderTimeDesc) { DropdownSelector(listOf("9:00 PM", "8:00 PM", "10:00 PM"), s.reminderTime, "reminderTime") }
                            SettingsRow(I18n.s.dailyReminder, I18n.s.dailyReminderDesc) { ToggleSwitch(s.dailyReminder, "dailyReminder") }
                            SettingsRow(I18n.s.streakProtection, I18n.s.streakProtectionDesc) { ToggleSwitch(s.streakProtection, "streakProtection") }
                        }
                    }
                    "Sound & audio" -> {
                        val s = AppViewModel.settings
                        SettingsGroup(I18n.s.audio) {
                            SettingsRow(I18n.s.fadeInDuration, I18n.s.fadeInDesc) { DropdownSelector(listOf("5 seconds", "10 seconds", "30 seconds"), s.fadeInDuration, "fadeInDuration") }
                            SettingsRow(I18n.s.autoPlayOnOpen, I18n.s.autoPlayDesc) { ToggleSwitch(s.autoPlay, "autoPlay") }
                        }
                    }
                    "Notifications" -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔔", fontSize = 36.sp)
                                Spacer(Modifier.height(10.dp))
                                Text(I18n.s.notificationsSoon, fontSize = 14.sp, color = MwTheme.text2)
                            }
                        }
                    }
                    "Privacy & data" -> {
                        val s = AppViewModel.settings
                        SettingsGroup(I18n.s.dataAndPrivacy) {
                            SettingsRow(I18n.s.iCloudSync, I18n.s.iCloudSyncDesc) { ToggleSwitch(s.iCloudSync, "iCloudSync") }
                            SettingsRow(I18n.s.exportAllData, I18n.s.exportDesc) { SmallButton(I18n.s.export) }
                            SettingsRow(I18n.s.deleteAccount, I18n.s.deleteAccountDesc) {
                                SmallButton(I18n.s.delete, danger = true, onClick = { showDeleteDialog = true })
                            }
                        }
                    }
                    "Subscription" -> {
                        SubscriptionCard()
                    }
                }
            }
        }

        // Sign out dialog
        if (showSignOutDialog) {
            ConfirmDialog(
                message = I18n.s.confirmSignOut,
                confirmText = I18n.s.signOutBtn,
                onDismiss = { showSignOutDialog = false },
                onConfirm = { showSignOutDialog = false }
            )
        }

        // Delete account dialog
        if (showDeleteDialog) {
            var deleteInput by remember { mutableStateOf("") }
            ConfirmDialog(
                message = I18n.s.confirmDeleteMsg,
                confirmText = I18n.s.permanentDelete,
                confirmDanger = true,
                confirmEnabled = deleteInput == "DELETE",
                onDismiss = { showDeleteDialog = false; deleteInput = "" },
                onConfirm = { showDeleteDialog = false; deleteInput = "" }
            ) {
                Spacer(Modifier.height(12.dp))
                Text(I18n.s.confirmDeleteHint, fontSize = 12.sp, color = MwTheme.text3)
                Spacer(Modifier.height(6.dp))
                BasicTextField(
                    value = deleteInput,
                    onValueChange = { deleteInput = it },
                    singleLine = true,
                    cursorBrush = SolidColor(MwTheme.coral),
                    textStyle = TextStyle(fontSize = 14.sp, color = MwTheme.text1, textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth()
                        .background(MwTheme.surface2, RoundedCornerShape(8.dp))
                        .border(1.dp, MwTheme.borderMd, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsNavItem(label: String, active: Boolean, danger: Boolean = false, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bg = when {
        active -> MwTheme.accentLight
        danger && isHovered -> MwTheme.coralLight
        isHovered -> MwTheme.surface2
        else -> Color.Transparent
    }
    val textColor = when {
        active -> MwTheme.accent
        danger -> MwTheme.coral
        else -> MwTheme.text2
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MwTheme.cornerSm))
            .background(bg)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(11.dp, 8.dp)
    ) {
        Text(label, fontSize = 13.sp, color = textColor, fontWeight = if (active) FontWeight.Medium else FontWeight.Normal)
    }
}

@Composable
private fun ProfileCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerLg))
            .border(1.dp, MwTheme.border, RoundedCornerShape(MwTheme.cornerLg))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFA09AD8), MwTheme.accent))),
            contentAlignment = Alignment.Center
        ) {
            Text("YL", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.White)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(I18n.s.userName, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
            Text(I18n.s.userEmail, fontSize = 12.5.sp, color = MwTheme.text3)
        }
        SmallButton(I18n.s.edit)
    }
}

@Composable
private fun SubscriptionCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFF302A80), MwTheme.accent)),
                RoundedCornerShape(MwTheme.cornerLg)
            )
            .padding(18.dp, 20.dp)
    ) {
        Text(I18n.s.currentPlan, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, color = Color.White.copy(alpha = 0.5f))
        Spacer(Modifier.height(6.dp))
        Text("Moodwave Pro ✦", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.White)
        Spacer(Modifier.height(3.dp))
        Text("Renews May 29, 2026 · \$9.99/mo", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
        Spacer(Modifier.height(14.dp))
        listOf("Unlimited history & cloud sync", "AI-generated soundscapes", "All soundscape packs · 12 total").forEach { feat ->
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                Text(feat, fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MwTheme.surface, RoundedCornerShape(MwTheme.cornerLg))
            .border(1.dp, MwTheme.border, RoundedCornerShape(MwTheme.cornerLg))
            .clip(RoundedCornerShape(MwTheme.cornerLg))
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(18.dp, 13.dp)
        ) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MwTheme.text1)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(MwTheme.border))
        content()
    }
}

@Composable
private fun ColumnScope.SettingsRow(label: String, desc: String, action: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(18.dp, 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 13.5.sp, color = MwTheme.text1)
            Text(desc, fontSize = 11.5.sp, color = MwTheme.text3, modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.width(14.dp))
        action()
    }
    Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.dp).background(MwTheme.border))
}

@Composable
private fun ToggleSwitch(initialOn: Boolean, settingKey: String? = null) {
    var on by remember { mutableStateOf(initialOn) }
    val bg = if (on) MwTheme.accent else MwTheme.surface3
    val borderC = if (on) MwTheme.accent else MwTheme.borderMd

    Box(
        modifier = Modifier
            .width(38.dp).height(22.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .border(1.dp, borderC, RoundedCornerShape(11.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable {
                on = !on
                if (settingKey != null) AppViewModel.saveSetting(settingKey, on.toString())
            }
    ) {
        Box(
            modifier = Modifier
                .padding(2.dp)
                .size(16.dp)
                .align(if (on) Alignment.CenterEnd else Alignment.CenterStart)
                .background(Color.White, CircleShape)
        )
    }
}

@Composable
private fun DropdownSelector(options: List<String>, initialValue: String = options.first(), settingKey: String? = null) {
    var selected by remember(initialValue) { mutableStateOf(initialValue) }
    Box(
        modifier = Modifier
            .background(MwTheme.surface2, RoundedCornerShape(MwTheme.cornerSm))
            .border(1.dp, MwTheme.borderMd, RoundedCornerShape(MwTheme.cornerSm))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable {
                val idx = options.indexOf(selected)
                selected = options[(idx + 1) % options.size]
                if (settingKey != null) AppViewModel.saveSetting(settingKey, selected)
            }
            .padding(10.dp, 5.dp)
    ) {
        Text(selected, fontSize = 12.5.sp, color = MwTheme.text2)
    }
}

@Composable
private fun SmallButton(text: String, danger: Boolean = false, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bg = when {
        danger && isHovered -> MwTheme.coralLight
        isHovered -> MwTheme.surface2
        else -> MwTheme.surface
    }
    val textColor = if (danger) MwTheme.coral else MwTheme.text2
    val borderColor = if (danger) MwTheme.coralLight else MwTheme.borderMd

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(11.dp, 5.dp)
    ) {
        Text(text, fontSize = 11.5.sp, color = textColor)
    }
}

@Composable
private fun ThemeSelector() {
    val currentLabel = if (MwTheme.isDark) "Dark" else "Light"
    Box(
        modifier = Modifier
            .background(MwTheme.surface2, RoundedCornerShape(MwTheme.cornerSm))
            .border(1.dp, MwTheme.borderMd, RoundedCornerShape(MwTheme.cornerSm))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable {
                MwTheme.isDark = !MwTheme.isDark
                AppViewModel.saveSetting("theme", if (MwTheme.isDark) "Dark" else "Light")
            }
            .padding(10.dp, 5.dp)
    ) {
        Text(currentLabel, fontSize = 12.5.sp, color = MwTheme.text2)
    }
}

@Composable
private fun LanguageSelector() {
    Box(
        modifier = Modifier
            .background(MwTheme.surface2, RoundedCornerShape(MwTheme.cornerSm))
            .border(1.dp, MwTheme.borderMd, RoundedCornerShape(MwTheme.cornerSm))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable {
                val next = if (I18n.lang == Lang.EN) Lang.ZH else Lang.EN
                I18n.lang = next
                AppViewModel.saveSetting("language", next.name)
            }
            .padding(10.dp, 5.dp)
    ) {
        Text(I18n.lang.nativeLabel, fontSize = 12.5.sp, color = MwTheme.text2)
    }
}

@Composable
private fun ConfirmDialog(
    message: String,
    confirmText: String,
    confirmDanger: Boolean = false,
    confirmEnabled: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.width(340.dp)
                .background(MwTheme.surface, RoundedCornerShape(16.dp))
                .border(1.dp, MwTheme.border, RoundedCornerShape(16.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(message, fontSize = 14.sp, color = MwTheme.text1, lineHeight = 22.sp, textAlign = TextAlign.Center)
            if (extraContent != null) extraContent()
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Cancel
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(MwTheme.surface2).border(1.dp, MwTheme.borderMd, RoundedCornerShape(10.dp))
                        .pointerHoverIcon(PointerIcon.Hand).clickable { onDismiss() }.padding(10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(I18n.s.cancel, fontSize = 13.sp, color = MwTheme.text2) }
                // Confirm
                val confirmBg = when {
                    !confirmEnabled -> MwTheme.surface3
                    confirmDanger -> MwTheme.coral
                    else -> MwTheme.accent
                }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(confirmBg)
                        .pointerHoverIcon(if (confirmEnabled) PointerIcon.Hand else PointerIcon.Default)
                        .clickable(enabled = confirmEnabled) { onConfirm() }.padding(10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(confirmText, fontSize = 13.sp, color = if (confirmEnabled) Color.White else MwTheme.text3, fontWeight = FontWeight.Medium) }
            }
        }
    }
}
