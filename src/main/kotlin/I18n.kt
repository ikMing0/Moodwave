import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Lang(val label: String, val nativeLabel: String) {
    EN("English", "English"),
    ZH("中文", "中文")
}

object I18n {
    var lang by mutableStateOf(Lang.ZH)

    val s: Strings get() = when (lang) {
        Lang.EN -> EN
        Lang.ZH -> ZH
    }
}

interface Strings {
    // Sidebar
    val appName: String
    val appTagline: String
    val navMain: String
    val navToday: String
    val navJournal: String
    val navInsights: String
    val navLibrary: String
    val navSoundscapes: String
    val navFavourites: String
    val navAccount: String
    val navSettings: String
    val miniPlayerSub: String
    val proMember: String

    // TopBar
    val todayTitle: String
    val journalTitle: String
    val insightsTitle: String
    val soundscapesTitle: String
    val favouritesTitle: String
    val settingsTitle: String
    val newEntry: String
    val writeNow: String
    val fullReport: String
    val customMix: String
    val browse: String
    val saveChanges: String
    val entries: String
    val packsAvailable: String

    // Today Page
    val goodMorning: String
    val goodAfternoon: String
    val goodEvening: String
    val howAreYou: String
    val heroSub: String
    val streakMsg: String get() = ""
    val checkInDone: String
    val pickYourMood: String
    val moodLow: String
    val moodMeh: String
    val moodCalm: String
    val moodHappy: String
    val moodElated: String
    val energyLevel: String
    val todaysNote: String
    val notePlaceholder: String
    val addTag: String
    val generateSoundscape: String
    val generating: String
    val soundscapeReady: String
    val soundscapePack: String
    val nowPlaying: String
    val aiSuggestion: String
    val aiSuggestionText: String
    val maybeLater: String
    val tryItNow: String

    // Journal
    val searchEntries: String
    val all: String
    val withSound: String
    val thisMonth: String
    val noEntriesMatch: String

    // Detail Panel
    val editEntry: String
    val favourite: String
    val favourited: String
    val delete: String

    // Insights
    val entriesThisMonth: String
    val currentStreak: String
    val daysInRow: String
    val totalEntries: String
    val allTime: String
    val moodDistribution: String
    val topSoundscapesLabel: String
    val plays: String
    val weeklyTrend: String
    val activityHeatmap: String
    val less: String
    val more: String
    val memoryOfMonth: String
    val moodOverTime: String

    // Soundscape names & descriptions
    val scRainForest: String
    val scRainForestDesc: String
    val scDeepSpace: String
    val scDeepSpaceDesc: String
    val scCafeWindow: String
    val scCafeWindowDesc: String
    val scOceanCliff: String
    val scOceanCliffDesc: String
    val scJapaneseMorning: String
    val scJapaneseMorningDesc: String
    val scCyberCity: String
    val scCyberCityDesc: String

    // Filter categories
    val catNature: String
    val catUrban: String
    val catSpace: String
    val catFocus: String
    val catSleep: String

    // Demo entry data
    val demoTitle1: String
    val demoText1: String
    val demoTag1: String
    val demoTitle2: String
    val demoText2: String
    val demoTag2: String
    val demoTitle3: String
    val demoText3: String
    val demoTag3a: String
    val demoTag3b: String
    val demoTitle4: String
    val demoText4: String
    val demoTag4: String
    val demoTitle5: String
    val demoText5: String
    val demoTag5: String
    val demoTitle6: String
    val demoText6: String
    val demoTag6: String

    // User info
    val userName: String
    val userEmail: String

    // Quote
    val memoryQuote: String
    val memoryQuoteDate: String

    // Calendar day headers
    val daySun: String
    val dayMon: String
    val dayTue: String
    val dayWed: String
    val dayThu: String
    val dayFri: String
    val daySat: String

    // Streak
    val streakKeepGoing: String

    // Detail
    val playedWithEntry: String

    // Settings options
    val seconds5: String
    val seconds10: String
    val seconds30: String
    val darkTheme: String
    val lightTheme: String

    // Subscription
    val moodwaveProLabel: String
    val renewsInfo: String
    val subFeatureHistory: String
    val subFeatureAi: String
    val subFeaturePacks: String

    // Count label
    val saved: String

    // Other
    val quietAfternoon: String
    val generated: String

    // Soundscapes
    val find: String

    // Favourites
    val favTitle: String
    val favSub: String
    val browseJournal: String
    val exploreSoundscapes: String

    // Settings
    val general: String
    val soundAndAudio: String
    val notifications: String
    val privacyAndData: String
    val subscription: String
    val signOut: String
    val appearance: String
    val theme: String
    val themeDesc: String
    val compactView: String
    val compactViewDesc: String
    val language: String
    val languageDesc: String
    val dailyCheckIn: String
    val reminderTime: String
    val reminderTimeDesc: String
    val dailyReminder: String
    val dailyReminderDesc: String
    val streakProtection: String
    val streakProtectionDesc: String
    val audio: String
    val fadeInDuration: String
    val fadeInDesc: String
    val autoPlayOnOpen: String
    val autoPlayDesc: String
    val dataAndPrivacy: String
    val iCloudSync: String
    val iCloudSyncDesc: String
    val exportAllData: String
    val exportDesc: String
    val export: String
    val deleteAccount: String
    val deleteAccountDesc: String
    val currentPlan: String
    val notificationsSoon: String
    val confirmSignOut: String
    val confirmDeleteMsg: String
    val confirmDeleteHint: String
    val cancel: String
    val signOutBtn: String
    val permanentDelete: String
    val edit: String
}

private object EN : Strings {
    override val appName = "Moodwave"
    override val appTagline = "Emotional soundtrack"
    override val navMain = "Main"
    override val navToday = "Today"
    override val navJournal = "Journal"
    override val navInsights = "Insights"
    override val navLibrary = "Library"
    override val navSoundscapes = "Soundscapes"
    override val navFavourites = "Favourites"
    override val navAccount = "Account"
    override val navSettings = "Settings"
    override val miniPlayerSub = "Rain forest · Calm"
    override val proMember = "Pro member"

    override val todayTitle = "Today"
    override val journalTitle = "Journal"
    override val insightsTitle = "Insights"
    override val soundscapesTitle = "Soundscapes"
    override val favouritesTitle = "Favourites"
    override val settingsTitle = "Settings"
    override val newEntry = "New entry"
    override val writeNow = "Write now"
    override val fullReport = "Full report"
    override val customMix = "Custom mix"
    override val browse = "Browse"
    override val saveChanges = "Save changes"
    override val entries = "entries"
    override val packsAvailable = "12 packs available"

    override val goodMorning = "Good morning,"
    override val goodAfternoon = "Good afternoon,"
    override val goodEvening = "Good evening,"
    override val howAreYou = "how are you feeling?"
    override val heroSub = "Take a quiet moment to check in with yourself. Your entry today will shape tonight's soundscape."
    override val checkInDone = "Check-in done"
    override val pickYourMood = "Pick your mood"
    override val moodLow = "Low"
    override val moodMeh = "Meh"
    override val moodCalm = "Calm"
    override val moodHappy = "Happy"
    override val moodElated = "Elated"
    override val energyLevel = "Energy level"
    override val todaysNote = "Today's note"
    override val notePlaceholder = "Write a few words about your day…"
    override val addTag = "Add tag"
    override val generateSoundscape = "✨  Generate today's soundscape"
    override val generating = "⏳  Generating…"
    override val soundscapeReady = "✓  Soundscape ready — play it"
    override val soundscapePack = "Soundscape pack"
    override val nowPlaying = "Now playing"
    override val aiSuggestion = "AI Suggestion"
    override val aiSuggestionText = "Based on your calm evening mood, Ocean Cliff might suit you even better tonight…"
    override val maybeLater = "Maybe later"
    override val tryItNow = "Try it now"

    override val searchEntries = "Search entries…"
    override val all = "All"
    override val withSound = "🎵 With sound"
    override val thisMonth = "This month"
    override val noEntriesMatch = "No entries match your filter"

    override val editEntry = "Edit entry"
    override val favourite = "♡ Favourite"
    override val favourited = "♥ Favourited"
    override val delete = "Delete"

    override val entriesThisMonth = "Entries this month"
    override val currentStreak = "Current streak"
    override val daysInRow = "days in a row"
    override val totalEntries = "Total entries"
    override val allTime = "all time"
    override val moodDistribution = "Mood distribution · this month"
    override val topSoundscapesLabel = "Top soundscapes"
    override val plays = "plays"
    override val weeklyTrend = "Weekly trend · entries"
    override val activityHeatmap = "Activity heatmap · 13 weeks"
    override val less = "Less"
    override val more = "More"
    override val memoryOfMonth = "✨ Memory of the month"
    override val moodOverTime = "Mood over time · 30 days"

    // Soundscape names & descriptions
    override val scRainForest = "Rain forest"
    override val scRainForestDesc = "Layered tropical ambience with distant rain and birdsong"
    override val scDeepSpace = "Deep space"
    override val scDeepSpaceDesc = "Vast drone textures, sub-bass hum and cosmic stillness"
    override val scCafeWindow = "Café window"
    override val scCafeWindowDesc = "Gentle chatter, espresso steam, soft jazz undertones"
    override val scOceanCliff = "Ocean cliff"
    override val scOceanCliffDesc = "Rolling waves, seabird calls and salt-air open sky"
    override val scJapaneseMorning = "Japanese morning"
    override val scJapaneseMorningDesc = "Temple bells, bamboo rustling, mountain stream"
    override val scCyberCity = "Cyber city"
    override val scCyberCityDesc = "Neon rain, distant traffic and synth drones"

    // Filter categories
    override val catNature = "Nature"
    override val catUrban = "Urban"
    override val catSpace = "Space"
    override val catFocus = "Focus"
    override val catSleep = "Sleep"

    // Demo entry data
    override val demoTitle1 = "Quiet afternoon calm"
    override val demoText1 = "Had a slow productive morning, coffee and plenty of sunlight. Feeling settled, everything clicking into place quietly. Decided on a long walk after dinner to shake off the last of the afternoon haze."
    override val demoTag1 = "Evening"
    override val demoTitle2 = "Great presentation day"
    override val demoText2 = "Nailed the client deck. The team energy was electric, everyone left the room buzzing. Walk and street food after to celebrate. Days like this remind you why you do the work."
    override val demoTag2 = "Work win"
    override val demoTitle3 = "Birthday dinner vibes"
    override val demoText3 = "Best dinner in months. Old friends, endless food, laughing until it hurt. One of those nights you want to bottle up and keep forever. We stayed until they turned the lights off."
    override val demoTag3a = "Social"
    override val demoTag3b = "Milestone"
    override val demoTitle4 = "Rainy Sunday slump"
    override val demoText4 = "Couldn't focus on anything. Kept scrolling. The rain felt suffocating. Eventually turned on the soundscape and it helped me breathe. Small victory."
    override val demoTag4 = "Weekend"
    override val demoTitle5 = "Flow state at last"
    override val demoText5 = "Worked until midnight but it felt good. The kind of deep work that makes you forget time. Moodwave played the Deep Space pack the whole time. Doing this again."
    override val demoTag5 = "Focus"
    override val demoTitle6 = "Spring walk clarity"
    override val demoText6 = "Long walk in the park after a week stuck indoors. Everything felt lighter. Cherry blossoms were out. Took a hundred photos."
    override val demoTag6 = "Outdoors"

    // User info
    override val userName = "You Lin"
    override val userEmail = "youlin@example.com"

    // Quote
    override val memoryQuote = "One of those nights you want to bottle up and keep forever."
    override val memoryQuoteDate = "April 22 · Birthday dinner · Elated"

    override val daySun = "S"
    override val dayMon = "M"
    override val dayTue = "T"
    override val dayWed = "W"
    override val dayThu = "T"
    override val dayFri = "F"
    override val daySat = "S"
    override val streakKeepGoing = "day streak — keep it going!"
    override val playedWithEntry = "Played with this entry"
    override val seconds5 = "5 seconds"
    override val seconds10 = "10 seconds"
    override val seconds30 = "30 seconds"
    override val darkTheme = "Dark"
    override val lightTheme = "Light"
    override val moodwaveProLabel = "Moodwave Pro ✦"
    override val renewsInfo = "Renews May 29, 2026 · \$9.99/mo"
    override val subFeatureHistory = "Unlimited history & cloud sync"
    override val subFeatureAi = "AI-generated soundscapes"
    override val subFeaturePacks = "All soundscape packs · 12 total"
    override val saved = "saved"

    // Other
    override val quietAfternoon = "Quiet Afternoon"
    override val generated = "Generated"

    override val find = "Find…"

    override val favTitle = "Your favourites live here"
    override val favSub = "Heart any journal entry or soundscape to save\nit here for quick access and replaying."
    override val browseJournal = "Browse journal"
    override val exploreSoundscapes = "Explore soundscapes"

    override val general = "General"
    override val soundAndAudio = "Sound & audio"
    override val notifications = "Notifications"
    override val privacyAndData = "Privacy & data"
    override val subscription = "Subscription"
    override val signOut = "Sign out"
    override val appearance = "Appearance"
    override val theme = "Theme"
    override val themeDesc = "Choose how Moodwave looks"
    override val compactView = "Compact view"
    override val compactViewDesc = "Show more entries per screen"
    override val language = "Language"
    override val languageDesc = "Choose display language"
    override val dailyCheckIn = "Daily check-in"
    override val reminderTime = "Reminder time"
    override val reminderTimeDesc = "When to nudge you each day"
    override val dailyReminder = "Daily reminder"
    override val dailyReminderDesc = "Get a push notification to check in"
    override val streakProtection = "Streak protection"
    override val streakProtectionDesc = "Allow one missed day per week"
    override val audio = "Audio"
    override val fadeInDuration = "Fade-in duration"
    override val fadeInDesc = "How long soundscapes ramp up"
    override val autoPlayOnOpen = "Auto-play on open"
    override val autoPlayDesc = "Resume last soundscape on launch"
    override val dataAndPrivacy = "Data & privacy"
    override val iCloudSync = "iCloud sync"
    override val iCloudSyncDesc = "Back up entries across devices"
    override val exportAllData = "Export all data"
    override val exportDesc = "Download your full journal as JSON"
    override val export = "Export"
    override val deleteAccount = "Delete account"
    override val deleteAccountDesc = "Permanently remove all data"
    override val currentPlan = "Current plan"
    override val notificationsSoon = "Notification settings coming soon"
    override val confirmSignOut = "Are you sure you want to sign out?"
    override val confirmDeleteMsg = "Deleting your account will permanently erase all data. This action cannot be undone."
    override val confirmDeleteHint = "Type DELETE to confirm:"
    override val cancel = "Cancel"
    override val signOutBtn = "Sign out"
    override val permanentDelete = "Permanently delete"
    override val edit = "Edit"
}

private object ZH : Strings {
    override val appName = "Moodwave"
    override val appTagline = "情绪音乐日记"
    override val navMain = "主要"
    override val navToday = "今天"
    override val navJournal = "日记"
    override val navInsights = "洞察"
    override val navLibrary = "音乐库"
    override val navSoundscapes = "音景"
    override val navFavourites = "收藏"
    override val navAccount = "账户"
    override val navSettings = "设置"
    override val miniPlayerSub = "雨林 · 平静"
    override val proMember = "Pro 会员"

    override val todayTitle = "今天"
    override val journalTitle = "日记"
    override val insightsTitle = "洞察"
    override val soundscapesTitle = "音景"
    override val favouritesTitle = "收藏"
    override val settingsTitle = "设置"
    override val newEntry = "新建日记"
    override val writeNow = "写日记"
    override val fullReport = "完整报告"
    override val customMix = "自定义混音"
    override val browse = "浏览"
    override val saveChanges = "保存更改"
    override val entries = "条记录"
    override val packsAvailable = "12 个音景包可用"

    override val goodMorning = "早上好，"
    override val goodAfternoon = "下午好，"
    override val goodEvening = "晚上好，"
    override val howAreYou = "你今天感觉怎么样？"
    override val heroSub = "花一刻安静的时间关注一下自己。今天的记录将塑造今晚的音景。"
    override val checkInDone = "已签到"
    override val pickYourMood = "选择你的情绪"
    override val moodLow = "低落"
    override val moodMeh = "一般"
    override val moodCalm = "平静"
    override val moodHappy = "开心"
    override val moodElated = "兴奋"
    override val energyLevel = "能量等级"
    override val todaysNote = "今日笔记"
    override val notePlaceholder = "写几句关于今天的感受……"
    override val addTag = "添加标签"
    override val generateSoundscape = "✨  生成今日音景"
    override val generating = "⏳  生成中…"
    override val soundscapeReady = "✓  音景已就绪 — 播放"
    override val soundscapePack = "音景包"
    override val nowPlaying = "正在播放"
    override val aiSuggestion = "AI 建议"
    override val aiSuggestionText = "根据你今晚平静的情绪，Ocean Cliff 可能更适合你……"
    override val maybeLater = "稍后再说"
    override val tryItNow = "立即尝试"

    override val searchEntries = "搜索日记…"
    override val all = "全部"
    override val withSound = "🎵 有音景"
    override val thisMonth = "本月"
    override val noEntriesMatch = "没有匹配的日记条目"

    override val editEntry = "编辑"
    override val favourite = "♡ 收藏"
    override val favourited = "♥ 已收藏"
    override val delete = "删除"

    override val entriesThisMonth = "本月条目"
    override val currentStreak = "连续打卡"
    override val daysInRow = "天"
    override val totalEntries = "总条目"
    override val allTime = "所有时间"
    override val moodDistribution = "情绪分布 · 本月"
    override val topSoundscapesLabel = "热门音景"
    override val plays = "次播放"
    override val weeklyTrend = "每周趋势 · 条目"
    override val activityHeatmap = "活跃热力图 · 13 周"
    override val less = "少"
    override val more = "多"
    override val memoryOfMonth = "✨ 本月回忆"
    override val moodOverTime = "情绪趋势 · 30 天"

    // Soundscape names & descriptions
    override val scRainForest = "热带雨林"
    override val scRainForestDesc = "层次丰富的热带氛围，远处的雨声和鸟鸣"
    override val scDeepSpace = "深空"
    override val scDeepSpaceDesc = "广袤的无人机音效、低频嗡鸣和宇宙寂静"
    override val scCafeWindow = "咖啡馆窗边"
    override val scCafeWindowDesc = "轻声闲聊、咖啡蒸汽、柔和的爵士乐"
    override val scOceanCliff = "海崖"
    override val scOceanCliffDesc = "翻涌的海浪、海鸟的叫声和咸湿的海风"
    override val scJapaneseMorning = "日式清晨"
    override val scJapaneseMorningDesc = "寺庙钟声、竹林沙沙声、山间溪流"
    override val scCyberCity = "赛博之城"
    override val scCyberCityDesc = "霓虹雨、远方车流和合成器音景"

    // Filter categories
    override val catNature = "自然"
    override val catUrban = "城市"
    override val catSpace = "太空"
    override val catFocus = "专注"
    override val catSleep = "睡眠"

    // Demo entry data
    override val demoTitle1 = "安静的午后时光"
    override val demoText1 = "度过了一个缓慢但高效的早晨，咖啡和充足的阳光。感觉心安，一切都在悄然就位。晚饭后决定散一个长步，驱散了最后的午后倦意。"
    override val demoTag1 = "傍晚"
    override val demoTitle2 = "出色的演讲日"
    override val demoText2 = "客户汇报大获成功。团队士气高涨，每个人离开会议室时都充满活力。之后散步加路边小吃庆祝。这种日子让你想起为什么要做这份工作。"
    override val demoTag2 = "工作胜利"
    override val demoTitle3 = "生日晚宴的氛围"
    override val demoText3 = "几个月来最棒的晚餐。老朋友、吃不完的美食、笑到肚子疼。那种你想把它装进瓶子永远保存的夜晚。我们一直待到他们关灯。"
    override val demoTag3a = "社交"
    override val demoTag3b = "里程碑"
    override val demoTitle4 = "阴雨周日的低谷"
    override val demoText4 = "什么都无法集中注意力。一直在刷手机。雨让人感到窒息。最终打开了音景，总算能喘口气了。小小的胜利。"
    override val demoTag4 = "周末"
    override val demoTitle5 = "终于进入心流状态"
    override val demoText5 = "工作到午夜但感觉很好。那种让你忘记时间的深度工作。Moodwave 全程播放着深空音景包。下次还要这样。"
    override val demoTag5 = "专注"
    override val demoTitle6 = "春日散步的清明"
    override val demoText6 = "在被困室内一周后终于去公园散了个长步。一切都变得轻盈了。樱花开了。拍了一百张照片。"
    override val demoTag6 = "户外"

    // User info
    override val userName = "游林"
    override val userEmail = "youlin@example.com"

    // Quote
    override val memoryQuote = "那种你想把它装进瓶子永远保存的夜晚。"
    override val memoryQuoteDate = "4月22日 · 生日晚宴 · 兴奋"

    override val daySun = "日"
    override val dayMon = "一"
    override val dayTue = "二"
    override val dayWed = "三"
    override val dayThu = "四"
    override val dayFri = "五"
    override val daySat = "六"
    override val streakKeepGoing = "天连续打卡 — 继续加油！"
    override val playedWithEntry = "与此条目一同播放"
    override val seconds5 = "5 秒"
    override val seconds10 = "10 秒"
    override val seconds30 = "30 秒"
    override val darkTheme = "深色"
    override val lightTheme = "浅色"
    override val moodwaveProLabel = "Moodwave Pro ✦"
    override val renewsInfo = "续期 2026年5月29日 · ¥69/月"
    override val subFeatureHistory = "无限历史记录与云同步"
    override val subFeatureAi = "AI 生成音景"
    override val subFeaturePacks = "全部音景包 · 共 12 个"
    override val saved = "个已收藏"

    // Other
    override val quietAfternoon = "安静的午后"
    override val generated = "已生成"

    override val find = "搜索…"

    override val favTitle = "你的收藏在这里"
    override val favSub = "给任何日记或音景点赞，即可在这里\n快速访问和重新播放。"
    override val browseJournal = "浏览日记"
    override val exploreSoundscapes = "探索音景"

    override val general = "通用"
    override val soundAndAudio = "声音与音频"
    override val notifications = "通知"
    override val privacyAndData = "隐私与数据"
    override val subscription = "订阅"
    override val signOut = "退出登录"
    override val appearance = "外观"
    override val theme = "主题"
    override val themeDesc = "选择 Moodwave 的外观"
    override val compactView = "紧凑视图"
    override val compactViewDesc = "每屏显示更多条目"
    override val language = "语言"
    override val languageDesc = "选择显示语言"
    override val dailyCheckIn = "每日签到"
    override val reminderTime = "提醒时间"
    override val reminderTimeDesc = "每天什么时候提醒你"
    override val dailyReminder = "每日提醒"
    override val dailyReminderDesc = "推送通知提醒你签到"
    override val streakProtection = "连续保护"
    override val streakProtectionDesc = "每周允许错过一天"
    override val audio = "音频"
    override val fadeInDuration = "淡入时长"
    override val fadeInDesc = "音景渐入的时间"
    override val autoPlayOnOpen = "打开时自动播放"
    override val autoPlayDesc = "启动时恢复上次的音景"
    override val dataAndPrivacy = "数据与隐私"
    override val iCloudSync = "iCloud 同步"
    override val iCloudSyncDesc = "跨设备备份日记"
    override val exportAllData = "导出所有数据"
    override val exportDesc = "将完整日记下载为 JSON"
    override val export = "导出"
    override val deleteAccount = "删除账户"
    override val deleteAccountDesc = "永久删除所有数据"
    override val currentPlan = "当前方案"
    override val notificationsSoon = "通知设置即将推出"
    override val confirmSignOut = "确定要退出登录吗？"
    override val confirmDeleteMsg = "删除账户将永久清除所有数据，此操作不可撤销。"
    override val confirmDeleteHint = "请输入 DELETE 以确认："
    override val cancel = "取消"
    override val signOutBtn = "退出"
    override val permanentDelete = "永久删除"
    override val edit = "编辑"
}
