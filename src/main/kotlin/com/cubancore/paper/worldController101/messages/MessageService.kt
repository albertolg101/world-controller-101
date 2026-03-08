package com.cubancore.paper.worldController101.messages

import com.mojang.brigadier.Message
import net.kyori.adventure.audience.Audience
import org.bukkit.plugin.java.JavaPlugin
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.configuration.file.YamlConfiguration
import java.io.InputStreamReader

class MessageService(plugin: JavaPlugin) {
    private val miniMessage = MiniMessage.miniMessage()
    private val messages: YamlConfiguration

    init {
        val inputStream = plugin.getResource("lang/es_ES.yml")
            ?: error("File not found: lang/es_es.yml not found")

        messages = YamlConfiguration.loadConfiguration(InputStreamReader(inputStream))
    }

    fun send(
        audience: Audience,
        key: MessageKey,
        vararg placeholders: Pair<String, String>
    ) {
        val raw = messages.getString(key.path)
            ?: error("Message not found: $key")

        val resolvers = placeholders.map {
            Placeholder.parsed(it.first, it.second)
        }.toTypedArray<TagResolver>()

        val component = miniMessage.deserialize(raw, *resolvers)

        audience.sendMessage(component)
    }

    fun send(audience: Audience, error: MessageError) {
        send(
            audience,
            error.key,
            *error.placeholders.map { it.key to it.value }.toTypedArray()
        )
    }
}