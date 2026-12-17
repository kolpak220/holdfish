package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Submits a separate item label during the player's name-display render pass.
 * This is intentionally done here rather than changing state.nameTag during
 * extraction, because vanilla extracts name-tag data after renderer state
 * extraction and can overwrite that field.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    private static final double MAX_LABEL_DISTANCE_SQUARED = 32.0 * 32.0;

    @Inject(method = "submitNameDisplay", at = @At("TAIL"))
    private void holdfish$submitHeldItemLabel(
            AvatarRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera,
            CallbackInfo callbackInfo
    ) {
        ItemStack heldStack = state.getMainHandItemStack();

        if (heldStack.isEmpty() || state.isInvisible || state.distanceToCameraSq > MAX_LABEL_DISTANCE_SQUARED) {
            return;
        }

        Component label = heldStack.getHoverName();
        if (heldStack.getCount() > 1) {
            label = Component.literal(label.getString() + " ×" + heldStack.getCount());
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.30F, 0.0F);

        submitNodeCollector.order(0).submitNameTag(
                poseStack,
                state.nameTagAttachment,
                0,
                label,
                !state.isDiscrete,
                state.lightCoords,
                camera
        );

        poseStack.popPose();
    }
}
