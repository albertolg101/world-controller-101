# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build (produces shadow JAR in build/libs/)
./gradlew build

# Run a local Paper server with the plugin loaded (downloads Paper automatically)
./gradlew runServer
```

There are no tests in this project.

## Architecture

This is a **Paper 1.21 plugin** written in Kotlin that manages minigame worlds. The plugin uses the Paper Brigadier command API (via `LifecycleEvents.COMMANDS`) and Adventure for chat formatting (MiniMessage).

### Minigame system

Adding a new minigame requires three steps:

1. **Add an entry to `MinigameType`** (`minigame/MinigameType.kt`) with a `displayName`.
2. **Create a `MinigameDefinition` implementation** in `minigame/impl/` — implement `configureWorldCreator` (world settings) and `prepareWorld` (post-creation setup).
3. **Register the definition** in `WorldController101.kt` inside the `MinigameRegistry(setOf(...))` constructor call.

### Messaging

- All player-facing strings live in `src/main/resources/lang/es_ES.yml`, keyed under `errors.*` or `messages.*`.
- Every key must have a corresponding entry in `MessageKey` enum (`messages/MessageKey.kt`).
- Always send messages via `MessageService.send(audience, MessageKey.*, "placeholder" to value)` — never send raw Adventure components from commands.
- MiniMessage format is used throughout. Placeholders use `<placeholder>` syntax in the YAML.

### World persistence

Each world created by the plugin stores a `minigame.yml` file inside its world folder (via `MinigameWorldMeta`). This file records which `MinigameType` owns the world and is the source of truth for `minigame list` and `minigame delete`.

### Player session

`PlayerMinigameSession` manages per-player minigame state using the **PersistentDataContainer (PDC)** — Paper's built-in NBT-backed storage that survives server restarts:

- `isInMinigame(player)` — checks if the player's current world has a `minigame.yml`.
- `saveLocation(player)` — serializes the player's current location into the PDC.
- `popLocation(player)` — reads and removes the saved location from the PDC.

### Command structure

All commands are registered under `/minigame` in `command/MinigameCommandRegistrar.kt`:

| Command | Permission | Notes |
|---|---|---|
| `minigame create <minigame> <worldName>` | `worldcontroller101.minigame.createWorld` | Prefix `world_` added automatically |
| `minigame start <minigame> <worldName>` | `worldcontroller101.minigame.start` | Player only. Blocked if already in a minigame |
| `minigame finish` | `worldcontroller101.minigame.finish` | Player only. Returns to PDC-saved location |
| `minigame list` | `worldcontroller101.minigame.list` | Groups worlds by minigame type, displays suffix only |
| `minigame delete <worldName>` | `worldcontroller101.minigame.deleteWorld` | Evacuates players before unloading and deleting |

Permissions are declared in `paper-plugin.yml` with `default: op`.

### Argument types

There are two custom `CustomArgumentType.Converted` implementations in `world/`:

- **`WorldNameArgumentType`** — used by `create`. Validates format via `WorldNameValidator.matchesFormat()` (single regex source of truth). Users type the suffix; `world_` is prepended in the command.
- **`ExistingMinigameWorldArgumentType`** — used by `start` and `delete`. Validates that `world_<input>` has a `minigame.yml` (i.e. is a plugin-managed world). Brigadier rejects invalid input before execution.

`MinigameWorldMeta.listAll()` only scans folders that start with `world_` and have a `minigame.yml`. Suggestions in `start` and `delete` strip the `world_` prefix; the prefix is re-added before use.
