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

/**
 * Listens for mouse scroll events and performs inventory row/column shifts
 * when the configured modifier keys are held.
 *
 * Auto-registered on NeoForge.EVENT_BUS via the @EventBusSubscriber annotation.
 */
@EventBusSubscriber(modid = BetterHotbar.MOD_ID, value = Dist.CLIENT)
public class ScrollHandler {

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        // Guard 1: Must be in-game with a player
        if (player == null) {
            return;
        }

        // Guard 2: Suppress when a container screen is open (chest, crafting table, etc.)
        if (ClientConfig.DISABLE_IN_CONTAINER.get() && mc.screen != null) {
            return;
        }

        // Guard 3: Mod must be active (modifier held in HOLD mode, or toggled on in TOGGLE mode)
        if (!HotbarOverlay.isActive()) {
            return;
        }

        // Guard 4: Must be a vertical scroll event
        double scrollDelta = event.getScrollDeltaY();
        if (scrollDelta == 0) {
            return;
        }

        // Determine direction: positive = scroll up, negative = scroll down
        boolean scrollDown = scrollDelta < 0;
        if (ClientConfig.INVERT_SCROLL.get()) {
            scrollDown = !scrollDown;
        }

        // Determine mode: column shift if Alt is held AND column mode is enabled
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

    /**
     * Cyclically shifts all 4 inventory rows by one position.
     * Delegates to {@link #shiftColumn} for each of the 9 columns.
     *
     * @param inv         player's inventory
     * @param scrollDown  true = shift down (0→1→2→3→0), false = shift up (0→3→2→1→0)
     */
    private static void shiftRows(Inventory inv, boolean scrollDown) {
        for (int col = 0; col < 9; col++) {
            shiftColumn(inv, col, scrollDown);
        }
    }

    /**
     * Cyclically shifts only the 4 items in the player's currently selected column.
     *
     * @param inv         player's inventory
     * @param col         the column index (0-8), from {@link Inventory#selected}
     * @param scrollDown  true = shift down, false = shift up
     */
    private static void shiftColumn(Inventory inv, int col, boolean scrollDown) {
        // Save all four slot references BEFORE writing — safe because we only reassign
        // slots, never mutate ItemStack contents (getItem returns direct references)
        ItemStack slot0 = inv.getItem(col);       // hotbar
        ItemStack slot1 = inv.getItem(col + 9);   // backpack row 1
        ItemStack slot2 = inv.getItem(col + 18);  // backpack row 2
        ItemStack slot3 = inv.getItem(col + 27);  // backpack row 3

        if (scrollDown) {
            // Cycle downward: 3→0, 0→1, 1→2, 2→3
            inv.setItem(col, slot3);
            inv.setItem(col + 9, slot0);
            inv.setItem(col + 18, slot1);
            inv.setItem(col + 27, slot2);
        } else {
            // Cycle upward: 1→0, 2→1, 3→2, 0→3
            inv.setItem(col, slot1);
            inv.setItem(col + 9, slot2);
            inv.setItem(col + 18, slot3);
            inv.setItem(col + 27, slot0);
        }
    }
}
