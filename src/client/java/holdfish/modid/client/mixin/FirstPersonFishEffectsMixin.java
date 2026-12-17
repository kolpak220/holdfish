package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import holdfish.modid.client.render.FishEffectsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the same falling loot chips to the local first-person held fish. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonFishEffectsMixin {
    @Inject(method = "submitHandsWithItems", at = @At("TAIL"))
    private void holdfish$submitFirstPersonFishEffects(float partialTicks, PoseStack poseStack,
            SubmitNodeCollector collector, PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state, CallbackInfo callbackInfo) {
        Minecraft minecraft = Minecraft.getInstance();
        HoldFishConfig config = HoldFishConfig.get();
        if (minecraft.player == null || !config.enabled || !config.effectsEnabled
                || !config.effectFallingChips) return;

        ItemStack held = state.mainHandItem;
        if (held == null || held.isEmpty()) return;
        FishItemData fish = FishItemData.from(held);
        if (fish == null) return;

        float side = minecraft.player.getMainArm() == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.pushPose();
        // The hand renderer has restored the camera pose at this point; place the
        // particles around the normal first-person item location in view space.
        poseStack.translate(side * 0.40, -0.43, -0.68);
        poseStack.scale(0.68f, 0.68f, 0.68f);
        FishEffectsRenderer.submit(poseStack, collector, fish, config);
        poseStack.popPose();
    }
}
