package dev.hackclient.module.world;

import dev.hackclient.Category;
import dev.hackclient.Module;
import dev.hackclient.NumberSetting;
import dev.hackclient.schematic.Schematic;
import dev.hackclient.schematic.SchematicLoader;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 1) Right click the module -> "File" (cycle files) -> "Load".
 * 2) Stand where you want to build and enable the module: it builds automatically, bottom-up,
 *    taking blocks from your whole inventory (they are swapped into your hotbar as needed).
 * Does nothing until a schematic is loaded. Supports .litematic, .schem and .nbt from <game dir>/schematics.
 */
public class SchematicBuilder extends Module {
    private final NumberSetting range        = number("Range", 1.0, 6.0, 4.5, 0.1);
    private final NumberSetting speed        = number("Blocks/tick", 1, 8, 2, 1);
    private final NumberSetting creativeFill = number("Creative fill", 0, 1, 0, 1); // 1 = in creative, conjure missing blocks

    private List<Path> files;
    private int fileIndex;
    private Schematic schematic;
    private BlockPos origin;
    private int tick;

    public SchematicBuilder() {
        super("SchematicBuilder", "Builds a loaded .litematic/.schem/.nbt using blocks from your inventory.", Category.WORLD);
        button("File", this::selectedName, this::nextFile);
        button("Load", () -> schematic == null ? "-" : schematic.name, this::loadSelected);
        button("Unload", () -> schematic == null ? "" : schematic.entries.size() + " blocuri", this::unload);
    }

    // ---------------- file selection / loading ----------------
    private void refresh() { files = SchematicLoader.files(); if (fileIndex >= files.size()) fileIndex = 0; }

    private String selectedName() {
        if (files == null) refresh();
        return files.isEmpty() ? "(gol)" : files.get(fileIndex).getFileName().toString();
    }

    private void nextFile() {
        refresh();
        if (files.isEmpty()) { say("Niciun fisier in " + SchematicLoader.DIR); return; }
        fileIndex = (fileIndex + 1) % files.size();
    }

    private void loadSelected() {
        refresh();
        if (files.isEmpty()) { say("Pune un fisier .litematic/.schem/.nbt in " + SchematicLoader.DIR); return; }
        Path f = files.get(fileIndex);
        try {
            schematic = SchematicLoader.load(f);
            say("Incarcat " + schematic.name + " (" + schematic.entries.size()
                    + " blocuri). Mergi unde vrei sa construiesti si activeaza modulul.");
        } catch (Exception e) {
            schematic = null;
            say("Nu am putut incarca " + f.getFileName() + ": " + e.getMessage());
        }
    }

    private void unload() {
        schematic = null;
        setEnabled(false);
        say("Schematica descarcata.");
    }

    // ---------------- building ----------------
    @Override
    public void onEnable() {
        if (schematic == null) {
            say("Incarca mai intai o schematica: click dreapta pe modul -> File -> Load.");
            setEnabled(false);
            return;
        }
        origin = mc.player.getBlockPos().offset(mc.player.getHorizontalFacing(), 2);
        tick = 0;
        say("Construiesc " + schematic.name + " (" + schematic.entries.size() + " blocuri)");
    }

    @Override
    public void onTick() {
        if (schematic == null || mc.currentScreen != null) return;

        int budget = speed.i(), built = 0;
        Set<Item> missing = new HashSet<>();
        Vec3d eye = mc.player.getEyePos();

        for (Schematic.Entry e : schematic.entries) {
            BlockPos pos = origin.add(e.pos());
            BlockState current = mc.world.getBlockState(pos);

            if (current.isOf(e.state().getBlock())) { built++; continue; }
            if (budget <= 0) continue;                                   // keep counting progress
            if (!current.isReplaceable()) continue;
            if (eye.distanceTo(Vec3d.ofCenter(pos)) > range.get()) continue;

            Item item = e.state().getBlock().asItem();
            if (item == Items.AIR) continue;

            int slot = prepareSlot(item);
            if (slot < 0) { missing.add(item); continue; }

            if (place(pos, slot)) budget--;
        }

        if (built == schematic.entries.size()) {
            say("Gata: " + schematic.name);
            setEnabled(false);
            return;
        }
        if (++tick % 20 == 0) {
            mc.player.sendMessage(Text.literal("Schematica: " + built + "/" + schematic.entries.size()
                    + (missing.isEmpty() ? "" : "  lipseste: " + missing.iterator().next().getName().getString())), true);
        }
    }

    /** Finds the item anywhere in the inventory and makes sure it is in a hotbar slot. Returns that slot or -1. */
    private int prepareSlot(Item item) {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) if (inv.getStack(i).isOf(item)) return i;

        for (int i = 9; i < 36; i++) {
            if (inv.getStack(i).isOf(item)) {
                int hot = inv.selectedSlot;
                // swap main-inventory slot i with hotbar slot "hot"
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, hot, SlotActionType.SWAP, mc.player);
                return hot;
            }
        }

        if (mc.player.isCreative() && creativeFill.i() == 1) {
            int slot = inv.selectedSlot;
            mc.interactionManager.clickCreativeStack(new ItemStack(item, 64), 36 + slot);
            return slot;
        }
        return -1;
    }

    private boolean place(BlockPos pos, int slot) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbour = pos.offset(dir);
            BlockState ns = mc.world.getBlockState(neighbour);
            if (ns.isAir() || ns.isReplaceable()) continue;

            Direction face = dir.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(neighbour).add(Vec3d.of(face.getVector()).multiply(0.5));
            mc.player.getInventory().selectedSlot = slot;
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                    new BlockHitResult(hitPos, face, neighbour, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            return true;
        }
        return false;
    }

    private void say(String msg) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("[SchematicBuilder] " + msg), false);
    }
}
