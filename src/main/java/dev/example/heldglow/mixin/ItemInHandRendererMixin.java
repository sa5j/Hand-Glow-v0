package dev.example.heldglow.mixin;

import dev.example.heldglow.GlowState;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderPlayerArm", at = @At("HEAD"), cancellable = true)               // VERIFY name
    private void heldglow$arm(CallbackInfo ci) { if (GlowState.maskPass && !GlowState.allowArm) ci.cancel(); }

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)                    // VERIFY name
    private void heldglow$item(CallbackInfo ci) { if (GlowState.maskPass && !GlowState.allowItem) ci.cancel(); }
}
