package me.nickotato.shadowSMP.abilities.usurper

import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object UsurperSuppression {
    private val suppressedPlayers =
        ConcurrentHashMap<UUID, Long>()

    fun suppress(player: Player, seconds: Int) {
        suppressedPlayers[player.uniqueId] = System.currentTimeMillis() + seconds * 1000L
    }

    fun isSuppressed(player: Player): Boolean {
        val expiration = suppressedPlayers[player.uniqueId] ?: return false

        if (System.currentTimeMillis() >= expiration) {
            suppressedPlayers.remove(player.uniqueId)
            return false
        }

        return true
    }

    fun remainingSeconds(player: Player): Int {
        val expiration = suppressedPlayers[player.uniqueId] ?: return 0
        val remaining = expiration - System.currentTimeMillis()

        if (remaining <= 0) {
            suppressedPlayers.remove(player.uniqueId)
            return 0
        }

        return (remaining / 1000).toInt() + 1
    }

    fun clear(player: Player) {
        suppressedPlayers.remove(player.uniqueId)
    }
}