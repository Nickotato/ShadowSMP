package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.ShadowSMP
import me.nickotato.shadowSMP.abilities.Ability
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

object UsurperCopyManager {
    private data class CopiedAbilities(
        val normal: Ability,
        val ultimate: Ability,
    )

    private val copiedAbilities =
        mutableMapOf<UUID, CopiedAbilities>()

    private val expirationTasks =
        mutableMapOf<UUID, BukkitTask>()

    fun copyAbilities(
        player: Player,
        normal: Ability,
        ultimate: Ability,
        ghostName: String
    ) {
        val uuid = player.uniqueId

        expirationTasks.remove(uuid)?.cancel()

        copiedAbilities[uuid] = CopiedAbilities(
            normal, ultimate
        )

        player.sendMessage("§7You have stolen the ${ghostName}'s power...")

        val task = ShadowSMP.instance.server.scheduler.runTaskLater(
            ShadowSMP.instance,
            Runnable {
                copiedAbilities.remove(uuid)
                expirationTasks.remove(uuid)

                if (player.isOnline) {
                    player.sendMessage("§7Your stolen abilities have vanished")
                }
            },
            20L * 120
        )

        expirationTasks[uuid] = task
    }

    fun getNormalAbility(player: Player): Ability? {
        return copiedAbilities[player.uniqueId]?.normal
    }

    fun getUltimateAbility(player: Player): Ability? {
        return copiedAbilities[player.uniqueId]?.ultimate
    }

    fun hasCopiedAbilities(player: Player): Boolean {
        return copiedAbilities.containsKey(player.uniqueId)
    }

    fun clear(player: Player) {
        val uuid = player.uniqueId

        copiedAbilities.remove(uuid)
        expirationTasks.remove(uuid)?.cancel()
    }
}