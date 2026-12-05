package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.enums.Ghost
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent

class UsurperPassive: Listener {
    companion object {
        private const val DAMAGE_MULTIPLIER = 1.15
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onDamage(event: EntityDamageByEntityEvent) {
        val attacker = when (val damager = event.damager) {
            is Player -> damager
            is Projectile -> damager.shooter as? Player
            else -> null
        } ?: return

        val victim = event.entity as? Player ?: return

        val attackerData = PlayerManager.getPlayerData(attacker)

        if (attackerData.ghost != Ghost.USURPER) return

        val victimGhost = PlayerManager.getPlayerData(victim).ghost

        val abilityOnCooldown =
            victimGhost.ability.isOnCooldown(victim)

        val ultimateOnCooldown = victimGhost.ultimate.isOnCooldown(victim)

        if (!abilityOnCooldown && !ultimateOnCooldown) return

        event.damage *= DAMAGE_MULTIPLIER
    }
}