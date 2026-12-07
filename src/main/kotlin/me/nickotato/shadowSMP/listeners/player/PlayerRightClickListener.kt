package me.nickotato.shadowSMP.listeners.player

import me.nickotato.shadowSMP.abilities.mace.MaceAbility
import me.nickotato.shadowSMP.abilities.mace.MaceAbility2
import me.nickotato.shadowSMP.data.PlayerData
import me.nickotato.shadowSMP.enums.AbilityType
import me.nickotato.shadowSMP.enums.Charm
import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.gui.ReviveBookGui
import me.nickotato.shadowSMP.manager.GuiManager
import me.nickotato.shadowSMP.manager.PlayerManager
import me.nickotato.shadowSMP.utils.ItemUtils
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot

class PlayerRightClickListener: Listener {

    @EventHandler
    fun onPlayerRightClick(event: PlayerInteractEvent) {
        if (!event.action.isRightClick) return
        if (event.hand != EquipmentSlot.HAND) return

        val item = event.item ?: return
        val player = event.player
        val playerData = PlayerManager.getPlayerData(player)

        Charm.entries.forEach { charm ->
            if (item.isSimilar(charm.item)) {
                if (hasCharm(player, playerData)) return
                player.sendMessage("§aYou equipped ${charm.displayName}")
                PlayerManager.equipCharm(player, charm)
                consumeOne(player)
                event.isCancelled = true
                return
            }
        }

        val itemType = ItemUtils.getItemType(item)

        when (itemType) {
            "upgrader" -> {
                if (playerData.isUpgraded) {
                    player.sendMessage("§cAlready Upgraded")
                    return
                }
                PlayerManager.setUpgraded(player, true)
                player.sendMessage("§aUpgraded your ghost")
                consumeOne(player)
                event.isCancelled = true
            }
            "haunted_dice" -> {
                val oldGhost = playerData.ghost
                if (oldGhost == Ghost.USURPER) {
                    player.sendMessage("§4You cannot change your fate...")
                    return
                }
                PlayerManager.changeToRandomGhost(player)
                if (playerData.ghost != oldGhost) {
                    player.sendMessage("§aYour new ghost is §d${playerData.ghost.name}")
                    consumeOne(player)
                    event.isCancelled = true
                }
            }
            "soul" -> {
                if (playerData.souls >= 5) {
                    player.sendMessage("§cYou already have 5 souls.")
                    return
                }
                PlayerManager.changePlayerSouls(player, 1)
                player.sendMessage("§aYou now have §d${playerData.souls}§a souls")
                consumeOne(player)
                event.isCancelled = true
            }
            "revive_book" -> {
                GuiManager.open(ReviveBookGui(), player)
                event.isCancelled = true
            }
            "reliquary" -> {
                consumeOne(player)
                player.inventory.addItem(ItemUtils.getRandomCharm().item)
                player.playSound(player.location.clone(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f)
                event.isCancelled = true
            }
        }

        handleGhostItems(itemType, player)


        if (item.type == Material.MACE) {
            if (player.isSneaking) {
                MaceAbility2.activate(player, AbilityType.ITEM)
              return
            }
            MaceAbility.activate(player, AbilityType.ITEM)
            return
        }
    }

    private fun hasCharm(player: Player, playerData: PlayerData): Boolean {
        return if (playerData.charm != null) {
            player.sendMessage("§cYou already have a charm equipped.")
            true
        } else {
            false
        }
    }


    private fun consumeOne(player: Player) {
        val itemInHand = player.inventory.itemInMainHand
        if (itemInHand.amount > 1) {
            itemInHand.amount--
        } else {
            player.inventory.setItemInMainHand(null)
        }
    }

    private fun handleGhostItems(type: String?, player: Player) {
        if (type == null) return
        if (type.startsWith("ghost_")) {
            val ghostName = type.removePrefix("ghost_").uppercase()
            val ghost = runCatching {
                Ghost.valueOf(ghostName)
            }.getOrNull() ?: return

            consumeOne(player)
            PlayerManager.changeGhost(player, ghost)
            player.sendMessage("§5${ghost.name} §7is now binded to your soul...")
        }
    }
}
