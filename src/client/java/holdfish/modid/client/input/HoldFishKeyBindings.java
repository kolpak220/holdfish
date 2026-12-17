package holdfish.modid.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import holdfish.modid.HoldFish;
import holdfish.modid.client.menu.HoldFishMenuScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Opens the HoldFish utility menu. */
public final class HoldFishKeyBindings {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(HoldFish.id("main"));
    private static final KeyMapping OPEN_MENU = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.holdfish.open_menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, CATEGORY)
    );

    private HoldFishKeyBindings() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU.consumeClick()) {
                client.gui.setScreen(new HoldFishMenuScreen(client.gui.screen()));
            }
        });
    }

    public static void exportHeldItem(Minecraft client) {
        String export = createExport(client);
        if (export == null) return;
        client.keyboardHandler.setClipboard(export);
        feedback(client, "Held item components copied to clipboard.");
    }

    public static void printHeldItem(Minecraft client) {
        String export = createExport(client);
        if (export == null) return;
        client.player.sendSystemMessage(Component.literal(export));
    }

    private static String createExport(Minecraft client) {
        if (client.player == null) return null;
        ItemStack stack = client.player.getMainHandItem();
        if (stack.isEmpty()) {
            feedback(client, "Hold an item in your main hand first.");
            return null;
        }
        DataComponentMap components = stack.getComponents();
        return "=== HoldFish item export ===\\n"
                + "Item: " + stack.getItem() + "\\n"
                + "Stack count: " + stack.getCount() + "\\n"
                + "Rarity: " + stack.getRarity() + "\\n"
                + "Max stack size: " + stack.getMaxStackSize() + "\\n"
                + "Components (" + components.size() + "):\\n"
                + components;
    }

    public static void feedback(Minecraft client, String message) {
        if (client.gui != null && client.gui.getGui() != null) {
            client.gui.hud.setOverlayMessage(Component.literal("HoldFish: " + message), true);
        }
    }
}
