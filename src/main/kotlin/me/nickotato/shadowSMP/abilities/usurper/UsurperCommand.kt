package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.utils.CommandUtils
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import java.util.Locale.getDefault

class UsurperCommand: CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        val player = CommandUtils.requirePlayer(sender) ?: return true

        if (args.isEmpty()) {
            player.sendMessage("§cUsage: /usurper <what|remove>")
            return true
        }

        when (args[0].lowercase(getDefault())) {
            "what" -> {
                val ghostName = UsurperCopyManager.getStolenGhostName(player)

                if (ghostName == null) {
                    player.sendMessage("§cYou haven't stolen any abilities.")
                } else {
                    player.sendMessage("§7You currently have the abilities of §b$ghostName§7.")
                    val remaining = UsurperCopyManager.getRemainingTimeSeconds(player)

                    if (remaining != null) {
                        val minutes = remaining / 60
                        val seconds = remaining % 60

                        player.sendMessage("§7Time remaining: §e${minutes}m ${seconds}s")
                    }
                }
            }

            "remove" -> {
                if (!UsurperCopyManager.hasCopiedAbilities(player)) {
                    player.sendMessage("§cYou don't have any stolen abilities to remove.")
                    return true
                }

                UsurperCopyManager.clear(player)

                player.sendMessage("§aYour stolen abilities have been removed. Your default abilities have been restored.")
            }

            else -> {
                player.sendMessage("§cUsage: /usurper <what|remove>")
            }
        }

        return true
    }
}