package dev.example.heldglow;

import dev.example.heldglow.config.GlowConfig;
import net.fabricmc.api.ClientModInitializer;

public class HeldGlowClient implements ClientModInitializer {
    @Override public void onInitializeClient() { GlowConfig.load(); }
}
