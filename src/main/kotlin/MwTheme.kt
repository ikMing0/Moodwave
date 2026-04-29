import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp

private val YaHeiFamily = run {
    val candidates = listOf(
        "C:/Windows/Fonts/msyh.ttc",
        "/System/Library/Fonts/PingFang.ttc",
        "/usr/share/fonts/truetype/noto/NotoSansCJK-Regular.ttc",
        "/usr/share/fonts/noto-cjk/NotoSansCJK-Regular.ttc"
    )
    val file = candidates.map { java.io.File(it) }.firstOrNull { it.exists() }
    if (file != null) {
        try { FontFamily(Font(file = file)) } catch (_: Exception) { FontFamily.SansSerif }
    } else {
        FontFamily.SansSerif
    }
}

enum class Page { TODAY, JOURNAL, INSIGHTS, SOUNDSCAPES, FAVOURITES, SETTINGS }

object MwTheme {
    var isDark by mutableStateOf(false)

    val bg get() = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF7F6F2)
    val surface get() = if (isDark) Color(0xFF2C2C2E) else Color(0xFFFFFFFF)
    val surface2 get() = if (isDark) Color(0xFF3A3A3C) else Color(0xFFF2F1EC)
    val surface3 get() = if (isDark) Color(0xFF48484A) else Color(0xFFE9E8E2)
    val border get() = if (isDark) Color(0x30FFFFFF) else Color(0x12000000)
    val borderMd get() = if (isDark) Color(0x40FFFFFF) else Color(0x1F000000)
    val borderStrong get() = if (isDark) Color(0x55FFFFFF) else Color(0x2E000000)
    val text1 get() = if (isDark) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val text2 get() = if (isDark) Color(0xFFAEAEB2) else Color(0xFF636366)
    val text3 get() = if (isDark) Color(0xFF636366) else Color(0xFFAEAEB2)
    val accent get() = if (isDark) Color(0xFF7B74D4) else Color(0xFF5B52C8)
    val accent2 get() = if (isDark) Color(0xFF9B94E0) else Color(0xFF7B74D4)
    val accentLight get() = if (isDark) Color(0xFF2A2650) else Color(0xFFEEEDFB)
    val accentDark get() = if (isDark) Color(0xFFB5B0E8) else Color(0xFF3A3299)
    val teal get() = if (isDark) Color(0xFF34D399) else Color(0xFF0F9B6E)
    val tealLight get() = if (isDark) Color(0xFF0D3328) else Color(0xFFE0F5EE)
    val coral get() = if (isDark) Color(0xFFF87171) else Color(0xFFC85040)
    val coralLight get() = if (isDark) Color(0xFF3B1C1A) else Color(0xFFFCECEA)
    val amber get() = if (isDark) Color(0xFFFBBF24) else Color(0xFFB06820)
    val amberLight get() = if (isDark) Color(0xFF3B2A10) else Color(0xFFFEF0DC)
    val pink get() = if (isDark) Color(0xFFF472B6) else Color(0xFFB04880)
    val pinkLight get() = if (isDark) Color(0xFF3B1A2E) else Color(0xFFFCEAF4)

    val sidebarWidth = 220.dp
    val topbarHeight = 52.dp

    val cornerSm = 8.dp
    val cornerMd = 12.dp
    val cornerLg = 16.dp
    val cornerXl = 20.dp
    val cornerXxl = 24.dp

    val sansFont = YaHeiFamily
    val serifFont = YaHeiFamily
}
