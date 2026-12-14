package com.example.data.model

import com.squareup.moshi.JsonClass

// How a rule behaves: block specific content, whole app, or only after a daily limit.
enum class BlockMode {
    CONTENT_LEVEL,
    HARD_BLOCK,
    DAILY_ALLOWANCE
}

// Persisted rule describing what to block for one app/package.
@JsonClass(generateAdapter = true)
data class BlockedAppRule(
    val id: String,
    val appName: String,
    val packageName: String,
    val blockMode: BlockMode,
    val filterLabel: String,
    val scheduleText: String,
    val isEnabled: Boolean = true,
    val attemptsBlockedCount: Int = 0,
    val usedMinutes: Int = 0,
    val totalAllowedMinutes: Int = 0,
    val category: String = "Social",
    /**
     * Ids from [ContentCatalog] this rule blocks, for CONTENT_LEVEL rules.
     * Empty means "the app's short-form feeds", which is how older rules behave.
     */
    val blockedContentIds: List<String> = emptyList(),
    /**
     * Daily budget in minutes for the selected content, for CONTENT_LEVEL rules.
     * Zero means block on sight, which is the original behaviour.
     */
    val contentAllowanceMinutes: Int = 0,
    /**
     * View ids captured from the user's own device with "Teach this screen".
     *
     * Built-in catalogue entries are written from published naming and cannot be
     * verified for every app and version; these are observed on the actual phone, so
     * they are the authoritative signal when present.
     */
    val learnedViewIds: List<String> = emptyList()
)

data class FocusSession(
    val id: String = "session_active",
    val title: String = "Deep Work",
    val targetGoal: String = "Finish my DSA practice before 7 PM.",
    val remainingSeconds: Int = 41 * 60 + 27,
    val totalDurationSeconds: Int = 60 * 60,
    val isRunning: Boolean = true,
    val isPaused: Boolean = false,
    val blockedApps: List<String> = listOf("Instagram (Reels)", "YouTube (Shorts)", "TikTok (Full)"),
    val endTimeText: String = "10:45 AM"
) {
    val formattedRemainingTime: String
        get() {
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }

    val progressFraction: Float
        get() = if (totalDurationSeconds > 0) {
            1f - (remainingSeconds.toFloat() / totalDurationSeconds)
        } else 0f
}

@JsonClass(generateAdapter = true)
data class InterventionConfig(
    val targetApp: String = "Instagram Reels",
    val customQuote: String = "“You promised yourself you'd finish your DSA practice before 7 PM.”",
    val subMessage: String = "Your future self will thank you for closing this.",
    val anchorLabel: String = "Personal Anchor",
    val anchorImageUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuDESc1fd_Wm_4448JK6b2fSMx4mxP0vgXDgYdHpdFrTCQUARqwGXm7XDpSzlPLI5x4R1BqiqF54C6i38AQp-VLBitCiovRKv0M2j5izU9h-_UBsGq9UyMl1cDuiO7fr3UtYTPV13cZ33QQuQlGNBxmeQYkd7gM6jePirbpUOSyWY0rlSxI3KtOHLtgwUEgCyFa-6wHgeH9y0m1JzRGihQ1MVefPmepTYth3TqOL-tjakCtuwHjE89ordA",
    val countdownSeconds: Int = 7,
    val activeTargetName: String = "Master Binary Trees",
    val activeTargetBadge: String = "60m Deep Work"
)

data class AppInterventionStat(
    val appName: String,
    val subtext: String,
    val attemptsCount: Int,
    val timeFormatted: String = "",
    val reductionPercentText: String = "",
    val progressFraction: Float = 0.35f,
    /** Package of the app, so the UI can show its real launcher icon. */
    val packageName: String = ""
)

data class WeeklyBalanceDay(
    val dayLabel: String,
    val focusFraction: Float,
    val impulseFraction: Float,
    val isHighlighted: Boolean = false
)

data class DailyStats(
    val focusScorePercent: Int = 0,
    val focusedTodayMinutes: Int = 0,
    val recoveredMinutesToday: Int = 0,
    val blockedAttemptsToday: Int = 0,
    val totalBlockedAllTime: Int = 0,
    val activeScreenTimeText: String = "0m",
    val screenTimeReductionPercent: Int = 0,
    val screenTimeComparisonText: String = "",
    val deepFocusWeeklyText: String = "0m",
    val recoveredWeeklyText: String = "0m",
    val blockedWeeklyCount: Int = 0,
    val streakDays: Int = 0,
    val streakProtectedPercent: Int = 0,
    val yesterdayFocusedMinutes: Int = 0,
    val focusChangePercent: Int = 0,
    val hasYesterdayFocus: Boolean = false,
    val todayGoalText: String = ""
)
