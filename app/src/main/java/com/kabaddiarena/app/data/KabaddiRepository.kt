package com.kabaddiarena.app.data

class KabaddiRepository(private val dao: KabaddiDao) {
    fun observeMatches() = dao.observeMatches()
    fun observeMatch(matchId: Long) = dao.observeMatch(matchId)
    fun observeActions(matchId: Long) = dao.observeActions(matchId)

    suspend fun createMatch(opponentTeam: String, matchDate: String): Long {
        return dao.insertMatch(
            MatchEntity(
                opponentTeam = opponentTeam.trim().ifBlank { "Practice Team" },
                matchDate = matchDate.trim().ifBlank { "Today" }
            )
        )
    }

    suspend fun updateVideo(match: MatchEntity, link: String) {
        dao.updateMatch(match.copy(videoLink = link.trim()))
    }

    suspend fun logAction(matchId: Long, type: ActionType, x: Float, y: Float) {
        dao.insertAction(
            ActionEntity(
                matchId = matchId,
                type = type,
                points = type.defaultPoints,
                success = when (type) {
                    ActionType.EmptyRaid, ActionType.FailedRaid, ActionType.FailedTackle -> false
                    else -> true
                },
                zoneX = x.coerceIn(0f, 1f),
                zoneY = y.coerceIn(0f, 1f)
            )
        )
    }

    suspend fun undoLatest(matchId: Long) {
        dao.latestAction(matchId)?.let { dao.deleteAction(it) }
    }
}
