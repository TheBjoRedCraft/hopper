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

object HopperTemplateTestCommand {
    fun register() = plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
        event.registrar().register(
            Commands.literal("hoppertemplatetest").then(Commands.argument("template", StringArgumentType.word()).executes { context ->
                val templateName = context.getArgument("template", String::class.java)
                val name = "hopper-$templateName-${UUID.randomUUID()}"

                Bukkit.getGlobalRegionScheduler().run {
                    val world = Bukkit.createWorld(WorldCreator.name(name).type(WorldType.FLAT).withTemplate(templateName))

                    if(world != null) {
                        HopperInstanceManager.getInstance().createInstance(world, HopperInstanceType.PUBLIC, true, 1, true)
                        context.source.sender.sendMessage("Created hopper instance and world $name")
                    } else {
                        context.source.sender.sendMessage("Failed to create world $name from template $templateName")
                    }
                }
                1
            }).build())
    }
}