package holdfish.modid.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import holdfish.modid.HoldFish;
import holdfish.modid.client.config.HoldFishConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Client shortcuts for inspecting the item currently held in the main hand. */
public final class HoldFishKeyBindings {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(HoldFish.id("main"));

    private static final KeyMapping COPY_COMPONENTS = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.holdfish.copy_components",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_K,
                    CATEGORY
            )
    );

    private static final KeyMapping PRINT_COMPONENTS = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.holdfish.print_components",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_J,
                    CATEGORY
            )
    );

    private static final KeyMapping EXPORT_CONFIG = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.holdfish.export_config", InputConstants.Type.KEYBOARD, InputConstants.KEY_F8, CATEGORY)
    );

    private static final KeyMapping IMPORT_CONFIG = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.holdfish.import_config", InputConstants.Type.KEYBOARD, InputConstants.KEY_F9, CATEGORY)
    );

    private HoldFishKeyBindings() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (COPY_COMPONENTS.consumeClick()) {
                exportToClipboard(client);
            }
            while (PRINT_COMPONENTS.consumeClick()) {
                printToChat(client);
            }
            while (EXPORT_CONFIG.consumeClick()) {
                boolean success = HoldFishConfig.exportAll();
                client.gui.hud.setOverlayMessage(Component.literal(success
                        ? "HoldFish: full config exported to config/holdfish-export.json (F9 imports it)."
                        : "HoldFish: config export failed; check the log."), true);
            }
            while (IMPORT_CONFIG.consumeClick()) {
                boolean success = HoldFishConfig.importAll();
                client.gui.hud.setOverlayMessage(Component.literal(success
                        ? "HoldFish: full config imported and applied."
                        : "HoldFish: import failed; place a valid holdfish-export.json in config/."), true);
            }
        });
    }

    private static void exportToClipboard(Minecraft client) {
        String export = createExport(client);
        if (export == null) return;

        client.keyboardHandler.setClipboard(export);
        client.gui.hud.setOverlayMessage(
                Component.literal("HoldFish: item components copied to clipboard."),
                true
        );
    }

    private static void printToChat(Minecraft client) {
        String export = createExport(client);
        if (export == null) return;

        // This is a local system message; it is not sent to the server or other players.
        client.player.sendSystemMessage(Component.literal(export));
    }

    private static String createExport(Minecraft client) {
        if (client.player == null) return null;

        ItemStack stack = client.player.getMainHandItem();
        if (stack.isEmpty()) {
            client.gui.hud.setOverlayMessage(
                    Component.literal("HoldFish: hold an item in your main hand first."),
                    true
            );
            return null;
        }

        DataComponentMap components = stack.getComponents();
        return "=== HoldFish item export ===\n"
                + "Item: " + stack.getItem() + "\n"
                + "Stack count: " + stack.getCount() + "\n"
                + "Rarity: " + stack.getRarity() + "\n"
                + "Max stack size: " + stack.getMaxStackSize() + "\n"
                + "Components (" + components.size() + "):\n"
                + components;
    }
}
