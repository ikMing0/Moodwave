import java.time.LocalDate
import java.time.LocalTime

data class JournalEntryModel(
    val id: Long = 0,
    val date: LocalDate,
    val time: LocalTime,
    val emoji: String,
    val title: String,
    val text: String,
    val mood: String,
    val energy: Int = 50,
    val soundscape: String? = null,
    val tags: List<String> = emptyList(),
    val isFavourite: Boolean = false
)

data class UserSettingsModel(
    val theme: String = "Light",
    val compactView: Boolean = false,
    val reminderTime: String = "9:00 PM",
    val dailyReminder: Boolean = true,
    val streakProtection: Boolean = true,
    val fadeInDuration: String = "5 seconds",
    val autoPlay: Boolean = false,
    val iCloudSync: Boolean = true
)
