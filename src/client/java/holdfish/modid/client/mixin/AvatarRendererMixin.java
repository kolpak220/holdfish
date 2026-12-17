package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    /**
     * Submit HoldFish information before vanilla's name display. When nickname display is
     * disabled, cancel only the vanilla name display for players currently holding an item.
     */
    @Inject(method = "submitNameDisplay", at = @At("HEAD"), cancellable = true)
    private void holdfish$submitHeldItemLabel(AvatarRenderState state, PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo callbackInfo) {
        HoldFishConfig config = HoldFishConfig.get();
        ItemStack heldStack = state.getMainHandItemStack();
        boolean holdingItem = !heldStack.isEmpty();

        if (!config.enabled || !holdingItem || state.isInvisible
                || state.distanceToCameraSq > config.maxDistance * config.maxDistance) {
            return;
        }

        StringBuilder text = new StringBuilder();
        if (config.showItemName) {
            String itemName = config.showCustomName || heldStack.get(DataComponents.CUSTOM_NAME) == null
                    ? heldStack.getHoverName().getString()
                    : heldStack.getItem().getName(heldStack).getString();
            text.append(itemName);
        }
        if (config.showCount && heldStack.getCount() > 1) {
            appendLine(text, "×" + heldStack.getCount());
        }

        String componentDump = heldStack.getComponents().toString();
        if (config.showEnchantments) {
            appendFilteredComponents(text, componentDump, "enchant");
        }
        if (config.showDurability) {
            appendFilteredComponents(text, componentDump, "damage", "durability");
        }
        if (config.showAllComponents) {
            appendLine(text, componentDump);
        }

        if (config.showDebug) {
            appendLine(text, "DEBUG item=" + heldStack.getItem());
        }
        if (config.showAnchor) {
            appendLine(text, "[ANCHOR]");
        }
        if (config.showAxes) {
            appendLine(text, "[X / Y / Z]");
        }

        if (!text.isEmpty()) {
            Component label = Component.literal(text.toString());
            Vec3 attachment = state.nameTagAttachment != null
                    ? state.nameTagAttachment
                    : new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);
            attachment = attachment.add(config.info.x, config.info.y, config.info.z);

            poseStack.pushPose();
            submitNodeCollector.submitNameTag(
                    poseStack, attachment, 0, label, false, state.lightCoords, camera
            );
            poseStack.popPose();
        }

        if (!config.showNickname) {
            callbackInfo.cancel();
        }
    }

    private static void appendLine(StringBuilder target, String value) {
        if (!target.isEmpty()) target.append("\n");
        target.append(value);
    }

    private static void appendFilteredComponents(StringBuilder target, String componentDump, String... filters) {
        String lower = componentDump.toLowerCase(java.util.Locale.ROOT);
        for (String filter : filters) {
            int index = lower.indexOf(filter);
            if (index >= 0) {
                int start = Math.max(0, componentDump.lastIndexOf(',', index) + 1);
                int end = componentDump.indexOf(',', index);
                if (end < 0) end = componentDump.length();
                appendLine(target, componentDump.substring(start, end).trim());
            }
        }
    }
}
