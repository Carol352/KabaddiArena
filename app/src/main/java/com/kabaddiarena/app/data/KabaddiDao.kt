package com.kabaddiarena.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KabaddiDao {
    @Insert
    suspend fun insertMatch(match: MatchEntity): Long

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Insert
    suspend fun insertAction(action: ActionEntity): Long

    @Delete
    suspend fun deleteAction(action: ActionEntity)

    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    fun observeMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatch(matchId: Long): Flow<MatchEntity?>

    @Query("SELECT * FROM actions WHERE matchId = :matchId ORDER BY createdAt ASC")
    fun observeActions(matchId: Long): Flow<List<ActionEntity>>

    @Query("SELECT * FROM actions WHERE matchId = :matchId ORDER BY createdAt DESC LIMIT 1")
    suspend fun latestAction(matchId: Long): ActionEntity?
}
