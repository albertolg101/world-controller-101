package com.cubancore.paper.worldController101.messages

data class MessageError(
    val key: MessageKey,
    val placeholders: Map<String, String> = emptyMap()
)
