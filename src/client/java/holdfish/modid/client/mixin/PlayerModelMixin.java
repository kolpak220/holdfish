package holdfish.modid.client.mixin;

import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies simple local render-time arm poses. Vanilla setupAnim runs first every frame,
 * so the base walking/idle pose is restored automatically before our adjustments.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void holdfish$applyHoldingPose(AvatarRenderState state, CallbackInfo callbackInfo) {
        HoldFishConfig config = HoldFishConfig.get();
        if (!config.enabled || config.animationMode == 0 || state.isInvisible) return;

        ItemStack held = state.getMainHandItemStack();
        if (held.isEmpty()) return;

        switch (config.animationMode) {
            case 1 -> {
                // One-handed front hold: keep the off-hand's vanilla animation.
                rightArm.xRot = -1.15F;
                rightArm.yRot = -0.18F;
                rightArm.zRot = 0.02F;
            }
            case 2 -> {
                // Both hands meet in front of the torso.
                rightArm.xRot = -1.15F;
                rightArm.yRot = -0.16F;
                rightArm.zRot = 0.08F;
                leftArm.xRot = -1.15F;
                leftArm.yRot = 0.16F;
                leftArm.zRot = -0.08F;
            }
            case 3 -> {
                // Both arms raised above the head.
                rightArm.xRot = -2.85F;
                rightArm.yRot = -0.12F;
                rightArm.zRot = 0.12F;
                leftArm.xRot = -2.85F;
                leftArm.yRot = 0.12F;
                leftArm.zRot = -0.12F;
            }
            default -> {
                // Unknown values are ignored; config sanitization also clamps this field.
            }
        }
    }
}
