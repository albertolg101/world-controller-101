package com.cubancore.paper.worldController101.minigame.impl

import com.cubancore.paper.worldController101.minigame.MinigameDefinition
import com.cubancore.paper.worldController101.minigame.MinigameType
import org.bukkit.World
import org.bukkit.WorldCreator

class ResourceRushMinigameDefinition : MinigameDefinition {
    override val type: MinigameType = MinigameType.ResourceRush

    override fun configureWorldCreator(worldName: String): WorldCreator {
        return WorldCreator(worldName)
            .environment(World.Environment.NORMAL)
            .generateStructures(true)
    }

    override fun prepareWorld(world: World) {

    }
}