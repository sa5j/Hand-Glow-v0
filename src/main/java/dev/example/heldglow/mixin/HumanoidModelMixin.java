package dev.example.heldglow.mixin;

import dev.example.heldglow.GlowState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void heldglow$filter(CallbackInfo ci) {                                         // VERIFY descriptor
        if (!GlowState.maskPass) return;
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        GlowState.hide(m.head, false);  GlowState.hide(m.hat, false);  GlowState.hide(m.body, false);
        GlowState.hide(m.leftLeg, false); GlowState.hide(m.rightLeg, false);
        GlowState.hide(m.leftArm, GlowState.allowArm); GlowState.hide(m.rightArm, GlowState.allowArm);
        if (m instanceof PlayerModel pm) {
            GlowState.hide(pm.jacket, false); GlowState.hide(pm.leftPants, false); GlowState.hide(pm.rightPants, false);
            GlowState.hide(pm.leftSleeve, GlowState.allowArm); GlowState.hide(pm.rightSleeve, GlowState.allowArm);
        }
    }
}
