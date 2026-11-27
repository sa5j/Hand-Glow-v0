package dev.example.heldglow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.example.heldglow.GlowRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;   // VERIFY package
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final Minecraft minecraft;
    @Shadow @Final private net.minecraft.client.renderer.ItemInHandRenderer itemInHandRenderer;
    @Shadow @Final private net.minecraft.client.renderer.SubmitNodeStorage submitNodeStorage;   // VERIFY

    @WrapOperation(method = "renderItemInHand",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures()V")) // VERIFY
    private void heldglow$afterHands(FeatureRenderDispatcher dispatcher, Operation<Void> original) {
        original.call(dispatcher);
        var player = minecraft.player;
        if (player == null || !minecraft.options.getCameraType().isFirstPerson()) return;
        if (!GlowRenderer.active(true)) return;
        float pt = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        int light = minecraft.getEntityRenderDispatcher().getPackedLightCoords(player, pt);     // VERIFY
        GlowRenderer.maskAndComposite(false, () -> {
            itemInHandRenderer.renderHandsWithItems(pt, new PoseStack(), submitNodeStorage, player, light); // VERIFY
            dispatcher.renderAllFeatures();
        });
    }
}
