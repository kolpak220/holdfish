package holdfish.modid.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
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

import java.util.ArrayList;
import java.util.List;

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

        boolean showInformationNow = config.showInfo
                && (!config.infoOnlyWhileSneaking || state.isCrouching);
        if (showInformationNow) {
            List<String> blocks = new ArrayList<>();
            FishItemData fish = FishItemData.from(heldStack);
            if (fish != null) {
                if (config.showItemName) addBlock(blocks, fish.name());
                if (fish.size() != null) addBlock(blocks, "Size: " + FishItemData.formatNumber(fish.size()) + " cm");
                if (!fish.quality().isBlank()) addBlock(blocks, "Quality: " + fish.quality());
                if (fish.price() != null) addBlock(blocks, "Price: " + FishItemData.formatNumber(fish.price()));
            } else if (config.showItemName) {
                String itemName = config.showCustomName || heldStack.get(DataComponents.CUSTOM_NAME) == null
                        ? heldStack.getHoverName().getString()
                        : heldStack.getItem().getName(heldStack).getString();
                addBlock(blocks, itemName);
            }

            if (config.showCount && heldStack.getCount() > 1) {
                addBlock(blocks, "×" + heldStack.getCount());
            }

            String componentDump = heldStack.getComponents().toString();
            if (config.showEnchantments) addFilteredComponentBlock(blocks, componentDump, "enchant");
            if (config.showDurability) addFilteredComponentBlock(blocks, componentDump, "damage", "durability");
            if (config.showAllComponents) addBlock(blocks, componentDump);
            if (config.showDebug) addBlock(blocks, "DEBUG item=" + heldStack.getItem());
            if (config.showAnchor) addBlock(blocks, "[ANCHOR]");
            if (config.showAxes) addBlock(blocks, "[X / Y / Z]");

            if (!blocks.isEmpty()) {
                // Use the same extracted name-tag attachment for local and remote players.
                // Stack upward from the base so long labels never descend through the item/floor.
                Vec3 attachment = state.nameTagAttachment != null
                        ? state.nameTagAttachment
                        : new Vec3(0.0, state.boundingBoxHeight + 0.5, 0.0);
                attachment = attachment.add(config.info.x, config.info.y, config.info.z);

                Font font = Minecraft.getInstance().font;
                int maxWidth = (int) Math.round(config.infoMaxWidth);
                double lineStep = 0.25;
                double blockGap = 0.10;
                double verticalOffset = 0.0;

                poseStack.pushPose();
                for (String block : blocks) {
                    List<String> lines = wrapText(block, font, maxWidth);
                    for (String line : lines) {
                        Vec3 lineAttachment = attachment.add(0.0, verticalOffset, 0.0);
                        submitNodeCollector.submitNameTag(
                                poseStack, lineAttachment, 0, Component.literal(line),
                                false, state.lightCoords, camera
                        );
                        verticalOffset += lineStep;
                    }
                    verticalOffset += blockGap;
                }
                poseStack.popPose();
            }
        }

        if (!config.showNickname) callbackInfo.cancel();
    }

    private static void addBlock(List<String> blocks, String value) {
        if (value != null && !value.isBlank()) blocks.add(value.trim());
    }

    private static void addFilteredComponentBlock(List<String> blocks, String componentDump, String... filters) {
        String lower = componentDump.toLowerCase(java.util.Locale.ROOT);
        for (String filter : filters) {
            int index = lower.indexOf(filter);
            if (index >= 0) {
                int start = Math.max(0, componentDump.lastIndexOf(',', index) + 1);
                int end = componentDump.indexOf(',', index);
                if (end < 0) end = componentDump.length();
                addBlock(blocks, componentDump.substring(start, end).trim());
                return;
            }
        }
    }

    private static List<String> wrapText(String text, Font font, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (String word : text.split("\\s+")) {
            if (word.isEmpty()) continue;
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (font.width(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            if (!line.isEmpty()) {
                lines.add(line.toString());
                line.setLength(0);
            }
            StringBuilder fragment = new StringBuilder();
            for (int i = 0; i < word.length(); i++) {
                char character = word.charAt(i);
                String next = fragment.toString() + character;
                if (!fragment.isEmpty() && font.width(next) > maxWidth) {
                    lines.add(fragment.toString());
                    fragment.setLength(0);
                }
                fragment.append(character);
            }
            line.append(fragment);
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}
