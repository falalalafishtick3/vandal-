# HackClient (Fabric, Minecraft 1.21.4)

## Build
    ./gradlew build        # needs JDK 21 and internet
Jar ends up in `build/libs/hackclient-1.0.0.jar` -> put in `.minecraft/mods` with Fabric Loader + Fabric API.

## Usage
- Right Shift: open ClickGUI (type to search, Enter toggles the first match)
- Left click a module: toggle | Right click: open settings (sliders + key bind) | Middle click: quick bind | Drag a header: move panel
- Bind: click the Bind row, press a key (Esc/Delete clears)
- Settings: AimAssist (Strength, Range, FOV, Max step), TriggerBot (Max delay, Chance)

## Categories
Three panels: Combat (PvP: AimAssist, TriggerBot, KillAura, AutoTotem, AutoLog, Reach), Visuals (ESP, ItemESP, Fullbright, FOVModifier, Zoom, TimeChanger, NoBob, NoWeather, Coordinates, HUD) and World (movement, building and utility). Unused categories in Category.java hide automatically while empty.
Each panel header shows the module count, enabled modules are red.

## Add a module
1. Create a class extending `Module` (name, description, `Category`).
2. Override `onEnable/onDisable/onTick`.
3. Register it in `ModuleManager`.

Use in singleplayer or on servers that allow it - most public servers ban cheats.

## SchematicBuilder (World)
Folder: `.minecraft/schematics/` (the same folder Litematica uses). Supported: `.litematic`, `.schem` (Sponge v2/v3), vanilla `.nbt`.
1. Right click SchematicBuilder in the GUI -> click **File** to cycle through the files -> click **Load**.
2. Stand where you want to build and enable the module. It does nothing until a schematic is loaded.
3. It builds bottom-up starting 2 blocks in front of you, taking blocks from your whole inventory (swapped into the hotbar as needed). The action bar shows progress and the first missing block.
4. Settings: Range, Blocks/tick, Creative fill (0/1). Unload clears the schematic.
Limits: blocks that depend on facing (stairs, doors, logs) are placed with the default orientation; no ghost preview.

## BaseFinder (Visuals)
Scans the chunks loaded on your client for the blocks you pick and lists clusters on the HUD + chat.
- Right click BaseFinder -> **Preset** cycles Storage / Workstations / Valuables / Spawners.
- **Add look** / **Add held** add the block you look at / hold. **Remove look**, **Clear**, **Targets** (prints the list), **Reload**.
- Targets are saved in `.minecraft/config/hackclient-basefinder.txt` (one block id per line, e.g. `minecraft:diamond_block`).
- Sliders: Radius (chunks), Min blocks (matches per chunk to count as a base), Chunks/tick, HUD lines.
- Only sees chunks your client has loaded (render distance). No in-world outlines, only HUD list with coordinates, distance and direction.
