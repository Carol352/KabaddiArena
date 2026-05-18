package com.kabaddiarena.app.data
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponentTeam: String,
    val matchDate: String,
    val videoLink: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "actions",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class ActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val type: ActionType,
    val points: Int,
    val success: Boolean,
    val zoneX: Float,
    val zoneY: Float,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ActionType(val label: String, val shortLabel: String, val defaultPoints: Int, val isRaid: Boolean) {
    EmptyRaid("Empty Raid", "ER", 0, true),
    TouchPoint("Touch Point", "TP", 1, true),
    BonusPoint("Bonus Point", "BP", 1, true),
    FailedRaid("Caught Raid", "CR", 0, true),
    SuccessfulTackle("Successful Tackle", "ST", 1, false),
    FailedTackle("Failed Tackle", "FT", 0, false),
    SuperTackle("Super Tackle", "SU", 2, false)
}