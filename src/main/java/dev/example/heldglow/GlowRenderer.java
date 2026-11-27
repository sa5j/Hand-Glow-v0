package dev.example.heldglow;

import com.mojang.blaze3d.buffers.*;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.vertex.*;
import dev.example.heldglow.config.GlowConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;               // VERIFY: ResourceLocation -> Identifier
import org.lwjgl.system.MemoryStack;
import java.awt.Color;
import java.util.OptionalInt;

public final class GlowRenderer {
    private static TextureTarget mask;

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
        .withLocation(Identifier.fromNamespaceAndPath("heldglow", "pipeline/glow"))
        .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
        .withFragmentShader(Identifier.fromNamespaceAndPath("heldglow", "core/glow"))
        .withSampler("Mask")
        .withUniform("GlowInfo", UniformType.UNIFORM_BUFFER)
        .withBlend(BlendFunction.ADDITIVE)
        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
        .withDepthWrite(false)
        .withCull(false)
        .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
        .build();                                          // VERIFY builder method names

    static { RenderPipelines.register(PIPELINE); }         // VERIFY

    public static boolean active(boolean firstPerson) {
        GlowConfig c = GlowConfig.get();
        if (!c.enabled || c.intensity <= 0f) return false;
        if (IrisCompat.shaderPackActive()) return false;
        return switch (c.view) { case FIRST -> firstPerson; case THIRD -> !firstPerson; case BOTH -> true; };
    }

    public static void maskAndComposite(boolean copyMainDepth, Runnable submitAndFlush) {
        GlowConfig c = GlowConfig.get();
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        ensureMask(main.width, main.height);

        CommandEncoder enc = RenderSystem.getDevice().createCommandEncoder();
        enc.clearColorAndDepthTextures(mask.getColorTexture(), 0, mask.getDepthTexture(), 1.0);
        if (copyMainDepth)
            enc.copyTextureToTexture(main.getDepthTexture(), mask.getDepthTexture(), 0, 0, 0, 0, 0, main.width, main.height); // VERIFY

        GlowState.maskPass = true;
        GlowState.allowArm  = c.scope != GlowConfig.Scope.ITEMS;
        GlowState.allowItem = c.scope != GlowConfig.Scope.HAND;
        RenderSystem.outputColorTextureOverride = mask.getColorTextureView();   // VERIFY
        RenderSystem.outputDepthTextureOverride = mask.getDepthTextureView();   // VERIFY
        try { submitAndFlush.run(); }
        finally {
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            GlowState.maskPass = false;
            GlowState.restoreParts();
        }
        composite(main);
    }

    private static void composite(RenderTarget main) {
        GlowConfig c = GlowConfig.get();
        int rgb = c.rgb();
        if (c.rainbow) {
            float t = (System.nanoTime() / 1.0e9f) * c.rainbowSpeed;
            rgb = Color.HSBtoRGB(t - (float) Math.floor(t), 1f, 1f) & 0xFFFFFF;
        }
        float scale = main.height / 1080f;
        float radiusPx = Math.max(1f, c.thickness * scale);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            var data = Std140Builder.onStack(stack, 32)
                .putVec4(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, 1f)
                .putVec4(radiusPx, c.intensity, 1f / main.width, 1f / main.height)
                .get();
            try (GpuBuffer ubo = RenderSystem.getDevice().createBuffer(() -> "heldglow info", GpuBuffer.USAGE_UNIFORM, data);
                 RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                     .createRenderPass(() -> "heldglow composite", main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(PIPELINE);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("GlowInfo", ubo);
                pass.bindSampler("Mask", mask.getColorTextureView());
                var idx = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                pass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
                pass.setIndexBuffer(idx.getBuffer(6), idx.type());
                pass.drawIndexed(0, 0, 6, 1);
            }
        }
    }

    private static void ensureMask(int w, int h) {
        if (mask == null) mask = new TextureTarget("heldglow mask", w, h, true);
        else if (mask.width != w || mask.height != h) mask.resize(w, h);
    }
}
