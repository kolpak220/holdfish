package holdfish.modid.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class HeldItemDisplayLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public HeldItemDisplayLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector nodeCollector, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        HoldFishConfig config = HoldFishConfig.get();
        ItemStack heldStack = state.getMainHandItemStack();

        if (!config.enabled || !config.showItemIcon || !config.isAnimationItem(heldStack) || state.isInvisible
                || state.distanceToCameraSq > config.maxDistance * config.maxDistance
                || state.getMainHandItemState().isEmpty()) {
            return;
        }

        HoldFishConfig.Transform transform = (config.animationMode == 1 || config.animationMode == 2)
                ? config.frontItem : config.item;
        FishItemData fish = FishItemData.from(heldStack);
        double fishScale = fish == null ? 1.0
                : fish.scaleMultiplier(config.scaleFishBySize, config.fishSizeScaleModifier);
        float finalScale = (float) (transform.scale * fishScale);

        poseStack.pushPose();
        poseStack.translate(transform.x, -state.boundingBoxHeight + transform.y, transform.z);
        poseStack.mulPose(new Matrix4f().rotation(com.mojang.math.Axis.XP.rotationDegrees((float) transform.rotationX)));
        poseStack.mulPose(new Matrix4f().rotation(com.mojang.math.Axis.YP.rotationDegrees((float) transform.rotationY)));
        poseStack.mulPose(new Matrix4f().rotation(com.mojang.math.Axis.ZP.rotationDegrees((float) transform.rotationZ)));
        poseStack.scale(finalScale, finalScale, finalScale);

        if (fish != null) FishEffectsRenderer.submit(poseStack, nodeCollector, fish, config);
        state.getMainHandItemState().submit(
                poseStack, nodeCollector, light, OverlayTexture.NO_OVERLAY, state.outlineColor
        );
        poseStack.popPose();
    }
}
