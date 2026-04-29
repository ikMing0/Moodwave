import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object AppViewModel {
    var entries by mutableStateOf(listOf<JournalEntryModel>())
        private set
    var settings by mutableStateOf(UserSettingsModel())
        private set

    fun init() {
        Database.seedDemoData()
        entries = Database.loadEntries()
        loadSettings()
    }

    private fun loadSettings() {
        val savedLang = Database.loadSetting("language", "EN")
        I18n.lang = try { Lang.valueOf(savedLang) } catch (_: Exception) { Lang.EN }
        settings = UserSettingsModel(
            theme = Database.loadSetting("theme", "Light"),
            compactView = Database.loadSetting("compactView", "false") == "true",
            reminderTime = Database.loadSetting("reminderTime", "9:00 PM"),
            dailyReminder = Database.loadSetting("dailyReminder", "true") == "true",
            streakProtection = Database.loadSetting("streakProtection", "true") == "true",
            fadeInDuration = Database.loadSetting("fadeInDuration", "5 seconds"),
            autoPlay = Database.loadSetting("autoPlay", "false") == "true",
            iCloudSync = Database.loadSetting("iCloudSync", "true") == "true"
        )
        MwTheme.isDark = settings.theme == "Dark"
    }

    fun saveSetting(key: String, value: String) {
        Database.saveSetting(key, value)
        loadSettings()
    }

    fun addEntry(
        emoji: String, title: String, text: String,
        mood: String, energy: Int,
        soundscape: String? = null, tags: List<String> = emptyList()
    ) {
        val now = LocalDate.now()
        val time = LocalTime.now()
        val entry = JournalEntryModel(
            date = now, time = time, emoji = emoji, title = title,
            text = text, mood = mood, energy = energy,
            soundscape = soundscape, tags = tags
        )
        Database.insertEntry(entry)
        entries = Database.loadEntries()
    }

    fun deleteEntry(id: Long) {
        Database.deleteEntry(id)
        entries = Database.loadEntries()
    }

    fun toggleFavourite(id: Long) {
        val entry = entries.find { it.id == id } ?: return
        Database.toggleFavourite(id, !entry.isFavourite)
        entries = Database.loadEntries()
    }

    // Computed stats for Insights
    val currentMonthEntries get() = entries.filter {
        it.date.month == LocalDate.now().month && it.date.year == LocalDate.now().year
    }

    val streak: Int get() {
        var count = 0
        var day = LocalDate.now()
        val dates = entries.map { it.date }.toSet()
        while (dates.contains(day)) { count++; day = day.minusDays(1) }
        return count
    }

    val moodDistribution: Map<String, Float> get() {
        val month = currentMonthEntries
        if (month.isEmpty()) return emptyMap()
        return month.groupBy { it.mood }.mapValues { it.value.size.toFloat() / month.size }
    }

    val topSoundscapes: List<Pair<String, Int>> get() {
        return entries.filter { it.soundscape != null }
            .groupBy { it.soundscape!! }
            .mapValues { it.value.size }
            .entries.sortedByDescending { it.value }
            .take(4)
            .map { it.key to it.value }
    }

    fun formatTime(t: LocalTime): String = t.format(DateTimeFormatter.ofPattern("h:mm a"))
    fun formatMonthAbbr(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("MMM")).uppercase()
}
