package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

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

/**
 * Adds the held-item label during AvatarRenderer's actual name-display pass.
 * Minecraft 26.3 declares submitNameDisplay(AvatarRenderState, PoseStack,
 * SubmitNodeCollector, CameraRenderState); it does not declare submit().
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

        Vec3 attachment = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);

        poseStack.pushPose();
        submitNodeCollector.order(0).submitNameTag(
                poseStack,
                attachment,
                0,
                label,
                false,
                state.lightCoords,
                camera
        );
        poseStack.popPose();
    }
}
