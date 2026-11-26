package dev.hackclient.module.combat;

import dev.hackclient.Category;
import dev.hackclient.Module;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    public AutoTotem() { super("AutoTotem", "Keeps a Totem of Undying in your offhand.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.currentScreen != null) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        // Player screen handler: slots 9-35 main inventory, 36-44 hotbar
        for (int slot = 9; slot <= 44; slot++) {
            if (mc.player.playerScreenHandler.getSlot(slot).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                // button 40 = swap with offhand
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                        slot, 40, SlotActionType.SWAP, mc.player);
                return;
            }
        }
    }
}
