package dev.example.heldglow;

import net.fabricmc.loader.api.FabricLoader;

public final class IrisCompat {
    private static final boolean PRESENT = FabricLoader.getInstance().isModLoaded("iris");
    public static boolean shaderPackActive() {
        if (!PRESENT) return false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            return (boolean) api.getMethod("isShaderPackInUse").invoke(inst);
        } catch (Throwable t) { return true; }
    }
}
