package holdfish.modid.client.fish;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.math.BigDecimal;
import java.util.Optional;

/** Reads the CustomFishing metadata stored in an item's custom_data component. */
public record FishItemData(String id, Component name, String quality, Float size, Double price) {
    public static FishItemData from(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) return null;

        CompoundTag root = customData.copyTag();
        CompoundTag fishing = root.getCompound("CustomFishing").orElse(null);
        if (fishing == null) return null;

        String id = fishing.getStringOr("id", "");
        if (id.isBlank()) return null;

        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        Component displayName = customName == null ? stack.getHoverName() : customName;
        String plainName = displayName.getString().trim();
        String quality = "";
        int qualityStart = plainName.lastIndexOf('(');
        if (qualityStart >= 0 && plainName.endsWith(")")) {
            quality = plainName.substring(qualityStart + 1, plainName.length() - 1).trim();
            // The game/mod name suffix is phrased as "(Exceptional quality)" or
            // "(Превосходного качества)". Keep the grade, not the generic word "quality".
            quality = quality.replaceFirst("(?iu)\\s+(?:качества?|quality)\\s*$", "").trim();
            plainName = plainName.substring(0, qualityStart).trim();
            displayName = prefixWithStyles(displayName, plainName.length());
        }

        Float size = fishing.getFloat("size").orElse(null);
        if (size == null) {
            Double doubleSize = fishing.getDouble("size").orElse(null);
            if (doubleSize != null) size = doubleSize.floatValue();
        }
        Double price = root.getDouble("Price").orElse(null);
        if (price == null) {
            Integer intPrice = root.getInt("Price").orElse(null);
            if (intPrice != null) price = intPrice.doubleValue();
        }

        return new FishItemData(id, displayName, quality, size, price);
    }

    /** Copies the first {@code length} visible characters while retaining each run's style. */
    private static Component prefixWithStyles(Component source, int length) {
        MutableComponent result = Component.empty();
        int[] remaining = { Math.max(0, length) };
        source.visit((style, text) -> {
            if (remaining[0] <= 0) return Optional.empty();
            int take = Math.min(remaining[0], text.length());
            if (take > 0) {
                result.append(Component.literal(text.substring(0, take)).setStyle(style));
                remaining[0] -= take;
            }
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }

    public static String formatNumber(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Five centimeters is neutral; multiplier is clamped to avoid extreme render sizes. */
    public double scaleMultiplier(boolean enabled, double modifierPerCentimeter) {
        if (!enabled || size == null || !Float.isFinite(size)) return 1.0;
        return Math.max(0.5, Math.min(2.5, 1.0 + (size - 5.0) * modifierPerCentimeter));
    }
}
