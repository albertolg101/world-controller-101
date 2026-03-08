package com.cubancore.paper.worldController101.minigame

import org.bukkit.World
import org.bukkit.WorldCreator

interface MinigameDefinition {
    val type: MinigameType

    fun configureWorldCreator(worldName: String): WorldCreator

    fun prepareWorld(world: World)
}