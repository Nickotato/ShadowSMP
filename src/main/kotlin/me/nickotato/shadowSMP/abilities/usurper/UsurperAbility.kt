package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.ShadowSMP
import me.nickotato.shadowSMP.abilities.Ability
import me.nickotato.shadowSMP.abilitycontext.AbilityContext
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.util.Vector
import kotlin.math.cos
import kotlin.math.sin

class UsurperAbility: Ability(120) {
    override fun execute(context: AbilityContext) {
        val caster = context.caster
        val world = context.world
        val center = context.location.clone()

        val affectedPlayers = world.players.filter {
                    it.uniqueId != caster.uniqueId
                    && it.location.distanceSquared(center) <= 100.0
        }

        affectedPlayers.forEach {
            UsurperSuppression.suppress(it, 20)
            it.sendActionBar(Component.text("§7Your abilities have been suppressed for 20 seconds!"))
        }

        world.playSound(center, Sound.ENTITY_WITHER_SHOOT, 1.5f, 0.6f)
        world.playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.2f, 0.7f)
        world.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 1.5f, 0.5f)

        object : BukkitRunnable() {
            var tick = 0

            override fun run() {
                if (tick >= 20) {
                    cancel()
                    return
                }

                particles(center, tick)
                tick++
            }
        }.runTaskTimer(ShadowSMP.instance, 0L, 1L)
    }

    private fun particles(center: Location, tick: Int) {
        val world = center.world ?: return
        val location = center.clone().add(0.0, 1.0, 0.0)

        val radius = 10.0 * (tick / 20.0)

        for (i in 0 until 72) {
            val angle = Math.toRadians(i * 5.0)

            val offset = Vector(
                cos(angle) * radius,
                0.0,
                sin(angle) * radius
            )

            val point = location.clone().add(offset)

            world.spawnParticle(
                Particle.DUST,
                point,
                2,
                0.05,
                0.05,
                0.05,
                0.0,
                Particle.DustOptions(Color.fromRGB(100, 0, 160), 2f)
            )

            world.spawnParticle(
                Particle.SOUL,
                point,
                1,
                0.05,
                0.1,
                0.05,
                0.0
            )
        }
    }
}