package com.cubancore.paper.worldController101.world

import com.mojang.brigadier.Message
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import io.papermc.paper.command.brigadier.argument.CustomArgumentType

object WorldNameArgumentType : CustomArgumentType.Converted<String, String> {

    private val INVALID_FORMAT = SimpleCommandExceptionType(
        Message { "World name can only contain a-z, 0-9, _ or - (max 26 characters)." }
    )

    override fun getNativeType(): StringArgumentType = StringArgumentType.word()

    override fun convert(nativeType: String): String {
        if (!WorldNameValidator.matchesFormat(nativeType)) {
            throw INVALID_FORMAT.create()
        }
        return nativeType
    }
}
