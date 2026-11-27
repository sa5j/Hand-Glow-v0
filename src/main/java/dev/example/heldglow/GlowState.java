package dev.example.heldglow;

import net.minecraft.client.model.geom.ModelPart;
import java.util.IdentityHashMap;
import java.util.Map;

public final class GlowState {
    public static boolean maskPass, allowArm, allowItem;
    private static final Map<ModelPart, Boolean> SAVED = new IdentityHashMap<>();

    public static void hide(ModelPart p, boolean visible) {
        SAVED.putIfAbsent(p, p.visible);
        p.visible = visible;
    }
    public static void restoreParts() {
        SAVED.forEach((p, v) -> p.visible = v);
        SAVED.clear();
    }
}
