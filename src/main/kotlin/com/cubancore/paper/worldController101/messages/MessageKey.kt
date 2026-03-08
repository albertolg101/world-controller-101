package com.cubancore.paper.worldController101.messages

enum class MessageKey(val path: String) {
    // Errors
    INVALID_WORLD_NAME_FORMAT("errors.invalid_world_name_format"),
    WORLD_ALREADY_LOADED("errors.world_already_loaded"),
    WORLD_ALREADY_EXISTS("errors.world_already_exists"),
    UNKNOWN_MINIGAME("errors.unknown_minigame"),
    WORLD_CREATION_FAILED("errors.world_creation_failed"),
    WORLD_NOT_FOUND("errors.world_not_found"),
    WORLD_DELETE_FAILED("errors.world_delete_failed"),
    PLAYER_ONLY("errors.player_only"),
    ALREADY_IN_MINIGAME("errors.already_in_minigame"),
    NOT_IN_MINIGAME("errors.not_in_minigame"),

    // Messages
    MINIGAME_WORLD_CREATING("messages.minigame_world_creating"),
    MINIGAME_WORLD_CREATED("messages.minigame_world_created"),
    MINIGAME_LIST_EMPTY("messages.minigame_list_empty"),
    MINIGAME_LIST_HEADER("messages.minigame_list_header"),
    MINIGAME_LIST_ENTRY("messages.minigame_list_entry"),
    WORLD_DELETED("messages.world_deleted"),
    MINIGAME_WORLD_STARTED("messages.minigame_world_started"),
    MINIGAME_WORLD_FINISHED("messages.minigame_world_finished"),
    MINIGAME_WORLD_DELETED_KICKED("messages.minigame_world_deleted_kicked"),
}