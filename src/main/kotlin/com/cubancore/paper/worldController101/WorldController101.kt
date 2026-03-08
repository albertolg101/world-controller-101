package com.cubancore.paper.worldController101

import com.cubancore.paper.worldController101.command.MinigameCommandRegistrar
import com.cubancore.paper.worldController101.messages.MessageService
import com.cubancore.paper.worldController101.minigame.MinigameRegistry
import com.cubancore.paper.worldController101.minigame.MinigameWorldService
import com.cubancore.paper.worldController101.minigame.impl.ResourceRushMinigameDefinition
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin

class WorldController101 : JavaPlugin() {

    lateinit var messageService: MessageService
        private set

    lateinit var minigameWorldService: MinigameWorldService
        private set

    override fun onEnable() {
        instance = this

        messageService = MessageService(this)

        val registry = MinigameRegistry(
            setOf(
                ResourceRushMinigameDefinition()
            )
        )

        minigameWorldService = MinigameWorldService(registry, messageService)

        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            MinigameCommandRegistrar.register(event.registrar())
        }
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }

    companion object {
        lateinit var instance: WorldController101
            private set
    }
}
