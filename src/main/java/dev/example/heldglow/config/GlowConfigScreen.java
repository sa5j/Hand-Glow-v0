package dev.example.heldglow.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.awt.Color;

public final class GlowConfigScreen {
    public static Screen create(Screen parent) {
        GlowConfig d = new GlowConfig(), c = GlowConfig.get();
        return YetAnotherConfigLib.createBuilder()
            .title(Component.literal("Held Glow"))
            .save(GlowConfig::save)
            .category(ConfigCategory.createBuilder().name(Component.literal("General"))
                .option(Option.<Boolean>createBuilder().name(Component.literal("Enabled"))
                    .binding(d.enabled, () -> c.enabled, v -> c.enabled = v)
                    .controller(TickBoxControllerBuilder::create).build())
                .option(Option.<GlowConfig.Scope>createBuilder().name(Component.literal("Target Scope"))
                    .binding(d.scope, () -> c.scope, v -> c.scope = v)
                    .controller(o -> EnumControllerBuilder.create(o).enumClass(GlowConfig.Scope.class)
                        .formatValue(v -> Component.literal(v.label))).build())
                .option(Option.<GlowConfig.View>createBuilder().name(Component.literal("View Mode"))
                    .binding(d.view, () -> c.view, v -> c.view = v)
                    .controller(o -> EnumControllerBuilder.create(o).enumClass(GlowConfig.View.class)
                        .formatValue(v -> Component.literal(v.label))).build())
                .option(Option.<Color>createBuilder().name(Component.literal("Glow Color"))
                    .binding(new Color(d.rgb()), () -> new Color(c.rgb()),
                             v -> c.color = String.format("#%06X", v.getRGB() & 0xFFFFFF))
                    .controller(ColorControllerBuilder::create).build())
                .option(Option.<Boolean>createBuilder().name(Component.literal("Rainbow / Chroma"))
                    .binding(d.rainbow, () -> c.rainbow, v -> c.rainbow = v)
                    .controller(TickBoxControllerBuilder::create).build())
                .option(Option.<Float>createBuilder().name(Component.literal("Rainbow Speed"))
                    .binding(d.rainbowSpeed, () -> c.rainbowSpeed, v -> c.rainbowSpeed = v)
                    .controller(o -> FloatSliderControllerBuilder.create(o).range(0.05f, 3f).step(0.05f)
                        .formatValue(v -> Component.literal(String.format("%.2f cyc/s", v)))).build())
                .option(Option.<Float>createBuilder().name(Component.literal("Brightness / Intensity"))
                    .binding(d.intensity, () -> c.intensity, v -> c.intensity = v)
                    .controller(o -> FloatSliderControllerBuilder.create(o).range(0f, 2f).step(0.05f)
                        .formatValue(v -> Component.literal(Math.round(v * 100) + "%"))).build())
                .option(Option.<Float>createBuilder().name(Component.literal("Thickness / Spread"))
                    .binding(d.thickness, () -> c.thickness, v -> c.thickness = v)
                    .controller(o -> FloatSliderControllerBuilder.create(o).range(1f, 24f).step(0.5f)
                        .formatValue(v -> Component.literal(v + " px"))).build())
                .build())
            .build().generateScreen(parent);
    }
}
