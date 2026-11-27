package dev.example.heldglow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.example.heldglow.GlowState;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    // VERIFY: copy the exact RenderLayer#submit descriptor from the 26.2 jar.
    @WrapOperation(method = "submit",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V"))
    private void heldglow$layers(RenderLayer<?, ?> layer, com.mojang.blaze3d.vertex.PoseStack ps,
            net.minecraft.client.renderer.SubmitNodeCollector c, int light,
            net.minecraft.client.renderer.entity.state.EntityRenderState s, float yaw, float pitch,
            Operation<Void> original) {
        if (GlowState.maskPass && !(layer instanceof ItemInHandLayer && GlowState.allowItem)) return;
        original.call(layer, ps, c, light, s, yaw, pitch);
    }
}
