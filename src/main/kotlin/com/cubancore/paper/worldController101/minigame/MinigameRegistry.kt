package com.cubancore.paper.worldController101.minigame

class MinigameRegistry(
    definitions: Set<MinigameDefinition>
) {
    private val byType: Map<MinigameType, MinigameDefinition> = definitions.associateBy { it.type }

    fun get(type: MinigameType): MinigameDefinition? = byType[type]
}