package com.cubancore.paper.worldController101.minigame

import com.cubancore.paper.worldController101.messages.MessageError
import com.cubancore.paper.worldController101.messages.MessageKey
import com.cubancore.paper.worldController101.messages.MessageService
import org.bukkit.Bukkit
import org.bukkit.World
import java.io.File

class MinigameWorldService(
    private val registry: MinigameRegistry,
    private val messageService: MessageService,
) {
    fun createOrLoadWorld(spec: MinigameWorldSpec): Result<World> {
        Bukkit.getWorld(spec.worldName)?.let {
            return Result.Success(it)
        }

        val definition = registry.get(spec.minigameType)
            ?: return Result.Failure(
                MessageError(
                    key = MessageKey.UNKNOWN_MINIGAME,
                    placeholders = mapOf("minigame" to spec.minigameType.displayName),
                )
            )

        val creator = definition.configureWorldCreator(spec.worldName)

        val world = Bukkit.createWorld(creator)
            ?: return Result.Failure(
                MessageError(
                    key = MessageKey.WORLD_CREATION_FAILED,
                    placeholders = mapOf("world" to spec.worldName)
                )
            )

        MinigameWorldMeta.save(spec.worldName, spec.minigameType)

        definition.prepareWorld(world)

        return Result.Success(world)
    }

    fun deleteWorld(worldName: String): Result<Unit> {
        val folder = File(Bukkit.getWorldContainer(), worldName)

        if (!folder.exists() || MinigameWorldMeta.load(worldName) == null) {
            return Result.Failure(
                MessageError(
                    key = MessageKey.WORLD_NOT_FOUND,
                    placeholders = mapOf("world" to worldName),
                )
            )
        }

        Bukkit.getWorld(worldName)?.let { world ->
            val fallback = Bukkit.getWorlds().first { it.name != worldName }.spawnLocation
            world.players.forEach { player ->
                val returnLocation = PlayerMinigameSession.popLocation(player) ?: fallback
                player.teleport(returnLocation)
                messageService.send(player, MessageKey.MINIGAME_WORLD_DELETED_KICKED)
            }
            Bukkit.unloadWorld(world, false)
        }

        if (!folder.deleteRecursively()) {
            return Result.Failure(
                MessageError(
                    key = MessageKey.WORLD_DELETE_FAILED,
                    placeholders = mapOf("world" to worldName),
                )
            )
        }

        return Result.Success(Unit)
    }

    sealed interface Result<out T> {
        data class Success<T>(val value: T) : Result<T>
        data class Failure(val error: MessageError) : Result<Nothing>
    }
}