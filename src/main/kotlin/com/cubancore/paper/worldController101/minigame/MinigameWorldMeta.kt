package com.cubancore.paper.worldController101.minigame

import org.bukkit.Bukkit
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

object MinigameWorldMeta {

    private const val FILE_NAME = "minigame.yml"
    private const val KEY_TYPE = "type"

    fun save(worldName: String, type: MinigameType) {
        val file = file(worldName)
        val config = YamlConfiguration()
        config.set(KEY_TYPE, type.name)
        config.save(file)
    }

    fun load(worldName: String): MinigameType? {
        val file = file(worldName)
        if (!file.exists()) return null
        val config = YamlConfiguration.loadConfiguration(file)
        val raw = config.getString(KEY_TYPE) ?: return null
        return runCatching { MinigameType.valueOf(raw) }.getOrNull()
    }

    fun listAll(): Map<MinigameType, List<String>> {
        val result = mutableMapOf<MinigameType, MutableList<String>>()
        Bukkit.getWorldContainer().listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("world_") }
            ?.forEach { folder ->
                val type = load(folder.name) ?: return@forEach
                result.getOrPut(type) { mutableListOf() }.add(folder.name)
            }
        return result
    }

    private fun file(worldName: String) =
        File(Bukkit.getWorldContainer(), "$worldName/$FILE_NAME")
}
