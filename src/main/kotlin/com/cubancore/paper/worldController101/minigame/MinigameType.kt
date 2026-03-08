package com.cubancore.paper.worldController101.minigame

enum class MinigameType(val displayName: String) {
    ResourceRush("Resource Rush");

    companion object {
        fun fromInput(input: String): MinigameType? {
            return entries.firstOrNull { it.name.equals(input, true) }
        }
    }
}