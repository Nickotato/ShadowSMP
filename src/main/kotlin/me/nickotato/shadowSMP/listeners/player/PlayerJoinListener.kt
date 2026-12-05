package me.nickotato.shadowSMP.listeners.player

import me.nickotato.shadowSMP.abilities.usurper.UsurperCopyManager
import me.nickotato.shadowSMP.config.Settings
import me.nickotato.shadowSMP.data.PlayerData
import me.nickotato.shadowSMP.data.PlayerDataStorage
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.AbilityManager
import me.nickotato.shadowSMP.manager.PlayerManager
import net.kyori.adventure.text.Component
import org.bukkit.GameMode
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class PlayerJoinListener: Listener {
    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player

        val existing = PlayerDataStorage.loadPlayerData(player.uniqueId) ?: PlayerData(
            player.uniqueId,
            player.name,
            0,
            false,
            PlayerManager.getRandomGhost(player),
            null,
            null,
        )

        PlayerManager.addNewPlayerFromData(existing)

        val playerData = PlayerManager.getPlayerData(player)

        if (!player.hasPlayedBefore()) {
            event.joinMessage(Component.text("§e Welcome §a${player.name} §eto the server for the first time!!!"))
            player.sendMessage("§3Your ghost is §d${playerData.ghost.name}")

        }

        player.allowFlight = playerData.ghost == Ghost.REVENANT || player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val player = event.player
//        val data = PlayerManager.players[player.uniqueId] ?: return
        val data = PlayerManager.getPlayerData(player)
        PlayerDataStorage.savePlayerData(data)
        PlayerManager.players.remove(player.uniqueId)

//        if (player.gameMode == GameMode.SPECTATOR) {
//            player.gameMode = GameMode.SURVIVAL
//        }

        if (data.stolenGhost != null &&
            Settings.isEventGhost(data.stolenGhost!!)) {
                UsurperCopyManager.clear(player)
            }

        if (AbilityManager.invulnerablePlayers.contains(player.uniqueId)) {
            AbilityManager.invulnerablePlayers.remove(player.uniqueId)
        }

        AbilityManager.locationHistory.remove(player.uniqueId)
    }
}