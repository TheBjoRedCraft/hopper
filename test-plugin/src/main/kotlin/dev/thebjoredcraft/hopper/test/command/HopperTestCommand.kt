package dev.thebjoredcraft.hopper.test.command

import com.mojang.brigadier.arguments.StringArgumentType
import dev.thebjoredcraft.hopper.HopperInstanceManager
import dev.thebjoredcraft.hopper.test.plugin
import dev.thebjoredcraft.hopper.api.type.HopperInstanceType
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.Bukkit
import org.bukkit.WorldCreator
import org.bukkit.WorldType
import java.util.UUID

object HopperTestCommand {
    fun register() = plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
        event.registrar().register(
            Commands.literal("hoppertest")
            .executes { context ->
                val name = "hopper-${UUID.randomUUID()}"

                Bukkit.getGlobalRegionScheduler().run {
                    val world = Bukkit.createWorld(WorldCreator.name(name).type(WorldType.FLAT))

                    HopperInstanceManager.getInstance().createInstance(world, HopperInstanceType.PUBLIC, true, 1, true)
                    context.source.sender.sendMessage("Created hopper instance and world $name")
                }
                1
            }.build())
    }
}