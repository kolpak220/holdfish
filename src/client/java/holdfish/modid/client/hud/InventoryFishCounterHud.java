package holdfish.modid.client.hud;

import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Inventory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

/** Compact, GUI-scaled fish inventory and estimated coin-value counter. */
public final class InventoryFishCounterHud {
    private static final int MARGIN = 8;
    private static final int PADDING = 6;
    private static final int MAX_VISIBLE_PRICE_ROWS = 6;

    private InventoryFishCounterHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("holdfish", "inventory_fish_counter"),
                InventoryFishCounterHud::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        HoldFishConfig config = HoldFishConfig.get();
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || !config.enabled
                || !config.showInventoryCounter) return;

        Inventory inventory = minecraft.player.getInventory();
        Map<BigDecimal, Integer> countsByPrice = new TreeMap<>();
        int totalFish = 0;
        BigDecimal totalCoins = BigDecimal.ZERO;

        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            if (stack == null || stack.isEmpty()) continue;
            FishItemData fish = FishItemData.from(stack);
            if (fish == null && !config.isAnimationItem(stack)) continue;

            double rawPrice = fish != null && fish.price() != null ? fish.price() : 1.0;
            if (!Double.isFinite(rawPrice) || rawPrice < 0.0) rawPrice = 1.0;
            BigDecimal unitPrice = BigDecimal.valueOf(rawPrice).stripTrailingZeros();
            int amount = stack.getCount();
            countsByPrice.merge(unitPrice, amount, Integer::sum);
            totalFish += amount;
            totalCoins = totalCoins.add(unitPrice.multiply(BigDecimal.valueOf(amount)));
        }

        // The offhand slot is stored separately from the 36 regular inventory slots.
        ItemStack offhand = minecraft.player.getOffhandItem();
        if (!offhand.isEmpty()) {
            FishItemData fish = FishItemData.from(offhand);
            if (fish != null || config.isAnimationItem(offhand)) {
                double rawPrice = fish != null && fish.price() != null ? fish.price() : 1.0;
                if (!Double.isFinite(rawPrice) || rawPrice < 0.0) rawPrice = 1.0;
                BigDecimal unitPrice = BigDecimal.valueOf(rawPrice).stripTrailingZeros();
                int amount = offhand.getCount();
                countsByPrice.merge(unitPrice, amount, Integer::sum);
                totalFish += amount;
                totalCoins = totalCoins.add(unitPrice.multiply(BigDecimal.valueOf(amount)));
            }
        }

        if (totalFish == 0) return;

        int visibleRows = Math.min(MAX_VISIBLE_PRICE_ROWS, countsByPrice.size());
        boolean overflow = countsByPrice.size() > visibleRows;
        int rowCount = visibleRows + (overflow ? 1 : 0);
        int panelWidth = 154;
        int panelHeight = PADDING * 2 + 10 + 11 + rowCount * 10 + 18;
        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();

        HoldFishConfig.InventoryCounterPosition position = config.inventoryCounterPosition == null
                ? HoldFishConfig.InventoryCounterPosition.RIGHT_TOP : config.inventoryCounterPosition;
        boolean right = position == HoldFishConfig.InventoryCounterPosition.RIGHT_TOP
                || position == HoldFishConfig.InventoryCounterPosition.RIGHT_BOTTOM;
        boolean bottom = position == HoldFishConfig.InventoryCounterPosition.LEFT_BOTTOM
                || position == HoldFishConfig.InventoryCounterPosition.RIGHT_BOTTOM;
        int x = right ? guiWidth - MARGIN - panelWidth : MARGIN;
        int y = bottom ? guiHeight - MARGIN - panelHeight : MARGIN;

        // Dark translucent panel with a restrained gold frame.
        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xB0101218);
        graphics.fill(x, y, x + panelWidth, y + 1, 0xFFE0B34F);
        graphics.fill(x, y + panelHeight - 1, x + panelWidth, y + panelHeight, 0xFF80602D);
        graphics.fill(x, y, x + 1, y + panelHeight, 0xFF80602D);
        graphics.fill(x + panelWidth - 1, y, x + panelWidth, y + panelHeight, 0xFF80602D);

        int textX = x + PADDING;
        int cursorY = y + PADDING;
        graphics.text(minecraft.font, Component.literal("РЫБА: " + totalFish + " шт."),
                textX, cursorY, 0xFFFFD45A, true);
        cursorY += 13;

        int shown = 0;
        for (Map.Entry<BigDecimal, Integer> entry : ((TreeMap<BigDecimal, Integer>) countsByPrice).descendingMap().entrySet()) {
            if (shown >= visibleRows) break;
            String line = format(entry.getKey()) + " мон. × " + entry.getValue();
            graphics.text(minecraft.font, line, textX, cursorY, 0xFFE5E7EB, true);
            cursorY += 10;
            shown++;
        }
        if (overflow) {
            graphics.text(minecraft.font, "… ещё " + (countsByPrice.size() - visibleRows),
                    textX, cursorY, 0xFF9CA3AF, true);
            cursorY += 10;
        }

        int totalY = y + panelHeight - PADDING - 10;
        graphics.fill(x + PADDING, totalY - 3, x + panelWidth - PADDING, totalY - 2, 0x665F512F);
        graphics.item(Items.GOLD_NUGGET.getDefaultInstance(), textX, totalY - 5);
        graphics.text(minecraft.font, "ИТОГО: " + format(totalCoins) + " мон.",
                textX + 20, totalY, 0xFFFFD45A, true);
    }

    private static String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
