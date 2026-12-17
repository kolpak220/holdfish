package holdfish.modid.client.hud;

import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** GUI-scaled fish value counter with a minimal default and an optional breakdown. */
public final class InventoryFishCounterHud {
    private static final int MARGIN = 8;
    private static final int MAX_EXTENDED_ROWS = 8;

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

        Map<FishKey, Integer> fishCounts = new LinkedHashMap<>();
        Totals totals = new Totals();
        for (ItemStack stack : minecraft.player.getInventory().getNonEquipmentItems()) {
            collect(stack, config, fishCounts, totals);
        }
        collect(minecraft.player.getOffhandItem(), config, fishCounts, totals);
        if (totals.fish == 0) return;

        if (config.showInventoryCounterExtended) {
            drawExtended(graphics, minecraft, config, fishCounts, totals);
        } else {
            drawCompact(graphics, minecraft, config, totals.coins);
        }
    }

    private static void collect(ItemStack stack, HoldFishConfig config,
                                Map<FishKey, Integer> fishCounts, Totals totals) {
        if (stack == null || stack.isEmpty()) return;
        FishItemData fish = FishItemData.from(stack);
        if (fish == null && !config.isAnimationItem(stack)) return;

        double rawPrice = fish != null && fish.price() != null ? fish.price() : 1.0;
        if (!Double.isFinite(rawPrice) || rawPrice < 0.0) rawPrice = 1.0;
        BigDecimal unitPrice = BigDecimal.valueOf(rawPrice).stripTrailingZeros();
        String name = fish != null && fish.name() != null
                ? fish.name().getString() : stack.getHoverName().getString();
        int amount = stack.getCount();

        fishCounts.merge(new FishKey(name, unitPrice), amount, Integer::sum);
        totals.fish += amount;
        totals.coins = totals.coins.add(unitPrice.multiply(BigDecimal.valueOf(amount)));
    }

    private static void drawCompact(GuiGraphicsExtractor graphics, Minecraft minecraft,
                                    HoldFishConfig config, BigDecimal coins) {
        String amount = format(coins);
        int width = minecraft.font.width(amount) + 19;
        int x = isRight(config) ? graphics.guiWidth() - MARGIN - width : MARGIN;
        int y = isBottom(config) ? graphics.guiHeight() - MARGIN - 16 : MARGIN;

        graphics.text(minecraft.font, amount, x, y + 4, 0xFFFFFFFF, true);
        graphics.item(Items.GOLD_NUGGET.getDefaultInstance(),
                x + minecraft.font.width(amount) + 3, y);
    }

    private static void drawExtended(GuiGraphicsExtractor graphics, Minecraft minecraft,
                                     HoldFishConfig config, Map<FishKey, Integer> fishCounts, Totals totals) {
        int visibleRows = Math.min(MAX_EXTENDED_ROWS, fishCounts.size());
        boolean overflow = fishCounts.size() > visibleRows;
        int rows = visibleRows + (overflow ? 1 : 0);
        int panelWidth = Math.min(230, Math.max(120, graphics.guiWidth() - MARGIN * 2));
        int panelHeight = 12 + 12 + rows * 11 + 22;
        int x = isRight(config) ? graphics.guiWidth() - MARGIN - panelWidth : MARGIN;
        int y = isBottom(config) ? graphics.guiHeight() - MARGIN - panelHeight : MARGIN;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xB0101218);
        graphics.fill(x, y, x + panelWidth, y + 1, 0xFFE0B34F);
        graphics.fill(x, y + panelHeight - 1, x + panelWidth, y + panelHeight, 0xFF80602D);
        graphics.fill(x, y, x + 1, y + panelHeight, 0xFF80602D);
        graphics.fill(x + panelWidth - 1, y, x + panelWidth, y + panelHeight, 0xFF80602D);

        int textX = x + 7;
        int cursorY = y + 6;
        graphics.text(minecraft.font, "РЫБА: " + totals.fish + " шт.",
                textX, cursorY, 0xFFFFFFFF, true);
        cursorY += 13;

        int shown = 0;
        for (Map.Entry<FishKey, Integer> entry : fishCounts.entrySet()) {
            if (shown >= visibleRows) break;
            FishKey key = entry.getKey();
            String line = key.name() + " · " + format(key.price()) + " × " + entry.getValue();
            String clipped = minecraft.font.plainSubstrByWidth(line, panelWidth - 14);
            graphics.text(minecraft.font, clipped, textX, cursorY, 0xFFE5E7EB, true);
            cursorY += 11;
            shown++;
        }
        if (overflow) {
            graphics.text(minecraft.font, "… ещё " + (fishCounts.size() - visibleRows),
                    textX, cursorY, 0xFF9CA3AF, true);
        }

        int totalY = y + panelHeight - 15;
        graphics.fill(x + 7, totalY - 4, x + panelWidth - 7, totalY - 3, 0x665F512F);
        String amount = format(totals.coins);
        graphics.text(minecraft.font, amount, textX, totalY, 0xFFFFFFFF, true);
        graphics.item(Items.GOLD_NUGGET.getDefaultInstance(),
                textX + minecraft.font.width(amount) + 3, totalY - 4);
    }

    private static boolean isRight(HoldFishConfig config) {
        return config.inventoryCounterPosition == HoldFishConfig.InventoryCounterPosition.RIGHT_TOP
                || config.inventoryCounterPosition == HoldFishConfig.InventoryCounterPosition.RIGHT_BOTTOM;
    }

    private static boolean isBottom(HoldFishConfig config) {
        return config.inventoryCounterPosition == HoldFishConfig.InventoryCounterPosition.LEFT_BOTTOM
                || config.inventoryCounterPosition == HoldFishConfig.InventoryCounterPosition.RIGHT_BOTTOM;
    }

    private static String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private record FishKey(String name, BigDecimal price) {}
    private static final class Totals {
        private int fish;
        private BigDecimal coins = BigDecimal.ZERO;
    }
}
