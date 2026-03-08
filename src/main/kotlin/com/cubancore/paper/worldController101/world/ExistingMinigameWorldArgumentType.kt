package com.cubancore.paper.worldController101.world

import com.cubancore.paper.worldController101.minigame.MinigameWorldMeta
import com.mojang.brigadier.Message
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import io.papermc.paper.command.brigadier.argument.CustomArgumentType

object ExistingMinigameWorldArgumentType : CustomArgumentType.Converted<String, String> {

    private val WORLD_NOT_FOUND = SimpleCommandExceptionType(
        Message { "That minigame world does not exist." }
    )

    override fun getNativeType(): StringArgumentType = StringArgumentType.word()

    override fun convert(nativeType: String): String {
        val worldName = "world_$nativeType"
        if (MinigameWorldMeta.load(worldName) == null) {
            throw WORLD_NOT_FOUND.create()
        }
        return nativeType
    }
}
