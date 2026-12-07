package me.nickotato.shadowSMP.commands

import me.nickotato.shadowSMP.abilities.usurper.UsurperCopyManager
import me.nickotato.shadowSMP.abilities.usurper.UsurperSuppression
import me.nickotato.shadowSMP.config.Settings
import me.nickotato.shadowSMP.data.PlayerData
import me.nickotato.shadowSMP.enums.AbilityType
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class AbilityCommand: CommandExecutor {
    override fun onCommand(sender: CommandSender, p1: Command, p2: String, p3: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("§cOnly a player can use this command")
            return false
        }

        val playerData: PlayerData = PlayerManager.getPlayerData(sender)

        val souls = playerData.souls

        if (souls < -5 && Settings.disableGhostOnSoulLimit) {
            sender.sendMessage("§cYou need -5 souls or more to use this ability")
            return true
        }

        if (Settings.ghostsDisabled) {
            sender.sendMessage("§cGhosts are disabled")
            return true
        }

        val ghost = playerData.ghost

        if (ghost == Ghost.REVENANT) {
            sender.sendMessage("§cYou can use this ability by jumping mid-air")
//            return true
        }

        if (UsurperSuppression.isSuppressed(sender)) {
            sender.sendMessage("§cThe Usurper disabled your ghost.")
            return true
        }

        val copiedAbility = UsurperCopyManager.getNormalAbility(sender)

        if (copiedAbility != null && ghost == Ghost.USURPER) {
            copiedAbility.activate(sender, AbilityType.NORMAL)
        } else {
            ghost.ability.activate(sender, AbilityType.NORMAL)
        }

//        ghost.ability.activate(sender, AbilityType.NORMAL)

        return true
    }
}