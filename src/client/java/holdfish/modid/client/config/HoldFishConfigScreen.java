package holdfish.modid.client.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HoldFishConfigScreen {
    private HoldFishConfigScreen() {}

    public static Screen create(Screen parent) {
        HoldFishConfig config = HoldFishConfig.get();
        HoldFishConfig defaults = HoldFishConfig.defaults();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("holdfish.screen.settings"))
                .setSavingRunnable(HoldFishConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory counter = builder.getOrCreateCategory(Component.translatable("holdfish.category.inventory_counter"));
        addBoolean(entries, counter, "holdfish.option.inventory_counter_enabled", config.showInventoryCounter,
                defaults.showInventoryCounter, v -> config.showInventoryCounter = v);
        counter.addEntry(entries.startEnumSelector(
                        Component.translatable("holdfish.option.inventory_counter_position"),
                        HoldFishConfig.InventoryCounterPosition.class, config.inventoryCounterPosition)
                .setDefaultValue(defaults.inventoryCounterPosition)
                .setEnumNameProvider(value -> Component.translatable(
                        "holdfish.counter.position." + value.name().toLowerCase(java.util.Locale.ROOT)))
                .setSaveConsumer(value -> config.inventoryCounterPosition = value).build());
        addBoolean(entries, counter, "holdfish.option.inventory_counter_extended", config.showInventoryCounterExtended,
                defaults.showInventoryCounterExtended, v -> config.showInventoryCounterExtended = v);
        addBoolean(entries, counter, "holdfish.option.sneak_inspect", config.showSneakInspect,
                defaults.showSneakInspect, v -> config.showSneakInspect = v);

        ConfigCategory display = builder.getOrCreateCategory(Component.translatable("holdfish.category.display"));
        addBoolean(entries, display, "holdfish.option.enabled", config.enabled, defaults.enabled, v -> config.enabled = v);
        addBoolean(entries, display, "holdfish.option.show_item_icon", config.showItemIcon, defaults.showItemIcon, v -> config.showItemIcon = v);
        display.addEntry(entries.startIntField(Component.translatable("holdfish.option.animation_mode"), config.animationMode)
                .setDefaultValue(defaults.animationMode).setMin(0).setMax(3)
                .setSaveConsumer(v -> config.animationMode = v).build());
        display.addEntry(entries.startTextDescription(Component.translatable("holdfish.description.fish_only")).build());
        addDouble(entries, display, "holdfish.option.max_distance", config.maxDistance, defaults.maxDistance,
                1.0, 128.0, v -> config.maxDistance = v);

        ConfigCategory information = builder.getOrCreateCategory(Component.translatable("holdfish.category.information"));
        addBoolean(entries, information, "holdfish.option.show_info", config.showInfo, defaults.showInfo, v -> config.showInfo = v);
        addBoolean(entries, information, "holdfish.option.info_sneaking", config.infoOnlyWhileSneaking, defaults.infoOnlyWhileSneaking, v -> config.infoOnlyWhileSneaking = v);
        addBoolean(entries, information, "holdfish.option.show_nickname", config.showNickname, defaults.showNickname, v -> config.showNickname = v);
        addBoolean(entries, information, "holdfish.option.show_item_name", config.showItemName, defaults.showItemName, v -> config.showItemName = v);
        addBoolean(entries, information, "holdfish.option.custom_name", config.showCustomName, defaults.showCustomName, v -> config.showCustomName = v);
        addBoolean(entries, information, "holdfish.option.show_count", config.showCount, defaults.showCount, v -> config.showCount = v);
        addBoolean(entries, information, "holdfish.option.enchantments", config.showEnchantments, defaults.showEnchantments, v -> config.showEnchantments = v);
        addBoolean(entries, information, "holdfish.option.durability", config.showDurability, defaults.showDurability, v -> config.showDurability = v);
        addBoolean(entries, information, "holdfish.option.all_components", config.showAllComponents, defaults.showAllComponents, v -> config.showAllComponents = v);

        ConfigCategory fishSettings = builder.getOrCreateCategory(Component.translatable("holdfish.category.fish"));
        addBoolean(entries, fishSettings, "holdfish.option.scale_fish", config.scaleFishBySize, defaults.scaleFishBySize, v -> config.scaleFishBySize = v);
        addDouble(entries, fishSettings, "holdfish.option.size_scale_modifier", config.fishSizeScaleModifier, defaults.fishSizeScaleModifier, 0.0, 0.25, v -> config.fishSizeScaleModifier = v);
        fishSettings.addEntry(entries.startTextDescription(Component.translatable("holdfish.description.fish_scaling")).build());

        ConfigCategory effects = builder.getOrCreateCategory(Component.translatable("holdfish.category.effects"));
        addBoolean(entries, effects, "holdfish.effect.enabled", config.effectsEnabled, defaults.effectsEnabled, v -> config.effectsEnabled = v);
        addBoolean(entries, effects, "holdfish.effect.quality_aura", config.effectQualityAura, defaults.effectQualityAura, v -> config.effectQualityAura = v);
        addBoolean(entries, effects, "holdfish.effect.quality_halo", config.effectQualityHalo, defaults.effectQualityHalo, v -> config.effectQualityHalo = v);
        addBoolean(entries, effects, "holdfish.effect.price_sparkles", config.effectPriceSparkles, defaults.effectPriceSparkles, v -> config.effectPriceSparkles = v);
        addBoolean(entries, effects, "holdfish.effect.price_glow", config.effectPriceGlow, defaults.effectPriceGlow, v -> config.effectPriceGlow = v);
        addBoolean(entries, effects, "holdfish.effect.size_scaling", config.effectSizeScaling, defaults.effectSizeScaling, v -> config.effectSizeScaling = v);
        addBoolean(entries, effects, "holdfish.effect.metallic_highlight", config.effectMetallicHighlight, defaults.effectMetallicHighlight, v -> config.effectMetallicHighlight = v);
        addBoolean(entries, effects, "holdfish.effect.treasure_fragments", config.effectTreasureFragments, defaults.effectTreasureFragments, v -> config.effectTreasureFragments = v);
        addBoolean(entries, effects, "holdfish.effect.falling_chips", config.effectFallingChips, defaults.effectFallingChips, v -> config.effectFallingChips = v);
        addDouble(entries, effects, "holdfish.effect.chip_randomness", config.effectChipRandomness, defaults.effectChipRandomness, 0.0, 2.0, v -> config.effectChipRandomness = v);
        addDouble(entries, effects, "holdfish.effect.chip_gravity", config.effectChipGravity, defaults.effectChipGravity, 0.1, 3.0, v -> config.effectChipGravity = v);
        addInt(entries, effects, "holdfish.effect.chip_count", config.effectChipCount, defaults.effectChipCount, 0, 64, v -> config.effectChipCount = v);
        addDouble(entries, effects, "holdfish.effect.chip_size", config.effectChipSize, defaults.effectChipSize, 0.005, 0.25, v -> config.effectChipSize = v);
        addString(entries, effects, "holdfish.effect.silver_color", config.effectSilverColor, defaults.effectSilverColor, v -> config.effectSilverColor = v);
        addString(entries, effects, "holdfish.effect.gold_color", config.effectGoldColor, defaults.effectGoldColor, v -> config.effectGoldColor = v);
        addString(entries, effects, "holdfish.effect.price_color", config.effectPriceColor, defaults.effectPriceColor, v -> config.effectPriceColor = v);
        addDouble(entries, effects, "holdfish.effect.aura_radius", config.effectAuraRadius, defaults.effectAuraRadius, 0.1, 3.0, v -> config.effectAuraRadius = v);
        addDouble(entries, effects, "holdfish.effect.aura_width", config.effectAuraWidth, defaults.effectAuraWidth, 0.005, 0.5, v -> config.effectAuraWidth = v);
        addDouble(entries, effects, "holdfish.effect.aura_opacity", config.effectAuraOpacity, defaults.effectAuraOpacity, 0.0, 1.0, v -> config.effectAuraOpacity = v);
        addDouble(entries, effects, "holdfish.effect.halo_radius", config.effectHaloRadius, defaults.effectHaloRadius, 0.1, 3.0, v -> config.effectHaloRadius = v);
        addDouble(entries, effects, "holdfish.effect.halo_width", config.effectHaloWidth, defaults.effectHaloWidth, 0.003, 0.2, v -> config.effectHaloWidth = v);
        addDouble(entries, effects, "holdfish.effect.halo_speed", config.effectHaloRotationSpeed, defaults.effectHaloRotationSpeed, -180.0, 180.0, v -> config.effectHaloRotationSpeed = v);
        addDouble(entries, effects, "holdfish.effect.sparkle_size", config.effectSparkleSize, defaults.effectSparkleSize, 0.005, 0.25, v -> config.effectSparkleSize = v);
        addInt(entries, effects, "holdfish.effect.sparkle_count", config.effectSparkleCount, defaults.effectSparkleCount, 0, 24, v -> config.effectSparkleCount = v);
        addDouble(entries, effects, "holdfish.effect.sparkle_speed", config.effectSparkleSpeed, defaults.effectSparkleSpeed, 0.0, 5.0, v -> config.effectSparkleSpeed = v);
        addDouble(entries, effects, "holdfish.effect.fragment_size", config.effectFragmentSize, defaults.effectFragmentSize, 0.005, 0.25, v -> config.effectFragmentSize = v);
        addInt(entries, effects, "holdfish.effect.fragment_count", config.effectFragmentCount, defaults.effectFragmentCount, 0, 16, v -> config.effectFragmentCount = v);
        addDouble(entries, effects, "holdfish.effect.fragment_speed", config.effectFragmentSpeed, defaults.effectFragmentSpeed, 0.0, 5.0, v -> config.effectFragmentSpeed = v);
        addDouble(entries, effects, "holdfish.effect.highlight_width", config.effectHighlightWidth, defaults.effectHighlightWidth, 0.005, 0.25, v -> config.effectHighlightWidth = v);
        addDouble(entries, effects, "holdfish.effect.highlight_speed", config.effectHighlightSpeed, defaults.effectHighlightSpeed, 0.0, 5.0, v -> config.effectHighlightSpeed = v);
        addDouble(entries, effects, "holdfish.effect.size_min_scale", config.effectSizeMinScale, defaults.effectSizeMinScale, 0.1, 2.0, v -> config.effectSizeMinScale = v);
        addDouble(entries, effects, "holdfish.effect.size_max_scale", config.effectSizeMaxScale, defaults.effectSizeMaxScale, 0.1, 3.0, v -> config.effectSizeMaxScale = v);
        addDouble(entries, effects, "holdfish.effect.price_5", config.effectPriceTier5, defaults.effectPriceTier5, 0.01, 1000000.0, v -> config.effectPriceTier5 = v);
        addDouble(entries, effects, "holdfish.effect.price_10", config.effectPriceTier10, defaults.effectPriceTier10, 0.01, 1000000.0, v -> config.effectPriceTier10 = v);
        addDouble(entries, effects, "holdfish.effect.price_20", config.effectPriceTier20, defaults.effectPriceTier20, 0.01, 1000000.0, v -> config.effectPriceTier20 = v);
        addDouble(entries, effects, "holdfish.effect.price_30", config.effectPriceTier30, defaults.effectPriceTier30, 0.01, 1000000.0, v -> config.effectPriceTier30 = v);
        addDouble(entries, effects, "holdfish.effect.price_40", config.effectPriceTier40, defaults.effectPriceTier40, 0.01, 1000000.0, v -> config.effectPriceTier40 = v);
        addDouble(entries, effects, "holdfish.effect.price_50", config.effectPriceTier50, defaults.effectPriceTier50, 0.01, 1000000.0, v -> config.effectPriceTier50 = v);
        effects.addEntry(entries.startTextDescription(Component.translatable("holdfish.effect.color_hint")).build());

        addTransform(builder, entries, "holdfish.category.item_above_head", config.item, defaults.item, 4.0);
        addTransform(builder, entries, "holdfish.category.item_in_front", config.frontItem, defaults.frontItem, 4.0);
        ConfigCategory infoLayout = builder.getOrCreateCategory(Component.translatable("holdfish.category.info_layout"));
        addDouble(entries, infoLayout, "holdfish.option.max_block_width", config.infoMaxWidth, defaults.infoMaxWidth, 40, 320, v -> config.infoMaxWidth = v);
        addPosition(builder, entries, "holdfish.category.info_position", config.info, defaults.info);
        addTransform(builder, entries, "holdfish.category.fish_transform", config.fish, defaults.fish, 8.0);

        ConfigCategory debug = builder.getOrCreateCategory(Component.translatable("holdfish.category.debug"));
        addBoolean(entries, debug, "holdfish.option.debug_info", config.showDebug, defaults.showDebug, v -> config.showDebug = v);
        addBoolean(entries, debug, "holdfish.option.anchor", config.showAnchor, defaults.showAnchor, v -> config.showAnchor = v);
        addBoolean(entries, debug, "holdfish.option.axes", config.showAxes, defaults.showAxes, v -> config.showAxes = v);
        addBoolean(entries, debug, "holdfish.option.log_render", config.logRenderInfo, defaults.logRenderInfo, v -> config.logRenderInfo = v);
        return builder.build();
    }

    private static void addBoolean(ConfigEntryBuilder entries, ConfigCategory category, String key, boolean value,
                                   boolean defaultValue, java.util.function.Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(Component.translatable(key), value)
                .setDefaultValue(defaultValue).setSaveConsumer(save).build());
    }

    private static void addInt(ConfigEntryBuilder entries, ConfigCategory category, String key, int value,
                               int defaultValue, int min, int max, java.util.function.Consumer<Integer> save) {
        category.addEntry(entries.startIntField(Component.translatable(key), value)
                .setDefaultValue(defaultValue).setMin(min).setMax(max).setSaveConsumer(save).build());
    }

    private static void addString(ConfigEntryBuilder entries, ConfigCategory category, String key, String value,
                                  String defaultValue, java.util.function.Consumer<String> save) {
        category.addEntry(entries.startStrField(Component.translatable(key), value)
                .setDefaultValue(defaultValue).setSaveConsumer(save).build());
    }

    private static void addPosition(ConfigBuilder builder, ConfigEntryBuilder entries, String titleKey,
                                    HoldFishConfig.Transform transform, HoldFishConfig.Transform defaults) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable(titleKey));
        addDouble(entries, category, "holdfish.option.position_x", transform.x, defaults.x, -4, 4, v -> transform.x = v);
        addDouble(entries, category, "holdfish.option.position_y", transform.y, defaults.y, -8, 8, v -> transform.y = v);
        addDouble(entries, category, "holdfish.option.position_z", transform.z, defaults.z, -4, 4, v -> transform.z = v);
    }

    private static void addTransform(ConfigBuilder builder, ConfigEntryBuilder entries, String titleKey,
                                     HoldFishConfig.Transform transform, HoldFishConfig.Transform defaults,
                                     double scaleMax) {
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable(titleKey));
        addPosition(builder, entries, titleKey, transform, defaults);
        addDouble(entries, category, "holdfish.option.rotation_x", transform.rotationX, defaults.rotationX, -180, 180, v -> transform.rotationX = v);
        addDouble(entries, category, "holdfish.option.rotation_y", transform.rotationY, defaults.rotationY, -180, 180, v -> transform.rotationY = v);
        addDouble(entries, category, "holdfish.option.rotation_z", transform.rotationZ, defaults.rotationZ, -180, 180, v -> transform.rotationZ = v);
        addDouble(entries, category, "holdfish.option.scale", transform.scale, defaults.scale, 0.05, scaleMax, v -> transform.scale = v);
    }

    private static void addDouble(ConfigEntryBuilder entries, ConfigCategory category, String key, double value,
                                  double defaultValue, double min, double max,
                                  java.util.function.Consumer<Double> save) {
        category.addEntry(entries.startDoubleField(Component.translatable(key), value)
                .setDefaultValue(defaultValue).setMin(min).setMax(max).setSaveConsumer(save).build());
    }
}
