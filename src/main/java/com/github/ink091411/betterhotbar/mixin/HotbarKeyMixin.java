package com.github.ink091411.betterhotbar.mixin;

import com.github.ink091411.betterhotbar.overlay.HotbarOverlay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class HotbarKeyMixin {

    @WrapOperation(
            method = "handleKeybinds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z"),
            require = 0)
    private boolean wrapHotbarKeyConsume(KeyMapping keyMapping, Operation<Boolean> original) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.options != null && HotbarOverlay.isActive()) {
            for (KeyMapping hotbarKey : mc.options.keyHotbarSlots) {
                if (hotbarKey == keyMapping) {
                    original.call(keyMapping);
                    return false;
                }
            }
        }

        return original.call(keyMapping);
    }
}
