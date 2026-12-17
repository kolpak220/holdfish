package holdfish.modid.client.hud;

import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;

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
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || !config.enabled) return;

        ItemStack held = minecraft.player.getMainHandItem();
        if (config.showSneakInspect && minecraft.player.isCrouching()
                && config.isAnimationItem(held)) {
            drawInspect(graphics, minecraft, config, held);
            return;
        }
        if (!config.showInventoryCounter) return;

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

    private static void drawInspect(GuiGraphicsExtractor graphics, Minecraft minecraft,
                                    HoldFishConfig config, ItemStack held) {
        FishItemData fish = FishItemData.from(held);
        int panelWidth = Math.min(178, graphics.guiWidth() - MARGIN * 2);
        int panelHeight = 72;
        int x = isRight(config) ? graphics.guiWidth() - MARGIN - panelWidth : MARGIN;
        int y = isBottom(config) ? graphics.guiHeight() - MARGIN - panelHeight : MARGIN;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xC910141B);
        graphics.fill(x, y, x + panelWidth, y + 1, 0xFFE0B34F);
        graphics.fill(x, y + panelHeight - 1, x + panelWidth, y + panelHeight, 0xFF80602D);
        graphics.fill(x, y, x + 1, y + panelHeight, 0xFF80602D);
        graphics.fill(x + panelWidth - 1, y, x + panelWidth, y + panelHeight, 0xFF80602D);

        int iconX = x + 8;
        int iconY = y + 22;
        float phase = (System.nanoTime() % 6_000_000_000L) / 6_000_000_000.0f
                * (float) (Math.PI * 2.0);
        float yawScale = 0.22f + 0.78f * Math.abs((float) Math.cos(phase));
        float tilt = (float) Math.sin(phase) * 0.07f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(iconX + 16.0f, iconY + 16.0f);
        graphics.pose().rotate(tilt);
        graphics.pose().scale(yawScale, 1.0f);
        graphics.pose().translate(-(iconX + 16.0f), -(iconY + 16.0f));
        graphics.item(held.copyWithCount(1), iconX, iconY);
        graphics.pose().popMatrix();

        int textX = x + 51;
        Component displayName = fish == null || fish.name() == null ? held.getHoverName() : fish.name();
        graphics.text(minecraft.font, displayName, textX, y + 7, 0xFFFFFFFF, true);

        double price = fish != null && fish.price() != null ? fish.price() : 1.0;
        if (!Double.isFinite(price) || price < 0.0) price = 1.0;
        String size = fish != null && fish.size() != null && Float.isFinite(fish.size())
                ? FishItemData.formatNumber(fish.size()) + " см" : "—";
        Component quality = fish != null && !fish.qualityDisplay().getString().isBlank()
                ? fish.qualityDisplay()
                : Component.literal(fish == null || fish.quality().isBlank() ? "Обычное" : fish.quality());

        graphics.text(minecraft.font, "Цена: " + FishItemData.formatNumber(price),
                textX, y + 23, 0xFFFFD45A, true);
        graphics.text(minecraft.font, "Размер: " + size,
                textX, y + 37, 0xFFE5E7EB, true);
        graphics.text(minecraft.font, Component.literal("Качество: ").append(quality),
                textX, y + 51, qualityColor(fish), true);
    }

    private static int qualityColor(FishItemData fish) {
        if (fish == null || fish.quality().isBlank()) return 0xFFE5E7EB;
        String quality = fish.quality().toLowerCase(java.util.Locale.ROOT);
        if (quality.contains("превосход") || quality.contains("exceptional")
                || quality.contains("excellent")) return 0xFFFFD45A;
        if (quality.contains("высок") || quality.contains("high")
                || quality.contains("superior")) return 0xFFC8D2DF;
        return 0xFFE5E7EB;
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
