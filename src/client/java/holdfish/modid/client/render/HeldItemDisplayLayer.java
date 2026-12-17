package holdfish.modid.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;

/**
 * Displays the player's main-hand item as a small floating 3D item above
 * their head. The render state is already extracted by vanilla, so this
 * works with the equipment data synchronized to the client for other players.
 */
public final class HeldItemDisplayLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final double MAX_DISTANCE_SQUARED = 32.0 * 32.0;
    private static final float ITEM_SCALE = 0.45F;

    public HeldItemDisplayLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector nodeCollector,
            int light,
            AvatarRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        ItemStack heldStack = state.getMainHandItemStack();

        if (heldStack.isEmpty() || state.isInvisible || state.distanceToCameraSq > MAX_DISTANCE_SQUARED) {
            return;
        }

        if (state.getMainHandItemState().isEmpty()) {
            return;
        }

        poseStack.pushPose();

        // Entity render layers use the player's model-space origin. Move the
        // item to a point just above the head and keep it small.
        poseStack.translate(0.0F, -state.boundingBoxHeight + 0.55F, 0.0F);
        poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);

        state.getMainHandItemState().submit(
                poseStack,
                nodeCollector,
                light,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor
        );

        poseStack.popPose();
    }
}
