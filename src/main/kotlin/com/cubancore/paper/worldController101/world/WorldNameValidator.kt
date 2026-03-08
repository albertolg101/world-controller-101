package com.cubancore.paper.worldController101.world

import com.cubancore.paper.worldController101.messages.MessageError
import com.cubancore.paper.worldController101.messages.MessageKey
import org.bukkit.Bukkit
import java.io.File

object WorldNameValidator {
    private val regex = Regex("^[a-z0-9_-]{1,26}$")

    fun matchesFormat(name: String): Boolean = regex.matches(name)

    fun validate(name: String): ValidationResult {
        if (!matchesFormat(name)) {
            return ValidationResult.Invalid(
                MessageError(MessageKey.INVALID_WORLD_NAME_FORMAT)
            )
        }

        if (Bukkit.getWorld(name) != null) {
            return ValidationResult.Invalid(
                MessageError(
                    key = MessageKey.WORLD_ALREADY_LOADED,
                    placeholders = mapOf("world" to name),
                )
            )
        }

        val worldFolder = File(Bukkit.getWorldContainer(), name)
        if (worldFolder.exists()) {
            return ValidationResult.Invalid(
                MessageError(
                    key = MessageKey.WORLD_ALREADY_EXISTS,
                    placeholders = mapOf("world" to name),
                )
            )
        }

        return ValidationResult.Valid
    }

    sealed interface ValidationResult {
        data object Valid: ValidationResult
        data class Invalid(val error: MessageError) : ValidationResult
    }
}