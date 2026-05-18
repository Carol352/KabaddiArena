package com.kabaddiarena.app.model

import com.kabaddiarena.app.data.ActionEntity

data class PerformanceStats(
    val totalPoints: Int = 0,
    val totalRaids: Int = 0,
    val successfulRaids: Int = 0,
    val totalTackles: Int = 0,
    val successfulTackles: Int = 0,
    val raidSuccess: Int = 0,
    val tackleSuccess: Int = 0,
    val weakZone: String = "No catches yet"
)

fun List<ActionEntity>.toPerformanceStats(): PerformanceStats {
    val raids = filter { it.type.isRaid }
    val tackles = filter { !it.type.isRaid }
    val successfulRaids = raids.count { it.success && it.points > 0 }
    val successfulTackles = tackles.count { it.success && it.points > 0 }
    val caughtRaids = filter { it.type.name == "FailedRaid" }
    val weakZone = caughtRaids
        .groupBy { courtZoneName(it.zoneX, it.zoneY) }
        .maxByOrNull { it.value.size }
        ?.key ?: "No catches yet"

    return PerformanceStats(
        totalPoints = sumOf { it.points },
        totalRaids = raids.size,
        successfulRaids = successfulRaids,
        totalTackles = tackles.size,
        successfulTackles = successfulTackles,
        raidSuccess = percent(successfulRaids, raids.size),
        tackleSuccess = percent(successfulTackles, tackles.size),
        weakZone = weakZone
    )
}

fun courtZoneName(x: Float, y: Float): String {
    val vertical = when {
        y < 0.33f -> "Left"
        y > 0.66f -> "Right"
        else -> "Center"
    }
    val depth = if (x < 0.5f) "Deep" else "Baulk"
    return "$vertical $depth"
}

private fun percent(successful: Int, total: Int): Int {
    return if (total == 0) 0 else ((successful.toFloat() / total) * 100).toInt()
}
