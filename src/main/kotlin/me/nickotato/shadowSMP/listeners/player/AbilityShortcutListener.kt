package me.nickotato.shadowSMP.listeners.player

import me.nickotato.shadowSMP.ShadowSMP
import me.nickotato.shadowSMP.config.Settings
import me.nickotato.shadowSMP.enums.AbilityType
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerToggleSneakEvent
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

class AbilityShortcutListener: Listener {
    private data class ShiftSequence(
        var count: Int = 0,
        var lastPress: Long = 0,
        var task: BukkitTask? = null
    )

    private val sequences = mutableMapOf<UUID, ShiftSequence>()

    private val shiftWindow = 500L

    @EventHandler
    fun onPlayerToggleSneak(event: PlayerToggleSneakEvent) {
        if (!event.isSneaking) return

        val player = event.player
        val uuid = player.uniqueId

        if (!ShadowSMP.instance.config.getBoolean(
            "ability-shortcuts.$uuid", true
        )) return

        val now = System.currentTimeMillis()

        val sequence = sequences.getOrPut(uuid) {
            ShiftSequence()
        }

        if (now - sequence.lastPress > shiftWindow) {
            sequence.count = 0
        }

        sequence.count = (sequence.count + 1).coerceAtMost(3)
        sequence.lastPress = now

        sequence.task?.cancel()

        sequence.task = Bukkit.getScheduler().runTaskLater(
            ShadowSMP.instance,
            Runnable {
                val completed = sequences.remove(uuid) ?: return@Runnable

                val playerData = PlayerManager.getPlayerData(player)

                if (Settings.ghostsDisabled) return@Runnable

                if (playerData.souls < -5 &&
                    Settings.disableGhostOnSoulLimit
                    ) return@Runnable

                when (completed.count) {
                    2 -> {
                        if (playerData.ghost == Ghost.REVENANT) return@Runnable

                        playerData.ghost.ability.activate(
                            player, AbilityType.NORMAL
                        )
                    }

                    3 -> {
                        if (!playerData.isUpgraded &&
                            Settings.upgradersNeeded
                        ) return@Runnable

                        playerData.ghost.ultimate.activate(
                            player, AbilityType.ULTIMATE
                        )
                    }
                }
            },
            8L
        )
    }
}