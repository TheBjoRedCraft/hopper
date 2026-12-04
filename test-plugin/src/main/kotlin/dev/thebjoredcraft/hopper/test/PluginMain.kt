package dev.thebjoredcraft.hopper.test

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.thebjoredcraft.hopper.test.command.HopperTemplateTestCommand
import dev.thebjoredcraft.hopper.test.command.HopperTestCommand
import dev.thebjoredcraft.hopper.test.command.HopperWarpCommand
import org.bukkit.plugin.java.JavaPlugin

val plugin get() = JavaPlugin.getPlugin(PluginMain::class.java)

class PluginMain : SuspendingJavaPlugin() {
    override suspend fun onEnableAsync() {
        HopperTestCommand.register()
        HopperWarpCommand.register()
        HopperTemplateTestCommand.register()
    }
}