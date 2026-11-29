package com.github.ink091411.betterhotbar.handler;

import com.github.ink091411.betterhotbar.BetterHotbar;
import com.github.ink091411.betterhotbar.config.ClientConfig;
import com.github.ink091411.betterhotbar.keybind.KeyBindings;
import com.github.ink091411.betterhotbar.overlay.HotbarOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber(modid = BetterHotbar.MOD_ID, value = Dist.CLIENT)
public class ScrollHandler {

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {
            return;
        }

        if (ClientConfig.DISABLE_IN_CONTAINER.get() && mc.screen != null) {
            return;
        }

        if (!HotbarOverlay.isActive()) {
            return;
        }

        double scrollDelta = event.getScrollDeltaY();
        if (scrollDelta == 0) {
            return;
        }

        boolean scrollDown = scrollDelta < 0;
        if (ClientConfig.INVERT_SCROLL.get()) {
            scrollDown = !scrollDown;
        }

        boolean useColumnMode = KeyBindings.COLUMN_MODIFIER.isDown()
                && ClientConfig.ENABLE_COLUMN_MODE.get();

        Inventory inv = player.getInventory();

        if (useColumnMode) {
            shiftColumn(inv, inv.selected, scrollDown);
            event.setCanceled(true);
        } else if (ClientConfig.ENABLE_ROW_MODE.get()) {
            shiftRows(inv, scrollDown);
            event.setCanceled(true);
        }
    }

    private static void shiftRows(Inventory inv, boolean scrollDown) {
        for (int col = 0; col < 9; col++) {
            shiftColumn(inv, col, scrollDown);
        }
    }

    private static void shiftColumn(Inventory inv, int col, boolean scrollDown) {
        ItemStack slot0 = inv.getItem(col);
        ItemStack slot1 = inv.getItem(col + 9);
        ItemStack slot2 = inv.getItem(col + 18);
        ItemStack slot3 = inv.getItem(col + 27);

        if (scrollDown) {
            inv.setItem(col, slot3);
            inv.setItem(col + 9, slot0);
            inv.setItem(col + 18, slot1);
            inv.setItem(col + 27, slot2);
        } else {
            inv.setItem(col, slot1);
            inv.setItem(col + 9, slot2);
            inv.setItem(col + 18, slot3);
            inv.setItem(col + 27, slot0);
        }
    }
}
