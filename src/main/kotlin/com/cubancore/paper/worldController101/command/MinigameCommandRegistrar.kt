package com.cubancore.paper.worldController101.command

import com.cubancore.paper.worldController101.WorldController101
import com.cubancore.paper.worldController101.messages.MessageKey
import com.cubancore.paper.worldController101.minigame.MinigameType
import com.cubancore.paper.worldController101.minigame.MinigameWorldMeta
import com.cubancore.paper.worldController101.minigame.MinigameWorldService
import com.cubancore.paper.worldController101.minigame.MinigameWorldSpec
import com.cubancore.paper.worldController101.minigame.PlayerMinigameSession
import com.cubancore.paper.worldController101.world.ExistingMinigameWorldArgumentType
import com.cubancore.paper.worldController101.world.WorldNameArgumentType
import com.cubancore.paper.worldController101.world.WorldNameValidator
import com.mojang.brigadier.arguments.StringArgumentType
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object MinigameCommandRegistrar {

    fun register(commands: Commands) {
        val command = Commands.literal("minigame")
            .then(
                Commands.literal("create")
                    .requires { source: CommandSourceStack ->
                        source.sender.hasPermission("worldcontroller101.minigame.createWorld")
                    }
                    .then(
                        Commands.argument("minigame", StringArgumentType.word())
                            .suggests { _, builder ->
                                MinigameType.entries.forEach { builder.suggest(it.name.lowercase()) }
                                builder.buildFuture()
                            }
                            .then(
                                Commands.argument("worldName", WorldNameArgumentType)
                                    .executes { ctx ->
                                        val sender = ctx.source.sender
                                        val minigameInput = StringArgumentType.getString(ctx, "minigame")
                                        val worldName = "world_${StringArgumentType.getString(ctx, "worldName")}"

                                        executeCreateMinigame(sender, minigameInput, worldName)
                                    }
                            )
                    )
            )
            .then(
                Commands.literal("finish")
                    .requires { source: CommandSourceStack ->
                        source.sender.hasPermission("worldcontroller101.minigame.finish")
                    }
                    .executes { ctx ->
                        executeFinishMinigame(ctx.source.sender)
                    }
            )
            .then(
                Commands.literal("list")
                    .requires { source: CommandSourceStack ->
                        source.sender.hasPermission("worldcontroller101.minigame.list")
                    }
                    .executes { ctx ->
                        executeListWorlds(ctx.source.sender)
                    }
            )
            .then(
                Commands.literal("start")
                    .requires { source: CommandSourceStack ->
                        source.sender.hasPermission("worldcontroller101.minigame.start")
                    }
                    .then(
                        Commands.argument("minigame", StringArgumentType.word())
                            .suggests { _, builder ->
                                MinigameType.entries.forEach { builder.suggest(it.name.lowercase()) }
                                builder.buildFuture()
                            }
                            .then(
                                Commands.argument("worldName", ExistingMinigameWorldArgumentType)
                                    .suggests { ctx, builder ->
                                        val minigameInput = StringArgumentType.getString(ctx, "minigame")
                                        val type = MinigameType.fromInput(minigameInput)
                                        if (type != null) {
                                            MinigameWorldMeta.listAll()[type]
                                                ?.forEach { builder.suggest(it.removePrefix("world_")) }
                                        }
                                        builder.buildFuture()
                                    }
                                    .executes { ctx ->
                                        val sender = ctx.source.sender
                                        val minigameInput = StringArgumentType.getString(ctx, "minigame")
                                        val worldName = "world_${StringArgumentType.getString(ctx, "worldName")}"
                                        executeStartMinigame(sender, minigameInput, worldName)
                                    }
                            )
                    )
            )
            .then(
                Commands.literal("delete")
                    .requires { source: CommandSourceStack ->
                        source.sender.hasPermission("worldcontroller101.minigame.deleteWorld")
                    }
                    .then(
                        Commands.argument("worldName", ExistingMinigameWorldArgumentType)
                            .suggests { _, builder ->
                                MinigameWorldMeta.listAll().values.flatten()
                                    .forEach { builder.suggest(it.removePrefix("world_")) }
                                builder.buildFuture()
                            }
                            .executes { ctx ->
                                val sender = ctx.source.sender
                                val worldName = "world_${StringArgumentType.getString(ctx, "worldName")}"
                                executeDeleteWorld(sender, worldName)
                            }
                    )
            )
            .build()

        commands.register(command)
    }

    private fun executeListWorlds(sender: CommandSender): Int {
        val messageService = WorldController101.instance.messageService
        val worlds = MinigameWorldMeta.listAll()

        if (worlds.isEmpty()) {
            messageService.send(sender, MessageKey.MINIGAME_LIST_EMPTY)
            return 1
        }

        worlds.forEach { (type, names) ->
            messageService.send(sender, MessageKey.MINIGAME_LIST_HEADER, "minigame" to type.displayName)
            names.forEach { name ->
                messageService.send(sender, MessageKey.MINIGAME_LIST_ENTRY, "world" to name.removePrefix("world_"))
            }
        }

        return 1
    }

    private fun executeStartMinigame(sender: CommandSender, minigameInput: String, worldName: String): Int {
        val plugin = WorldController101.instance
        val messageService = plugin.messageService

        val player = sender as? Player ?: run {
            messageService.send(sender, MessageKey.PLAYER_ONLY)
            return 0
        }

        if (PlayerMinigameSession.isInMinigame(player)) {
            messageService.send(sender, MessageKey.ALREADY_IN_MINIGAME)
            return 0
        }

        val type = MinigameType.fromInput(minigameInput) ?: run {
            messageService.send(sender, MessageKey.UNKNOWN_MINIGAME, "minigame" to minigameInput)
            return 0
        }

        return when (
            val result = plugin.minigameWorldService.createOrLoadWorld(
                MinigameWorldSpec(minigameType = type, worldName = worldName)
            )
        ) {
            is MinigameWorldService.Result.Success -> {
                PlayerMinigameSession.saveLocation(player)
                player.teleport(result.value.spawnLocation)
                messageService.send(
                    sender,
                    MessageKey.MINIGAME_WORLD_STARTED,
                    "world" to worldName,
                    "minigame" to type.displayName,
                )
                1
            }
            is MinigameWorldService.Result.Failure -> {
                messageService.send(sender, result.error)
                0
            }
        }
    }

    private fun executeFinishMinigame(sender: CommandSender): Int {
        val plugin = WorldController101.instance
        val messageService = plugin.messageService

        val player = sender as? Player ?: run {
            messageService.send(sender, MessageKey.PLAYER_ONLY)
            return 0
        }

        if (!PlayerMinigameSession.isInMinigame(player)) {
            messageService.send(sender, MessageKey.NOT_IN_MINIGAME)
            return 0
        }

        val returnLocation = PlayerMinigameSession.popLocation(player)
            ?: player.server.worlds.first().spawnLocation

        player.teleport(returnLocation)
        messageService.send(sender, MessageKey.MINIGAME_WORLD_FINISHED)
        return 1
    }

    private fun executeDeleteWorld(sender: CommandSender, worldName: String): Int {
        val plugin = WorldController101.instance
        val messageService = plugin.messageService

        return when (val result = plugin.minigameWorldService.deleteWorld(worldName)) {
            is MinigameWorldService.Result.Success -> {
                messageService.send(sender, MessageKey.WORLD_DELETED, "world" to worldName)
                1
            }
            is MinigameWorldService.Result.Failure -> {
                messageService.send(sender, result.error)
                0
            }
        }
    }

    private fun executeCreateMinigame(
        sender: CommandSender,
        minigameInput: String,
        worldName: String,
    ): Int {
        val plugin = WorldController101.instance
        val messageService = plugin.messageService

        val type = MinigameType.fromInput(minigameInput)
        if (type == null) {
            messageService.send(
                sender,
                MessageKey.UNKNOWN_MINIGAME,
                "minigame" to minigameInput
            )
            return 0
        }

        when (val validation = WorldNameValidator.validate(worldName)) {
            is WorldNameValidator.ValidationResult.Invalid -> {
                messageService.send(sender, validation.error)
                return 0
            }
            WorldNameValidator.ValidationResult.Valid -> Unit
        }

        messageService.send(
            sender,
            MessageKey.MINIGAME_WORLD_CREATING,
            "world" to worldName,
            "minigame" to type.displayName,
        )

        return when (
            val result = plugin.minigameWorldService.createOrLoadWorld(
                MinigameWorldSpec(
                    minigameType = type,
                    worldName = worldName,
                )
            )
        ) {
            is MinigameWorldService.Result.Success -> {
                messageService.send(
                    sender,
                    MessageKey.MINIGAME_WORLD_CREATED,
                    "world" to result.value.name,
                    "minigame" to type.displayName,
                )
                1
            }
            is MinigameWorldService.Result.Failure -> {
                messageService.send(sender, result.error)
                0
            }
        }
    }
}