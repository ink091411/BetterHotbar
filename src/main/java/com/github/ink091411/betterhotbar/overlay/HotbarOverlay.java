package com.github.ink091411.betterhotbar.overlay;

import com.github.ink091411.betterhotbar.BetterHotbar;
import com.github.ink091411.betterhotbar.config.ClientConfig;
import com.github.ink091411.betterhotbar.keybind.KeyBindings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Renders three backpack preview rows above the vanilla hotbar
 * when the scroll modifier key is held.
 *
 * Uses vanilla hotbar sprite textures at a uniform 80% opacity.
 * Number labels (1, 2, 3) on the left side of each row.
 * Press 1/2/3 while holding the modifier key to swap that row with the hotbar.
 */
@EventBusSubscriber(modid = BetterHotbar.MOD_ID, value = Dist.CLIENT)
public class HotbarOverlay {

    private static final ResourceLocation HOTBAR_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/hotbar");
    private static final ResourceLocation HOTBAR_SELECTION_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/hotbar_selection");
    private static final int HOTBAR_WIDTH = 182;
    private static final int HOTBAR_HEIGHT = 22;
    private static final int SELECTION_WIDTH = 24;
    private static final int SELECTION_HEIGHT = 23;

    private static final int ROW_GAP = 2;
    private static final int HUD_CLEARANCE = 14;
    private static final float OVERLAY_OPACITY = 0.80f;

    /** Current fade alpha: 0 = hidden, 1 = fully visible */
    private static float currentAlpha = 0f;
    private static long fadeStartTime = 0;

    /** In TOGGLE mode: whether the overlay is currently toggled on */
    private static boolean overlayToggled = false;

    /**
     * Whether the mod is currently active (overlay visible, scrolling enabled).
     * In HOLD mode: true while modifier key is held.
     * In TOGGLE mode: toggled on/off by pressing the modifier key.
     */
    public static boolean isActive() {
        if (ClientConfig.DISPLAY_MODE.get() == ClientConfig.DisplayMode.TOGGLE) {
            return overlayToggled;
        }
        return KeyBindings.SCROLL_MODIFIER.isDown();
    }

    // === Key input: number keys to swap rows ===

    @SubscribeEvent
    public static void onKeyPress(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (ClientConfig.DISABLE_IN_CONTAINER.get() && mc.screen != null) return;

        // Toggle overlay on/off when modifier key is pressed in TOGGLE mode
        if (ClientConfig.DISPLAY_MODE.get() == ClientConfig.DisplayMode.TOGGLE
                && event.getKey() == KeyBindings.SCROLL_MODIFIER.getKey().getValue()) {
            overlayToggled = !overlayToggled;
            fadeStartTime = System.currentTimeMillis();
            return;
        }

        // Require modifier to be active (held in HOLD mode, or overlay toggled on in TOGGLE mode)
        if (!isActive()) return;

        // Keys 1-3: swap backpack row with hotbar
        if (event.getKey() >= GLFW.GLFW_KEY_1 && event.getKey() <= GLFW.GLFW_KEY_3) {
            int backpackRow = switch (event.getKey()) {
                case GLFW.GLFW_KEY_1 -> 3; // nearest row  → label 1
                case GLFW.GLFW_KEY_2 -> 2; // middle row   → label 2
                case GLFW.GLFW_KEY_3 -> 1; // farthest row → label 3
                default -> -1;
            };

            if (KeyBindings.COLUMN_MODIFIER.isDown()) {
                // Column mode: swap only the single item in the highlighted column
                swapSingleSlot(mc.player, backpackRow, mc.player.getInventory().selected);
            } else {
                // Row mode: swap the entire row
                swapRowWithHotbar(mc.player, backpackRow);
            }
        }
    }

    /** Swaps all 9 items between the given backpack row and the hotbar (row 0). */
    private static void swapRowWithHotbar(Player player, int backpackRow) {
        Inventory inv = player.getInventory();
        int start = backpackRow * 9; // 9, 18, or 27
        for (int col = 0; col < 9; col++) {
            ItemStack hotbarStack = inv.getItem(col);
            ItemStack backpackStack = inv.getItem(start + col);
            inv.setItem(col, backpackStack);
            inv.setItem(start + col, hotbarStack);
        }
    }

    /** Swaps a single item between the given backpack row + column and the hotbar slot. */
    private static void swapSingleSlot(Player player, int backpackRow, int column) {
        Inventory inv = player.getInventory();
        int backpackSlot = backpackRow * 9 + column;
        ItemStack hotbarStack = inv.getItem(column);
        ItemStack backpackStack = inv.getItem(backpackSlot);
        inv.setItem(column, backpackStack);
        inv.setItem(backpackSlot, hotbarStack);
    }

    // === HUD rendering ===

    @SubscribeEvent
    public static void onRenderHotbarPost(RenderGuiLayerEvent.Post event) {
        if (event.getName().getPath().equals("hotbar")) {
            renderOverlay(event.getGuiGraphics());
        }
    }

    private static void renderOverlay(GuiGraphics graphics) {
        if (!ClientConfig.SHOW_OVERLAY.get()) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        long now = System.currentTimeMillis();
        boolean active = isActive();

        if (active) {
            float elapsedMs = (float) (now - fadeStartTime);
            currentAlpha = Math.min(1.0f, elapsedMs / 100f);
        } else {
            float elapsedMs = (float) (now - fadeStartTime);
            currentAlpha = Math.max(0f, 1.0f - elapsedMs / 100f);
        }

        if (currentAlpha <= 0f) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int hotbarTop = screenHeight - HOTBAR_HEIGHT;
        int startX = (screenWidth - HOTBAR_WIDTH) / 2;

        Inventory inv = player.getInventory();
        int selectedCol = inv.selected;
        boolean highlightColumn = KeyBindings.COLUMN_MODIFIER.isDown();
        Font font = mc.font;

        for (int rowIdx = 1; rowIdx <= 3; rowIdx++) {
            // Row 3 (label 1) is nearest to hotbar, Row 1 (label 3) is farthest
            int rowFromBottom = 4 - rowIdx;
            int rowY = hotbarTop - HUD_CLEARANCE
                    - rowFromBottom * (HOTBAR_HEIGHT + ROW_GAP);

            // Per-row opacity from config
            float rowOpacity = switch (rowIdx) {
                case 1 -> ClientConfig.OVERLAY_OPACITY_ROW3.get() / 100f;
                case 2 -> ClientConfig.OVERLAY_OPACITY_ROW2.get() / 100f;
                case 3 -> ClientConfig.OVERLAY_OPACITY_ROW1.get() / 100f;
                default -> OVERLAY_OPACITY;
            };
            float alpha = currentAlpha * rowOpacity;

            // Vanilla hotbar sprite as background
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
            graphics.blitSprite(HOTBAR_SPRITE, startX, rowY, HOTBAR_WIDTH, HOTBAR_HEIGHT);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableBlend();

            // Number label on the left side of each row
            // Row 3 → "1", Row 2 → "2", Row 1 → "3"
            String label = String.valueOf(4 - rowIdx);
            int labelColor = ((int) (alpha * 200) << 24) | 0xFFFFFF;
            int labelX = startX - font.width(label) - 4;
            int labelY = rowY + (HOTBAR_HEIGHT - font.lineHeight) / 2;
            graphics.drawString(font, label, labelX, labelY, labelColor, false);

            // Items in each slot
            for (int col = 0; col < 9; col++) {
                int slotIndex = rowIdx * 9 + col;
                int slotX = startX + col * 20;
                int itemX = slotX + 3;
                int itemY = rowY + 3;

                if (highlightColumn && col == selectedCol) {
                    // Use vanilla selection sprite as border frame, matching row opacity
                    RenderSystem.enableBlend();
                    RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
                    graphics.blitSprite(HOTBAR_SELECTION_SPRITE,
                            slotX - 1, rowY - 1,
                            SELECTION_WIDTH, SELECTION_HEIGHT);
                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                    RenderSystem.disableBlend();
                }

                ItemStack stack = inv.getItem(slotIndex);
                if (!stack.isEmpty()) {
                    RenderSystem.enableBlend();
                    RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
                    graphics.renderItem(stack, itemX, itemY);
                    graphics.renderItemDecorations(font, stack,
                            itemX, itemY,
                            stack.getCount() == 1 ? "" : String.valueOf(stack.getCount()));
                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                    RenderSystem.disableBlend();
                }
            }
        }

        // "0" label next to the vanilla hotbar
        float alpha = currentAlpha * OVERLAY_OPACITY;
        int label0Color = ((int) (alpha * 200) << 24) | 0xFFFFFF;
        int label0X = startX - font.width("0") - 4;
        int label0Y = hotbarTop + (HOTBAR_HEIGHT - font.lineHeight) / 2;
        graphics.drawString(font, "0", label0X, label0Y, label0Color, false);
    }
}
