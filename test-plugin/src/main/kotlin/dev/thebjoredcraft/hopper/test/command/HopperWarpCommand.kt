package dev.thebjoredcraft.hopper.test.command

import dev.thebjoredcraft.hopper.HopperInstanceManager
import dev.thebjoredcraft.hopper.test.plugin
import dev.thebjoredcraft.hopper.api.type.HopperInstanceType
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.Bukkit
import org.bukkit.WorldCreator
import org.bukkit.WorldType
import org.bukkit.entity.Player
import java.util.UUID

object HopperWarpCommand {
    fun register() = plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
        event.registrar().register(
            Commands.literal("hopperwarp")
            .executes { context ->
                val player = context.source.sender as? Player ?: return@executes 0
                val randomHopperInstance = HopperInstanceManager.getInstance().instances.values
                    .filter { !it.world.players.contains(player) }
                    .filter { it.isFallbackInstance }
                    .randomOrNull()
                
                if(randomHopperInstance == null) {
                    context.source.sender.sendMessage("No hopper instance found for you to warp to.")
                    return@executes 0
                }
                
                val world = randomHopperInstance.world
                
                player.teleportAsync(world.spawnLocation).thenRun { 
                    player.sendMessage("Warped to hopper instance ${randomHopperInstance.world.name}.")
                }
                1
            }
            .build())
    }
}