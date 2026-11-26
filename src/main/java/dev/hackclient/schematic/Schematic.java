package dev.hackclient.schematic;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** A loaded structure: block states at positions relative to the origin, sorted bottom-up. */
public class Schematic {
    public record Entry(BlockPos pos, BlockState state) {}

    public final String name;
    public final List<Entry> entries;

    public Schematic(String name, List<Entry> entries) {
        this.name = name;
        this.entries = entries;
    }
}
