package me.nickotato.shadowSMP.api

import me.nickotato.shadowSMP.data.PlayerData
import me.nickotato.shadowSMP.data.PlayerDataStorage
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.entity.Player

object ShadowSMPAPI {
    fun getGhost(player: Player) : Ghost {
        return PlayerManager.getPlayerData(player).ghost
    }

    fun setGhost(player: Player, ghost: Ghost) {
        PlayerManager.changeGhost(player, ghost)

        val data = PlayerManager.getPlayerData(player)
        PlayerDataStorage.savePlayerData(data)
    }
}