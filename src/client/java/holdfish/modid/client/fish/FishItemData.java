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
public record FishItemData(String id, Component name, String quality, Component qualityDisplay,
                           Float size, Double price) {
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
        String rawName = displayName.getString();
        String quality = "";
        Component qualityDisplay = Component.empty();
        int qualityStart = rawName.lastIndexOf('(');
        if (qualityStart >= 0 && rawName.endsWith(")")) {
            String rawSuffix = rawName.substring(qualityStart + 1, rawName.length() - 1);
            int leadingWhitespace = 0;
            while (leadingWhitespace < rawSuffix.length()
                    && Character.isWhitespace(rawSuffix.charAt(leadingWhitespace))) leadingWhitespace++;
            String suffix = rawSuffix.trim();
            quality = suffix.replaceFirst("(?iu)\\s+(?:качества?|quality)\\s*$", "").trim();
            int nameEnd = qualityStart;
            while (nameEnd > 0 && Character.isWhitespace(rawName.charAt(nameEnd - 1))) nameEnd--;
            displayName = sliceWithStyles(displayName, 0, nameEnd);
            qualityDisplay = sliceWithStyles(displayNameSource(customName, stack),
                    qualityStart + 1 + leadingWhitespace, quality.length());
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

        return new FishItemData(id, displayName, quality, qualityDisplay, size, price);
    }

    private static Component displayNameSource(Component customName, ItemStack stack) {
        return customName == null ? stack.getHoverName() : customName;
    }

    /** Copies a visible text range while retaining the style of every source run. */
    private static Component sliceWithStyles(Component source, int start, int length) {
        MutableComponent result = Component.empty();
        int[] skipped = { Math.max(0, start) };
        int[] remaining = { Math.max(0, length) };
        source.visit((style, text) -> {
            if (remaining[0] <= 0) return Optional.empty();
            int skip = Math.min(skipped[0], text.length());
            skipped[0] -= skip;
            int take = Math.min(remaining[0], text.length() - skip);
            if (take > 0) {
                result.append(Component.literal(text.substring(skip, skip + take)).setStyle(style));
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
