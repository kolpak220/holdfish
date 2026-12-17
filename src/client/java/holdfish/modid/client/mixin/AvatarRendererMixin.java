package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "submitNameDisplay", at = @At("TAIL"))
    private void holdfish$submitHeldItemLabel(AvatarRenderState state, PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo callbackInfo) {
        HoldFishConfig config = HoldFishConfig.get();
        ItemStack heldStack = state.getMainHandItemStack();

        if (!config.enabled || heldStack.isEmpty() || state.isInvisible
                || state.distanceToCameraSq > config.maxDistance * config.maxDistance
                || (!config.showItemName && !config.showCount && !config.showNickname)) {
            return;
        }

        StringBuilder text = new StringBuilder();
        if (config.showNickname) {
            // The vanilla nameplate remains responsible for the player's nickname.
            // Avoid duplicating it here; item information can still be displayed below.
        }
        if (config.showItemName) {
            text.append(heldStack.getHoverName().getString());
        }
        if (config.showCount && heldStack.getCount() > 1) {
            if (!text.isEmpty()) text.append(" ");
            text.append("×").append(heldStack.getCount());
        }
        if (text.isEmpty()) return;

        Component label = Component.literal(text.toString());
        Vec3 attachment = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);

        poseStack.pushPose();
        submitNodeCollector.submitNameTag(poseStack, attachment, 0, label, false, state.lightCoords, camera);
        poseStack.popPose();
    }
}