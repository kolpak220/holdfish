package holdfish.modid.client.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the held item's display name to the player's vanilla nameplate.
 * Keeping this in the render-state extraction phase makes the label update
 * naturally as the synchronized main-hand stack changes.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    private static final double MAX_LABEL_DISTANCE_SQUARED = 32.0 * 32.0;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void holdfish$addHeldItemLabel(
            Avatar entity,
            AvatarRenderState state,
            float partialTicks,
            CallbackInfo callbackInfo
    ) {
        ItemStack heldStack = state.getMainHandItemStack();

        if (heldStack.isEmpty() || state.isInvisible || state.distanceToCameraSq > MAX_LABEL_DISTANCE_SQUARED) {
            return;
        }

        String itemLabel = heldStack.getHoverName().getString();
        if (heldStack.getCount() > 1) {
            itemLabel += " ×" + heldStack.getCount();
        }

        // The item name becomes the primary line; the player's name remains
        // visible underneath it using vanilla's secondary nameplate line.
        state.nameTag = Component.literal(itemLabel);
        state.scoreText = entity.getName();
    }
}
