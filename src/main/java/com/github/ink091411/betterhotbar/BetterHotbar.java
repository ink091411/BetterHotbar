package com.github.ink091411.betterhotbar;

import com.github.ink091411.betterhotbar.config.ClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = BetterHotbar.MOD_ID, dist = Dist.CLIENT)
public class BetterHotbar {

    public static final String MOD_ID = "betterhotbar";

    public BetterHotbar(IEventBus modEventBus, ModContainer modContainer) {
        // Register client-side config (writes to config/betterhotbar-client.toml)
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.CLIENT_SPEC);

        // Register built-in config screen so the "Config" button is clickable in the Mods menu
        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (container, parentScreen) -> new ConfigurationScreen(container, parentScreen,
                        ConfigurationScreen.ConfigurationSectionScreen::new));
    }
}
