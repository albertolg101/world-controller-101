package com.cubancore.paper.worldController101.minigame

import com.cubancore.paper.worldController101.WorldController101
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType

object PlayerMinigameSession {

    private val key: NamespacedKey
        get() = NamespacedKey(WorldController101.instance, "previous_location")

    fun saveLocation(player: Player) {
        val loc = player.location
        val serialized = "${loc.world!!.name} ${loc.x} ${loc.y} ${loc.z} ${loc.yaw} ${loc.pitch}"
        player.persistentDataContainer.set(key, PersistentDataType.STRING, serialized)
    }

    fun popLocation(player: Player): Location? {
        val pdc = player.persistentDataContainer
        val serialized = pdc.get(key, PersistentDataType.STRING) ?: return null
        pdc.remove(key)

        val parts = serialized.split(" ")
        val world = Bukkit.getWorld(parts[0]) ?: return null
        return Location(world, parts[1].toDouble(), parts[2].toDouble(), parts[3].toDouble(), parts[4].toFloat(), parts[5].toFloat())
    }

    fun isInMinigame(player: Player): Boolean =
        MinigameWorldMeta.load(player.world.name) != null
}
