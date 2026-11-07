package me.nickotato.shadowSMP.manager

import me.nickotato.shadowSMP.ShadowSMP
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.scheduler.BukkitRunnable
import java.util.UUID

object AbilityManager {
    val invulnerablePlayers  = mutableSetOf<UUID>()
    val trueDamagePlayers = mutableSetOf<UUID>()
    val locationHistory = mutableMapOf<UUID, ArrayDeque<Location>>()
    val tempNoFallPlayers = mutableSetOf<UUID>()
    val sprigganAbilityPlayers = mutableSetOf<UUID>()
    val sprigganUltimatePlayers = mutableSetOf<UUID>()

    val lastDamageTime = mutableMapOf<UUID, Long>()

    private const val DAMAGE_LOCKOUT = 2 * 60 * 1000L


    fun beginTrackingLocations() {
        object : BukkitRunnable() {
            override fun run() {
                for (player in Bukkit.getOnlinePlayers()) {
                    val deque = locationHistory.getOrPut(player.uniqueId) { ArrayDeque() }
                    deque.addFirst(player.location.clone())
                    if (deque.size > 30) deque.removeLast()
                }
            }
        }.runTaskTimer(ShadowSMP.instance, 20L, 20L )
    }


    fun markPlayerDamaged(player: UUID) {
        lastDamageTime[player] = System.currentTimeMillis()
    }

    fun wasRecentlyDamaged(player: UUID): Boolean {
        val lastDamage = lastDamageTime[player] ?: return false
        return System.currentTimeMillis() - lastDamage < DAMAGE_LOCKOUT
    }

    fun getDamageLockoutRemaining(player: UUID): Long {
        val lastDamage = lastDamageTime[player] ?: return 0L
        return (DAMAGE_LOCKOUT - (System.currentTimeMillis() - lastDamage))
            .coerceAtLeast(0L)
    }
}