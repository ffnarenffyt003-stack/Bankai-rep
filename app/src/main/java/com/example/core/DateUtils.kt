package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HunterRank(
    val index: Int,
    val name: String,
    val code: String,
    val minLevel: Int,
    val minXp: Int,
    val accentHex: Long,
    val title: String
)

object HunterRanks {
    val ALL: List<HunterRank> = listOf(
        HunterRank(0, "Rookie", "RK-I", 1, 0, 0xFFC7D1DF, "Initiated Candidate"),
        HunterRank(1, "Bronze", "BR-II", 2, 250, 0xFFCD9462, "Steady Strider"),
        HunterRank(2, "Silver", "SL-III", 4, 750, 0xFFDCE6F5, "Disciplined Runner"),
        HunterRank(3, "Gold", "GD-IV", 6, 1500, 0xFFE9C46A, "Focused Vanguard"),
        HunterRank(4, "Platinum", "PT-V", 9, 2600, 0xFF6FD3F5, "Resilient Tactician"),
        HunterRank(5, "Diamond", "DM-VI", 12, 4200, 0xFF00D9FF, "Precision Sentinel"),
        HunterRank(6, "Elite", "EL-VII", 16, 6500, 0xFF267BFF, "Apex Architect"),
        HunterRank(7, "Master", "MS-VIII", 21, 9800, 0xFF8255FF, "Systems Paragon"),
        HunterRank(8, "Grandmaster", "GM-IX", 27, 14000, 0xFFBB7BFF, "Prime Ascendant"),
        HunterRank(9, "Legend", "LG-X", 35, 20000, 0xFFFFD86F, "Eternal Vanguard")
    )

    fun levelFromXp(xp: Int): Int {
        val safeXp = xp.coerceAtLeast(0)
        // Smooth, balanced curve: 250 * L^1.35 approximation using simple loop
        var level = 1
        while (level < 500 && xpForLevel(level + 1) <= safeXp) {
            level++
        }
        return level
    }

    fun xpForLevel(level: Int): Int {
        if (level <= 1) return 0
        val l = level - 1
        return (l * 200 + (l * l * 50)).coerceAtLeast(0)
    }

    fun xpProgressInLevel(xp: Int): Triple<Int, Int, Float> {
        val level = levelFromXp(xp)
        val currentStart = xpForLevel(level)
        val nextStart = xpForLevel(level + 1)
        val span = (nextStart - currentStart).coerceAtLeast(1)
        val inLevel = (xp - currentStart).coerceIn(0, span)
        return Triple(inLevel, span, inLevel.toFloat() / span.toFloat())
    }

    fun rankForXp(xp: Int): HunterRank {
        val safeXp = xp.coerceAtLeast(0)
        return ALL.lastOrNull { safeXp >= it.minXp } ?: ALL.first()
    }

    fun nextRank(current: HunterRank): HunterRank? =
        ALL.firstOrNull { it.index == current.index + 1 }
}

object DateUtils {
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)

    fun todayKey(): String = synchronized(keyFormat) { keyFormat.format(Date()) }

    fun daysAgoKey(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return synchronized(keyFormat) { keyFormat.format(cal.time) }
    }

    fun weekKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%d-W%02d", year, week)
    }

    fun displayDate(dateKey: String): String {
        return try {
            val date = synchronized(keyFormat) { keyFormat.parse(dateKey) } ?: return dateKey
            synchronized(displayFormat) { displayFormat.format(date) }
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatTimestamp(date: Date?): String {
        if (date == null) return ""
        return synchronized(timeFormat) { timeFormat.format(date) }
    }

    fun formatTimerSeconds(totalSeconds: Int): String {
        val s = totalSeconds.coerceAtLeast(0)
        val hours = s / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun greetingForHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Night protocol"
        }
    }

    fun isMinorAge(age: Int): Boolean = age < 18

    fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "item" }
}
