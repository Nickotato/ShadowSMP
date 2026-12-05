package me.nickotato.shadowSMP.abilities.usurper

import me.nickotato.shadowSMP.abilities.Ability
import me.nickotato.shadowSMP.abilitycontext.AbilityContext
import me.nickotato.shadowSMP.manager.PlayerManager
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.entity.Player
import kotlin.text.replaceFirstChar
import kotlin.text.uppercase

class UsurperUltimate: Ability(300) {
    override fun execute(context: AbilityContext) {
        val caster = context.caster

        val target = caster.getTargetEntity(15) as? Player

        if (target == null || target.uniqueId == caster.uniqueId) {
            caster.sendMessage("§cYou must be looking at another player within 15 blocks!")
            return
        }

        val targetData = PlayerManager.getPlayerData(target)
        val ghost = targetData.ghost
        val ghostName = ghost.name
            .lowercase()
            .replaceFirstChar { it.uppercase() }


        if (caster !is Player) {
            return
        }

        UsurperCopyManager.copyAbilities(
            caster,
            ghost.ability,
            ghost.ultimate,
            ghostName,
            ghost
        )

        caster.world.playSound(
            caster.location,
            Sound.ENTITY_ILLUSIONER_CAST_SPELL,
            1.5f,
            0.7f
        )

        caster.world.playSound(
            target.location,
            Sound.ENTITY_ENDERMAN_TELEPORT,
            1.0f,
            0.6f
        )

        caster.world.spawnParticle(
            Particle.SOUL,
            target.location.clone().add(0.0, 1.0, 0.0),
            30,
            0.5,
            0.8,
            0.5,
            0.05
        )

        caster.world.spawnParticle(
            Particle.REVERSE_PORTAL,
            caster.location.clone().add(0.0, 1.0, 0.0),
            40,
            0.5,
            0.8,
            0.5,
            0.1
        )
    }
}