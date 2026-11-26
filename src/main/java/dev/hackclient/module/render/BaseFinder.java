package dev.hackclient.module.render;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Scans the chunks your client has loaded for the blocks YOU choose and reports clusters of them
 * (chunks with at least "Min blocks" matches) on the HUD and in chat.
 * Choose targets with the buttons (Preset / Add look / Add held / Remove look / Clear)
 * or by editing config/hackclient-basefinder.txt (one block id per line, e.g. minecraft:diamond_block).
 */
public class BaseFinder extends Module {
    private static final Path CFG = FabricLoader.getInstance().getConfigDir().resolve("hackclient-basefinder.txt");
    private static final String[] PRESETS = {"Storage", "Workstations", "Valuables", "Spawners"};

    private final NumberSetting radius   = number("Radius", 2, 32, 12, 1);       // chunks
    private final NumberSetting minCount = number("Min blocks", 1, 30, 3, 1);    // matches per chunk to count as a base
    private final NumberSetting perTick  = number("Chunks/tick", 1, 8, 2, 1);
    private final NumberSetting hudLines = number("HUD lines", 3, 12, 6, 1);

    private final Set<Block> targets = new LinkedHashSet<>();
    private int presetIndex = 0;

    private record Result(ChunkPos chunk, BlockPos center, int total, String summary) {}
    private final Map<ChunkPos, Result> results = new HashMap<>();
    private final Set<ChunkPos> notified = new HashSet<>();
    private final ArrayDeque<ChunkPos> queue = new ArrayDeque<>();

    public BaseFinder() {
        super("BaseFinder", "Finds clusters of the blocks you choose (chests, spawners, ...).", Category.VISUALS);

        button("Preset", () -> PRESETS[presetIndex], this::nextPreset);
        button("Add look", () -> "", this::addLooked);
        button("Add held", () -> "", this::addHeld);
        button("Remove look", () -> "", this::removeLooked);
        button("Clear", () -> "", () -> { targets.clear(); changed(); say("Lista de blocuri golita."); });
        button("Targets", () -> String.valueOf(targets.size()), this::printTargets);
        button("Reload", () -> "", () -> { loadFile(); say("Reincarcat din " + CFG.getFileName()); });

        if (Files.exists(CFG)) loadFile(); else { targets.addAll(preset(PRESETS[0])); targets.addAll(preset("Spawners")); saveFile(); }

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            if (!isEnabled() || mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;
            var tr = mc.textRenderer;
            int y = 16;
            ctx.drawText(tr, "BaseFinder: " + results.size() + " zone, " + targets.size() + " tipuri", 3, y, 0xFFFF3B3B, true);
            y += 10;
            for (Result r : nearest(hudLines.i())) {
                double dx = r.center().getX() - mc.player.getX(), dz = r.center().getZ() - mc.player.getZ();
                int dist = (int) Math.sqrt(dx * dx + dz * dz);
                String line = r.total() + "x " + r.summary() + "  " + r.center().getX() + " " + r.center().getY()
                        + " " + r.center().getZ() + "  (" + dist + "m " + compass(dx, dz) + ")";
                ctx.drawText(tr, line, 3, y, 0xFFE0E0E0, true);
                y += 10;
            }
        });
    }

    // ---------------- target selection ----------------
    private void nextPreset() {
        presetIndex = (presetIndex + 1) % PRESETS.length;
        targets.clear();
        targets.addAll(preset(PRESETS[presetIndex]));
        changed();
        say("Preset " + PRESETS[presetIndex] + ": " + targets.size() + " tipuri de blocuri.");
    }

    private Block lookedBlock() {
        if (mc.world != null && mc.crosshairTarget instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) {
            return mc.world.getBlockState(h.getBlockPos()).getBlock();
        }
        return null;
    }

    private void addLooked() {
        Block b = lookedBlock();
        if (b == null) { say("Uita-te la un bloc."); return; }
        targets.add(b); changed(); say("Adaugat " + name(b));
    }

    private void addHeld() {
        if (mc.player != null && mc.player.getMainHandStack().getItem() instanceof BlockItem bi) {
            targets.add(bi.getBlock()); changed(); say("Adaugat " + name(bi.getBlock()));
        } else say("Tine un bloc in mana.");
    }

    private void removeLooked() {
        Block b = lookedBlock();
        if (b == null) { say("Uita-te la un bloc."); return; }
        if (targets.remove(b)) { changed(); say("Scos " + name(b)); } else say(name(b) + " nu era in lista.");
    }

    private void printTargets() {
        if (targets.isEmpty()) { say("Lista e goala."); return; }
        StringJoiner j = new StringJoiner(", ");
        for (Block b : targets) j.add(Registries.BLOCK.getId(b).getPath());
        say(targets.size() + " tipuri: " + j);
    }

    private void changed() {
        saveFile();
        results.clear();
        queue.clear();
        notified.clear();
    }

    private static Set<Block> preset(String name) {
        Set<Block> s = new LinkedHashSet<>();
        switch (name) {
            case "Storage" -> {
                s.addAll(List.of(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.ENDER_CHEST));
                for (Block b : Registries.BLOCK) if (b instanceof ShulkerBoxBlock) s.add(b);
            }
            case "Workstations" -> {
                s.addAll(List.of(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.CRAFTING_TABLE,
                        Blocks.ENCHANTING_TABLE, Blocks.ANVIL, Blocks.BREWING_STAND, Blocks.BEACON,
                        Blocks.HOPPER, Blocks.DISPENSER, Blocks.DROPPER));
                for (Block b : Registries.BLOCK) if (b instanceof BedBlock) s.add(b);
            }
            case "Valuables" -> s.addAll(List.of(Blocks.DIAMOND_BLOCK, Blocks.NETHERITE_BLOCK, Blocks.EMERALD_BLOCK,
                    Blocks.GOLD_BLOCK, Blocks.ANCIENT_DEBRIS, Blocks.BEACON));
            case "Spawners" -> s.addAll(List.of(Blocks.SPAWNER, Blocks.TRIAL_SPAWNER, Blocks.VAULT));
        }
        return s;
    }

    // ---------------- config file ----------------
    private void loadFile() {
        targets.clear();
        try {
            for (String line : Files.readAllLines(CFG)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                Identifier id = Identifier.tryParse(line.contains(":") ? line : "minecraft:" + line);
                if (id != null && Registries.BLOCK.containsId(id)) targets.add(Registries.BLOCK.get(id));
            }
        } catch (IOException ignored) {}
        results.clear(); queue.clear(); notified.clear();
    }

    private void saveFile() {
        try {
            Files.createDirectories(CFG.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("# BaseFinder targets, one block id per line");
            for (Block b : targets) lines.add(Registries.BLOCK.getId(b).toString());
            Files.write(CFG, lines);
        } catch (IOException ignored) {}
    }

    // ---------------- scanning ----------------
    @Override
    public void onEnable() { results.clear(); queue.clear(); notified.clear(); }

    @Override
    public void onDisable() { results.clear(); queue.clear(); }

    @Override
    public void onTick() {
        if (targets.isEmpty()) return;
        if (queue.isEmpty()) refill();
        for (int i = 0; i < perTick.i() && !queue.isEmpty(); i++) scan(queue.poll());
    }

    private void refill() {
        ChunkPos pc = mc.player.getChunkPos();
        int r = radius.i();
        List<ChunkPos> list = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++)
                if (dx * dx + dz * dz <= r * r) list.add(new ChunkPos(pc.x + dx, pc.z + dz));
        list.sort(Comparator.comparingInt(c -> (c.x - pc.x) * (c.x - pc.x) + (c.z - pc.z) * (c.z - pc.z)));
        queue.addAll(list);
        results.keySet().removeIf(c -> Math.abs(c.x - pc.x) > r + 2 || Math.abs(c.z - pc.z) > r + 2);
    }

    private void scan(ChunkPos cp) {
        WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cp.x, cp.z);
        if (chunk == null) { results.remove(cp); return; }

        ChunkSection[] sections = chunk.getSectionArray();
        int bottom = chunk.getBottomY();
        List<BlockPos> found = new ArrayList<>();
        Map<Block, Integer> counts = new HashMap<>();

        for (int i = 0; i < sections.length && found.size() < 256; i++) {
            ChunkSection s = sections[i];
            if (s == null || s.isEmpty() || !s.hasAny(st -> targets.contains(st.getBlock()))) continue;
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                BlockState st = s.getBlockState(x, y, z);
                Block b = st.getBlock();
                if (!targets.contains(b)) continue;
                found.add(new BlockPos(cp.getStartX() + x, bottom + i * 16 + y, cp.getStartZ() + z));
                counts.merge(b, 1, Integer::sum);
            }
        }

        if (found.size() < minCount.i()) { results.remove(cp); return; }

        long sx = 0, sy = 0, sz = 0;
        for (BlockPos p : found) { sx += p.getX(); sy += p.getY(); sz += p.getZ(); }
        BlockPos center = new BlockPos((int) (sx / found.size()), (int) (sy / found.size()), (int) (sz / found.size()));

        StringJoiner sum = new StringJoiner(", ");
        counts.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(2)
                .forEach(e -> sum.add(name(e.getKey()) + " " + e.getValue()));

        results.put(cp, new Result(cp, center, found.size(), sum.toString()));
        if (notified.add(cp)) {
            say("Zona gasita: " + found.size() + " blocuri (" + sum + ") la " + center.getX() + " " + center.getY() + " " + center.getZ());
        }
    }

    // ---------------- helpers ----------------
    private List<Result> nearest(int n) {
        double px = mc.player.getX(), pz = mc.player.getZ();
        return results.values().stream()
                .sorted(Comparator.comparingDouble(r -> Math.pow(r.center().getX() - px, 2) + Math.pow(r.center().getZ() - pz, 2)))
                .limit(n).toList();
    }

    private static String compass(double dx, double dz) {
        String[] d = {"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
        int idx = ((int) Math.round(Math.toDegrees(Math.atan2(dz, dx)) / 45.0) + 8) % 8;
        return d[idx];
    }

    private static String name(Block b) { return b.getName().getString(); }

    private void say(String msg) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("[BaseFinder] " + msg), false);
    }
}
