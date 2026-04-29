import java.sql.Connection
import java.sql.DriverManager
import java.time.LocalDate
import java.time.LocalTime

object Database {
    private val conn: Connection by lazy {
        val userHome = System.getProperty("user.home")
        val dbPath = "$userHome/.moodwave/moodwave.db"
        java.io.File("$userHome/.moodwave").mkdirs()
        DriverManager.getConnection("jdbc:sqlite:$dbPath").also { initTables(it) }
    }

    private fun initTables(c: Connection) {
        c.createStatement().use { stmt ->
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    date TEXT NOT NULL,
                    time TEXT NOT NULL,
                    emoji TEXT NOT NULL,
                    title TEXT NOT NULL,
                    text TEXT NOT NULL,
                    mood TEXT NOT NULL,
                    energy INTEGER DEFAULT 50,
                    soundscape TEXT,
                    tags TEXT DEFAULT '',
                    is_favourite INTEGER DEFAULT 0
                )
            """)
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_entries_date ON entries(date)")
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS settings (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                )
            """)
        }
    }

    fun close() {
        if (conn.isClosed.not()) conn.close()
    }

    fun loadEntries(): List<JournalEntryModel> {
        val list = mutableListOf<JournalEntryModel>()
        val stmt = conn.createStatement()
        try {
            val rs = stmt.executeQuery("SELECT * FROM entries ORDER BY date DESC, time DESC")
            while (rs.next()) {
                list.add(JournalEntryModel(
                    id = rs.getLong("id"),
                    date = LocalDate.parse(rs.getString("date")),
                    time = LocalTime.parse(rs.getString("time")),
                    emoji = rs.getString("emoji"),
                    title = rs.getString("title"),
                    text = rs.getString("text"),
                    mood = rs.getString("mood"),
                    energy = rs.getInt("energy"),
                    soundscape = rs.getString("soundscape"),
                    tags = rs.getString("tags").split(",").filter { it.isNotBlank() },
                    isFavourite = rs.getInt("is_favourite") == 1
                ))
            }
            rs.close()
        } finally {
            stmt.close()
        }
        return list
    }

    fun insertEntry(e: JournalEntryModel): Long {
        val ps = conn.prepareStatement(
            "INSERT INTO entries (date, time, emoji, title, text, mood, energy, soundscape, tags, is_favourite) VALUES (?,?,?,?,?,?,?,?,?,?)",
            java.sql.Statement.RETURN_GENERATED_KEYS
        )
        try {
            ps.setString(1, e.date.toString())
            ps.setString(2, e.time.toString())
            ps.setString(3, e.emoji)
            ps.setString(4, e.title)
            ps.setString(5, e.text)
            ps.setString(6, e.mood)
            ps.setInt(7, e.energy)
            ps.setString(8, e.soundscape)
            ps.setString(9, e.tags.joinToString(","))
            ps.setInt(10, if (e.isFavourite) 1 else 0)
            ps.executeUpdate()
            val keys = ps.generatedKeys
            return if (keys.next()) keys.getLong(1) else 0
        } finally {
            ps.close()
        }
    }

    fun deleteEntry(id: Long) {
        conn.prepareStatement("DELETE FROM entries WHERE id = ?").use { ps ->
            ps.setLong(1, id)
            ps.executeUpdate()
        }
    }

    fun toggleFavourite(id: Long, fav: Boolean) {
        conn.prepareStatement("UPDATE entries SET is_favourite = ? WHERE id = ?").use { ps ->
            ps.setInt(1, if (fav) 1 else 0)
            ps.setLong(2, id)
            ps.executeUpdate()
        }
    }

    fun loadSetting(key: String, default: String): String {
        conn.prepareStatement("SELECT value FROM settings WHERE key = ?").use { ps ->
            ps.setString(1, key)
            val rs = ps.executeQuery()
            return if (rs.next()) rs.getString("value") else default
        }
    }

    fun saveSetting(key: String, value: String) {
        conn.prepareStatement("INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)").use { ps ->
            ps.setString(1, key)
            ps.setString(2, value)
            ps.executeUpdate()
        }
    }

    fun seedDemoData() {
        if (loadEntries().isNotEmpty()) return
        val demos = listOf(
            JournalEntryModel(date = LocalDate.of(2026, 4, 29), time = LocalTime.of(20, 42), emoji = "😌", title = I18n.s.demoTitle1, text = I18n.s.demoText1, mood = "Calm", energy = 65, soundscape = "Rain forest", tags = listOf(I18n.s.demoTag1)),
            JournalEntryModel(date = LocalDate.of(2026, 4, 28), time = LocalTime.of(19, 15), emoji = "😄", title = I18n.s.demoTitle2, text = I18n.s.demoText2, mood = "Happy", energy = 80, soundscape = "Café window", tags = listOf(I18n.s.demoTag2)),
            JournalEntryModel(date = LocalDate.of(2026, 4, 22), time = LocalTime.of(22, 20), emoji = "🤩", title = I18n.s.demoTitle3, text = I18n.s.demoText3, mood = "Elated", energy = 90, tags = listOf(I18n.s.demoTag3a, I18n.s.demoTag3b)),
            JournalEntryModel(date = LocalDate.of(2026, 4, 20), time = LocalTime.of(15, 30), emoji = "😔", title = I18n.s.demoTitle4, text = I18n.s.demoText4, mood = "Low", energy = 25, soundscape = "Ocean cliff", tags = listOf(I18n.s.demoTag4)),
            JournalEntryModel(date = LocalDate.of(2026, 4, 18), time = LocalTime.of(23, 0), emoji = "😌", title = I18n.s.demoTitle5, text = I18n.s.demoText5, mood = "Calm", energy = 70, soundscape = "Deep space", tags = listOf(I18n.s.demoTag5)),
            JournalEntryModel(date = LocalDate.of(2026, 3, 28), time = LocalTime.of(18, 0), emoji = "😄", title = I18n.s.demoTitle6, text = I18n.s.demoText6, mood = "Happy", energy = 75, soundscape = "Rain forest", tags = listOf(I18n.s.demoTag6))
        )
        demos.forEach { insertEntry(it) }
    }
}
