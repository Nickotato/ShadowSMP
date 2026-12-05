package me.nickotato.shadowSMP.listeners.ghost

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.potion.PotionEffectType

class SpiritListener : Listener {
    @EventHandler
    fun onDamage(event: EntityDamageByEntityEvent) {
        val damager = event.damager

        if (damager is Player &&
            damager.hasPotionEffect(PotionEffectType.INVISIBILITY)
            ) {
            event.isCancelled = true
        }
    }
}