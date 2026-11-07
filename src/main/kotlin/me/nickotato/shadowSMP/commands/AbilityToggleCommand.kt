package me.nickotato.shadowSMP.commands

import me.nickotato.shadowSMP.ShadowSMP
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class AbilityToggleCommand: CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("§cOnly players can use this command")
            return true
        }

        val player = sender
        val config = ShadowSMP.instance.config
        val path = "ability-shortcuts.${player.uniqueId}"

        val enabled = config.getBoolean(path, true)
        val newState = !enabled

        config.set(path, newState)
        ShadowSMP.instance.saveConfig()

        player.sendMessage(
            if (newState) "§aAbility shortcuts enabled"
                else "§cAbility shortcuts disabled"
        )

        return true
    }
}