package com.github.ink091411.betterhotbar.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {

    public enum DisplayMode {
        HOLD,
        TOGGLE
    }

    // === General ===
    public static ModConfigSpec.BooleanValue INVERT_SCROLL;
    public static ModConfigSpec.BooleanValue ENABLE_ROW_MODE;
    public static ModConfigSpec.BooleanValue ENABLE_COLUMN_MODE;
    public static ModConfigSpec.BooleanValue DISABLE_IN_CONTAINER;

    // === Overlay ===
    public static ModConfigSpec.EnumValue<DisplayMode> DISPLAY_MODE;
    public static ModConfigSpec.BooleanValue SHOW_OVERLAY;
    public static ModConfigSpec.IntValue OVERLAY_OPACITY_ROW1;
    public static ModConfigSpec.IntValue OVERLAY_OPACITY_ROW2;
    public static ModConfigSpec.IntValue OVERLAY_OPACITY_ROW3;

    public static final ModConfigSpec CLIENT_SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.translation("betterhotbar.section.general");
        builder.push("general");
        INVERT_SCROLL = builder
                .comment("If true, scrolling up moves items down and vice versa")
                .translation("betterhotbar.general.invertScroll")
                .define("invertScroll", false);
        ENABLE_ROW_MODE = builder
                .comment("If true, Alt + scroll shifts entire rows")
                .translation("betterhotbar.general.enableRowMode")
                .define("enableRowMode", true);
        ENABLE_COLUMN_MODE = builder
                .comment("If true, Alt + Ctrl + scroll shifts items in the selected column only")
                .translation("betterhotbar.general.enableColumnMode")
                .define("enableColumnMode", true);
        DISABLE_IN_CONTAINER = builder
                .comment("If true, the mod does nothing when a container UI (chest, etc.) is open")
                .translation("betterhotbar.general.disableInContainer")
                .define("disableInContainer", true);
        builder.pop();

        builder.translation("betterhotbar.section.overlay");
        builder.push("overlay");
        DISPLAY_MODE = builder
                .comment("How the overlay is shown: HOLD = show while modifier key is held, TOGGLE = press modifier key to toggle on/off")
                .translation("betterhotbar.overlay.displayMode")
                .defineEnum("displayMode", DisplayMode.HOLD);
        SHOW_OVERLAY = builder
                .comment("If true, shows backpack preview rows above the hotbar")
                .translation("betterhotbar.overlay.showOverlay")
                .define("showOverlay", true);
        OVERLAY_OPACITY_ROW1 = builder
                .comment("Opacity percentage for the nearest preview row (label 1). 80 = 80% of vanilla hotbar.")
                .translation("betterhotbar.overlay.opacityRow1")
                .defineInRange("opacityRow1", 80, 0, 100);
        OVERLAY_OPACITY_ROW2 = builder
                .comment("Opacity percentage for the middle preview row (label 2). 80 = 80% of vanilla hotbar.")
                .translation("betterhotbar.overlay.opacityRow2")
                .defineInRange("opacityRow2", 80, 0, 100);
        OVERLAY_OPACITY_ROW3 = builder
                .comment("Opacity percentage for the farthest preview row (label 3). 80 = 80% of vanilla hotbar.")
                .translation("betterhotbar.overlay.opacityRow3")
                .defineInRange("opacityRow3", 80, 0, 100);
        builder.pop();

        CLIENT_SPEC = builder.build();
    }
}
