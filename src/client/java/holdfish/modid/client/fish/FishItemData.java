package holdfish.modid.client.fish;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.math.BigDecimal;

/** Reads the CustomFishing metadata stored in an item's custom_data component. */
public record FishItemData(String id, String name, String quality, Float size, Double price) {
    public static FishItemData from(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || customData.isEmpty()) return null;

        CompoundTag root = customData.copyTag();
        CompoundTag fishing = root.getCompound("CustomFishing").orElse(null);
        if (fishing == null) return null;

        String id = fishing.getStringOr("id", "");
        if (id.isBlank()) return null;

        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        String displayName = (customName == null ? stack.getHoverName() : customName).getString().trim();
        String quality = "";
        int qualityStart = displayName.lastIndexOf('(');
        if (qualityStart >= 0 && displayName.endsWith(")")) {
            quality = displayName.substring(qualityStart + 1, displayName.length() - 1).trim();
            displayName = displayName.substring(0, qualityStart).trim();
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

    public static String formatNumber(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Returns a size-based multiplier, or 1 when scaling is disabled or size is absent. */
    public double scaleMultiplier(boolean enabled, double modifierPerCentimeter) {
        if (!enabled || size == null || !Float.isFinite(size)) return 1.0;
        // Five centimeters is the neutral reference size; larger/smaller fish scale around it.
        return Math.max(0.5, Math.min(2.5, 1.0 + (size - 5.0) * modifierPerCentimeter));
    }
}
