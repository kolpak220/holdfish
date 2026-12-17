package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppresses vanilla player hand-item rendering when HoldFish renders the held item overhead. */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void holdfish$hideVanillaHeldItems(PoseStack poseStack, SubmitNodeCollector collector,
            int light, ArmedEntityRenderState state, float yRot, float xRot, CallbackInfo callbackInfo) {
        if (!(state instanceof AvatarRenderState avatarState)) return;

        HoldFishConfig config = HoldFishConfig.get();
        if (config.enabled && config.showItemIcon && config.isAnimationItem(avatarState.getMainHandItemStack())) {
            callbackInfo.cancel();
        }
    }
}
