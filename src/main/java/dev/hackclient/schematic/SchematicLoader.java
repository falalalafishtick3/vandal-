package dev.hackclient.schematic;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads schematics from <game dir>/schematics (the same folder Litematica uses):
 * .litematic, .schem (Sponge v2/v3) and vanilla structure .nbt.
 */
public class SchematicLoader {
    public static final Path DIR = FabricLoader.getInstance().getGameDir().resolve("schematics");

    public static List<Path> files() {
        try {
            Files.createDirectories(DIR);
            try (var s = Files.list(DIR)) {
                return s.filter(p -> {
                    String n = p.getFileName().toString().toLowerCase();
                    return n.endsWith(".litematic") || n.endsWith(".schem") || n.endsWith(".nbt");
                }).sorted().toList();
            }
        } catch (IOException e) {
            return List.of();
        }
    }

    public static Schematic load(Path file) throws IOException {
        String n = file.getFileName().toString().toLowerCase();
        List<Schematic.Entry> entries;
        if (n.endsWith(".litematic")) entries = readLitematic(file);
        else if (n.endsWith(".schem")) entries = readSponge(file);
        else entries = readStructure(file);

        if (entries.isEmpty()) throw new IOException("schematica goala");

        // shift so the minimum corner is (0,0,0), then sort bottom-up
        int mx = Integer.MAX_VALUE, my = Integer.MAX_VALUE, mz = Integer.MAX_VALUE;
        for (Schematic.Entry e : entries) {
            mx = Math.min(mx, e.pos().getX());
            my = Math.min(my, e.pos().getY());
            mz = Math.min(mz, e.pos().getZ());
        }
        BlockPos min = new BlockPos(mx, my, mz);
        List<Schematic.Entry> shifted = new ArrayList<>(entries.size());
        for (Schematic.Entry e : entries) shifted.add(new Schematic.Entry(e.pos().subtract(min), e.state()));
        shifted.sort(Comparator.<Schematic.Entry>comparingInt(e -> e.pos().getY())
                .thenComparingInt(e -> e.pos().getX())
                .thenComparingInt(e -> e.pos().getZ()));
        return new Schematic(file.getFileName().toString(), shifted);
    }

    private static boolean skip(BlockState s) { return s.isAir() || s.isOf(Blocks.STRUCTURE_VOID); }

    // ---------------- vanilla .nbt ----------------
    private static List<Schematic.Entry> readStructure(Path file) throws IOException {
        NbtCompound root = NbtIo.readCompressed(file, NbtSizeTracker.ofUnlimitedBytes());
        NbtList paletteTag = root.getList("palette", NbtElement.COMPOUND_TYPE);
        List<BlockState> palette = new ArrayList<>();
        for (int i = 0; i < paletteTag.size(); i++) {
            palette.add(NbtHelper.toBlockState(Registries.BLOCK, paletteTag.getCompound(i)));
        }
        NbtList blocks = root.getList("blocks", NbtElement.COMPOUND_TYPE);
        List<Schematic.Entry> out = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            NbtCompound b = blocks.getCompound(i);
            BlockState st = palette.get(b.getInt("state"));
            if (skip(st)) continue;
            NbtList p = b.getList("pos", NbtElement.INT_TYPE);
            out.add(new Schematic.Entry(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)), st));
        }
        return out;
    }

    // ---------------- .litematic ----------------
    private static List<Schematic.Entry> readLitematic(Path file) throws IOException {
        NbtCompound root = NbtIo.readCompressed(file, NbtSizeTracker.ofUnlimitedBytes());
        NbtCompound regions = root.getCompound("Regions");
        List<Schematic.Entry> out = new ArrayList<>();

        for (String key : regions.getKeys()) {
            NbtCompound r = regions.getCompound(key);
            NbtCompound pos = r.getCompound("Position"), size = r.getCompound("Size");
            int sx = size.getInt("x"), sy = size.getInt("y"), sz = size.getInt("z");
            int ax = Math.abs(sx), ay = Math.abs(sy), az = Math.abs(sz);
            // a negative size extends the region backwards from Position
            int ox = pos.getInt("x") + (sx < 0 ? sx + 1 : 0);
            int oy = pos.getInt("y") + (sy < 0 ? sy + 1 : 0);
            int oz = pos.getInt("z") + (sz < 0 ? sz + 1 : 0);

            NbtList paletteTag = r.getList("BlockStatePalette", NbtElement.COMPOUND_TYPE);
            List<BlockState> palette = new ArrayList<>();
            for (int i = 0; i < paletteTag.size(); i++) {
                palette.add(NbtHelper.toBlockState(Registries.BLOCK, paletteTag.getCompound(i)));
            }
            long[] data = r.getLongArray("BlockStates");
            int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(Math.max(1, palette.size() - 1)));
            long mask = (1L << bits) - 1;

            for (int y = 0; y < ay; y++) {
                for (int z = 0; z < az; z++) {
                    for (int x = 0; x < ax; x++) {
                        long idx = ((long) y * az + z) * ax + x;
                        long bitIndex = idx * bits;
                        int start = (int) (bitIndex >>> 6);
                        int off = (int) (bitIndex & 63);
                        if (start >= data.length) continue;
                        long v = data[start] >>> off;
                        if (off + bits > 64 && start + 1 < data.length) v |= data[start + 1] << (64 - off);
                        int id = (int) (v & mask);
                        if (id >= palette.size()) continue;
                        BlockState st = palette.get(id);
                        if (skip(st)) continue;
                        out.add(new Schematic.Entry(new BlockPos(ox + x, oy + y, oz + z), st));
                    }
                }
            }
        }
        return out;
    }

    // ---------------- .schem (Sponge v2 / v3) ----------------
    private static List<Schematic.Entry> readSponge(Path file) throws IOException {
        NbtCompound root = NbtIo.readCompressed(file, NbtSizeTracker.ofUnlimitedBytes());
        if (root.contains("Schematic")) root = root.getCompound("Schematic");

        int w = root.getShort("Width") & 0xFFFF, h = root.getShort("Height") & 0xFFFF, l = root.getShort("Length") & 0xFFFF;
        NbtCompound palTag;
        byte[] data;
        if (root.contains("Blocks")) {
            NbtCompound b = root.getCompound("Blocks");
            palTag = b.getCompound("Palette");
            data = b.getByteArray("Data");
        } else {
            palTag = root.getCompound("Palette");
            data = root.getByteArray("BlockData");
        }

        Map<Integer, BlockState> palette = new HashMap<>();
        for (String key : palTag.getKeys()) palette.put(palTag.getInt(key), parseState(key));

        List<Schematic.Entry> out = new ArrayList<>();
        int i = 0, idx = 0;
        while (i < data.length && idx < w * h * l) {
            int value = 0, shift = 0;
            while (true) {                                   // varint
                byte b = data[i++];
                value |= (b & 0x7F) << shift;
                if ((b & 0x80) == 0) break;
                shift += 7;
            }
            BlockState st = palette.get(value);
            if (st != null && !skip(st)) {
                int y = idx / (w * l), rem = idx % (w * l), z = rem / w, x = rem % w;
                out.add(new Schematic.Entry(new BlockPos(x, y, z), st));
            }
            idx++;
        }
        return out;
    }

    /** "minecraft:oak_stairs[facing=north,half=bottom]" -> BlockState */
    private static BlockState parseState(String s) {
        int i = s.indexOf('[');
        String name = i < 0 ? s : s.substring(0, i);
        Block block = Registries.BLOCK.get(Identifier.of(name));
        BlockState st = block.getDefaultState();
        if (i >= 0 && s.endsWith("]")) {
            for (String kv : s.substring(i + 1, s.length() - 1).split(",")) {
                String[] a = kv.split("=");
                if (a.length != 2) continue;
                Property<?> p = block.getStateManager().getProperty(a[0]);
                if (p != null) st = with(st, p, a[1]);
            }
        }
        return st;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState st, Property<T> p, String v) {
        return p.parse(v).map(x -> st.with(p, x)).orElse(st);
    }
}
