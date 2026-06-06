package com.github.ink091411.betterhotbar.keybind;

import com.github.ink091411.betterhotbar.BetterHotbar;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = BetterHotbar.MOD_ID, value = Dist.CLIENT)
public class KeyBindings {

    public static final KeyMapping SCROLL_MODIFIER = new KeyMapping(
            "key.betterhotbar.scroll_modifier",   // translation key → en_us.json
            GLFW.GLFW_KEY_LEFT_ALT,               // default key: Left Alt
            "key.categories.betterhotbar"          // category in Controls menu
    );

    public static final KeyMapping COLUMN_MODIFIER = new KeyMapping(
            "key.betterhotbar.column_modifier",
            GLFW.GLFW_KEY_LEFT_CONTROL,           // default key: Left Ctrl
            "key.categories.betterhotbar"
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(SCROLL_MODIFIER);
        event.register(COLUMN_MODIFIER);
    }
}
