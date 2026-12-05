package me.nickotato.shadowSMP.abilities.spirit

import me.nickotato.shadowSMP.ShadowSMP
import me.nickotato.shadowSMP.abilities.Ability
import me.nickotato.shadowSMP.abilitycontext.AbilityContext
import me.nickotato.shadowSMP.abilitycontext.PlayerAbilityContext
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import org.bukkit.scheduler.BukkitRunnable

class SpiritUltimate: Ability(90) {
    override fun execute(context: AbilityContext) {
        if (context !is PlayerAbilityContext) return

        val player = context.player

        player.addPotionEffect(
            PotionEffect(
                PotionEffectType.INVISIBILITY,
                20 * 30,
                0,
                false,
                false,
                false
            )
        )

        for (viewer in player.world.players) {
            if (viewer == player) continue

            for (slot in EquipmentSlot.entries) {
                viewer.sendEquipmentChange(
                    player,
                    slot,
                    ItemStack.empty()
                )
            }
        }

        object : BukkitRunnable() {
            var ticks = 0

            override fun run() {
                if (!player.isOnline || ticks >= 20 * 30) {
                    cancel()
                    return
                }

//                player.world.spawnParticle(
//                    Particle.GLOW,
//                    player.location.clone().add(0.0, 2.0, 0.0),
//                    3,
//                    0.2,
//                    0.3,
//                    0.2
//                )

                ticks++
            }
        }.runTaskTimer(ShadowSMP.instance, 0L, 1L)
    }
}