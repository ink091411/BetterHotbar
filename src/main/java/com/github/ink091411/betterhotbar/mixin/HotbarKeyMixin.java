package com.github.ink091411.betterhotbar.mixin;

import com.github.ink091411.betterhotbar.overlay.HotbarOverlay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prevents vanilla number-key hotbar switching (1-9) when the
 * BetterHotbar scroll modifier key is held.
 */
@Mixin(Minecraft.class)
public abstract class HotbarKeyMixin {

    @WrapOperation(
            method = "handleKeybinds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z"),
            require = 0)
    private boolean wrapHotbarKeyConsume(KeyMapping keyMapping, Operation<Boolean> original) {
        Minecraft mc = Minecraft.getInstance();

        // If our mod is active, block vanilla hotbar slot switching
        if (mc.options != null && HotbarOverlay.isActive()) {
            for (KeyMapping hotbarKey : mc.options.keyHotbarSlots) {
                if (hotbarKey == keyMapping) {
                    original.call(keyMapping); // consume the click so it doesn't repeat
                    return false;              // but prevent vanilla from switching slots
                }
            }
        }

        return original.call(keyMapping);
    }
}
