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
     * Submit HoldFish information only for supported vanilla fish items. Other held items
     * retain vanilla nameplates and never get fish metadata/debug labels from this mod.
     */
    @Inject(method = "submitNameDisplay", at = @At("HEAD"), cancellable = true)
    private void holdfish$submitHeldItemLabel(AvatarRenderState state, PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo callbackInfo) {
        HoldFishConfig config = HoldFishConfig.get();
        ItemStack heldStack = state.getMainHandItemStack();

        if (!config.enabled || !config.isAnimationItem(heldStack) || state.isInvisible
                || state.distanceToCameraSq > config.maxDistance * config.maxDistance) {
            return;
        }

        boolean sneaking = state.isCrouching;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && state.id == minecraft.player.getId()) {
            // Use the live local-player state; its render-state crouch flag can lag during
            // the first-person/local-player extraction path.
            sneaking = minecraft.player.isCrouching();
        }

        boolean showInformationNow = config.showInfo
                && (!config.infoOnlyWhileSneaking || sneaking);
        if (showInformationNow) {
            List<Component> blocks = new ArrayList<>();
            FishItemData fish = FishItemData.from(heldStack);
            if (fish != null) {
                if (config.showItemName) addBlock(blocks, fish.name());
                if (fish.size() != null) addBlock(blocks, Component.literal(
                        Component.translatable("holdfish.info.size", FishItemData.formatNumber(fish.size()))));
                if (!fish.quality().isBlank()) addBlock(blocks, Component.literal(Component.translatable("holdfish.info.quality", fish.quality())));
                if (fish.price() != null) addBlock(blocks, Component.literal(
                        Component.translatable("holdfish.info.price", FishItemData.formatNumber(fish.price()))));
            } else if (config.showItemName) {
                Component itemName = config.showCustomName || heldStack.get(DataComponents.CUSTOM_NAME) == null
                        ? heldStack.getHoverName()
                        : heldStack.getItem().getName(heldStack);
                addBlock(blocks, itemName);
            }

            if (config.showCount && heldStack.getCount() > 1) {
                addBlock(blocks, Component.literal("×" + heldStack.getCount()));
            }

            String componentDump = heldStack.getComponents().toString();
            if (config.showEnchantments) addFilteredComponentBlock(blocks, componentDump, "enchant");
            if (config.showDurability) addFilteredComponentBlock(blocks, componentDump, "damage", "durability");
            if (config.showAllComponents) addBlock(blocks, Component.literal(componentDump));
            if (config.showDebug) addBlock(blocks, Component.translatable("holdfish.info.debug_item", heldStack.getItem()));
            if (config.showAnchor) addBlock(blocks, Component.translatable("holdfish.info.anchor"));
            if (config.showAxes) addBlock(blocks, Component.translatable("holdfish.info.axes"));

            if (!blocks.isEmpty()) {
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
                for (Component block : blocks) {
                    // Font.splitIgnoringLanguage retains per-run styles; rebuild each visual
                    // line as a literal component only for the plain-text blocks. For the
                    // styled item name, keep the original component intact to preserve colors.
                    if (block == (fish == null ? null : fish.name())) {
                        submitNodeCollector.submitNameTag(
                                poseStack, attachment.add(0.0, verticalOffset, 0.0), 0, block,
                                true, state.lightCoords, camera
                        );
                        verticalOffset += lineStep + blockGap;
                        continue;
                    }
                    List<String> lines = wrapText(block.getString(), font, maxWidth);
                    for (String line : lines) {
                        submitNodeCollector.submitNameTag(
                                poseStack, attachment.add(0.0, verticalOffset, 0.0), 0, Component.literal(line),
                                true, state.lightCoords, camera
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

    private static void addBlock(List<Component> blocks, Component value) {
        if (value != null && !value.getString().isBlank()) blocks.add(value);
    }

    private static void addBlock(List<Component> blocks, String value) {
        if (value != null && !value.isBlank()) blocks.add(Component.literal(value.trim()));
    }

    private static void addFilteredComponentBlock(List<Component> blocks, String componentDump, String... filters) {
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
