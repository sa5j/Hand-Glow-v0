package dev.example.heldglow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.example.heldglow.GlowRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private net.minecraft.client.renderer.SubmitNodeStorage submitNodeStorage;   // VERIFY

    @WrapOperation(method = "renderLevel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures()V")) // VERIFY
    private void heldglow$afterEntities(FeatureRenderDispatcher dispatcher, Operation<Void> original) {
        original.call(dispatcher);
        var player = minecraft.player;
        if (player == null || minecraft.options.getCameraType().isFirstPerson()) return;
        if (!GlowRenderer.active(false)) return;

        var erd = minecraft.getEntityRenderDispatcher();
        float pt = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var cam = minecraft.gameRenderer.getMainCamera();
        var cp = cam.position();                                                            // VERIFY
        GlowRenderer.maskAndComposite(true, () -> {
            var state = erd.extractEntity(player, pt);                                      // VERIFY
            state.shadowPieces.clear();
            state.nameTag = null;
            erd.submit(state, cam, state.x - cp.x, state.y - cp.y, state.z - cp.z,
                       new PoseStack(), submitNodeStorage);                                 // VERIFY
            dispatcher.renderAllFeatures();
        });
    }
}
