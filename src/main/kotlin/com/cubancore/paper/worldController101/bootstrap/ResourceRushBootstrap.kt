package com.cubancore.paper.worldController101.bootstrap

import com.cubancore.paper.worldController101.command.MinigameCommandRegistrar
import io.papermc.paper.plugin.bootstrap.BootstrapContext
import io.papermc.paper.plugin.bootstrap.PluginBootstrap
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents

class ResourceRushBootstrap : PluginBootstrap {
    override fun bootstrap(ctx: BootstrapContext) {
        ctx.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { commands ->
            MinigameCommandRegistrar.register(commands.registrar())
        }
    }
}