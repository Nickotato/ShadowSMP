package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.ShadowSMP
import me.nickotato.shadowSMP.abilities.Ability
import me.nickotato.shadowSMP.config.Settings
import me.nickotato.shadowSMP.data.PlayerDataStorage
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

object UsurperCopyManager {
    private data class CopiedAbilities(
        val normal: Ability,
        val ultimate: Ability,
        val ghostName: String,
        val ghost: Ghost
    )

    private val copiedAbilities =
        mutableMapOf<UUID, CopiedAbilities>()

    private val expirationTasks =
        mutableMapOf<UUID, BukkitTask>()

    private val expirationTimes = mutableMapOf<UUID, Long>()

    fun copyAbilities(
        player: Player,
        normal: Ability,
        ultimate: Ability,
        ghostName: String,
        ghost: Ghost
    ) {
        val uuid = player.uniqueId

        clear(player)


        copiedAbilities[uuid] = CopiedAbilities(
            normal, ultimate, ghostName, ghost
        )

        val playerData = PlayerManager.getPlayerData(player)
        playerData.stolenGhost = ghost
        PlayerDataStorage.savePlayerData(playerData)

        player.sendMessage("§7You have stolen the ${ghostName}'s power...")

        if (Settings.isEventGhost(ghost)) {
            val expirationTime = System.currentTimeMillis() + 120_000L
            expirationTimes[uuid] = expirationTime

            val task = ShadowSMP.instance.server.scheduler.runTaskLater(
                ShadowSMP.instance,
                Runnable {
                    clear(player)

                    if (player.isOnline) {
                        player.sendMessage(
                            "§7Your stolen abilities have vanished."
                        )
                    }
                }, 20L * 120
            )

            expirationTasks[uuid] = task
        }
    }

    fun getNormalAbility(player: Player): Ability? {
        return copiedAbilities[player.uniqueId]?.normal ?: PlayerManager.getPlayerData(player).stolenGhost?.ability
    }

    fun getUltimateAbility(player: Player): Ability? {
        return copiedAbilities[player.uniqueId]?.ultimate ?: PlayerManager.getPlayerData(player).stolenGhost?.ultimate
    }

    fun getStolenGhostName(player: Player): String? {
        val ghost = copiedAbilities[player.uniqueId]?.ghost
            ?: PlayerManager.getPlayerData(player).stolenGhost
            ?: return null

        return ghost.name.lowercase()
            .replaceFirstChar { it.uppercase() }
    }

    fun getRemainingTimeSeconds(player: Player): Long? {
        val expirationTime = expirationTimes[player.uniqueId] ?: return null
        val remainingMillis = expirationTime.minus(System.currentTimeMillis())

        return ((remainingMillis.coerceAtLeast(0L) + 999L) / 1000L)
    }

    fun hasCopiedAbilities(player: Player): Boolean {
        return copiedAbilities.containsKey(player.uniqueId) ||
                PlayerManager.getPlayerData(player).stolenGhost != null
    }

    fun clear(player: Player) {
        val uuid = player.uniqueId

        copiedAbilities.remove(uuid)
        expirationTasks.remove(uuid)?.cancel()
        expirationTimes.remove(uuid)

        val playerData = PlayerManager.getPlayerData(player)
        playerData.stolenGhost = null
        PlayerDataStorage.savePlayerData(playerData)
    }
}