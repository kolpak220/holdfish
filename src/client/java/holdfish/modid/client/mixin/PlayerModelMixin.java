package holdfish.modid.client.mixin;

import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies simple local render-time arm poses. The arm parts are declared by
 * HumanoidModel, the superclass of PlayerModel, so access them through the
 * inherited model rather than shadowing fields that PlayerModel does not declare.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void holdfish$applyHoldingPose(AvatarRenderState state, CallbackInfo callbackInfo) {
        HoldFishConfig config = HoldFishConfig.get();
        if (!config.enabled || config.animationMode == 0 || state.isInvisible) return;

        ItemStack held = state.getMainHandItemStack();
        if (!config.isAnimationItem(held)) return;

        HumanoidModel<?> model = (HumanoidModel<?>)(Object)this;

        switch (config.animationMode) {
            case 1 -> {
                // One-handed front hold: keep the off-hand's vanilla animation.
                model.rightArm.xRot = -1.15F;
                model.rightArm.yRot = -0.18F;
                model.rightArm.zRot = 0.02F;
            }
            case 2 -> {
                // Both hands meet in front of the torso.
                model.rightArm.xRot = -1.15F;
                model.rightArm.yRot = -0.16F;
                model.rightArm.zRot = 0.08F;
                model.leftArm.xRot = -1.15F;
                model.leftArm.yRot = 0.16F;
                model.leftArm.zRot = -0.08F;
            }
            case 3 -> {
                // Both arms raised above the head.
                model.rightArm.xRot = -2.85F;
                model.rightArm.yRot = -0.12F;
                model.rightArm.zRot = 0.12F;
                model.leftArm.xRot = -2.85F;
                model.leftArm.yRot = 0.12F;
                model.leftArm.zRot = -0.12F;
            }
            default -> {
                // Unknown values are ignored; config sanitization also clamps this field.
            }
        }
    }
}
