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
        addBoolean(entries, information, "holdfish.option.show_info", config.showInfo, defaults.showInfo,
                v -> config.showInfo = v);
        addBoolean(entries, information, "holdfish.option.info_sneaking", config.infoOnlyWhileSneaking,
                defaults.infoOnlyWhileSneaking, v -> config.infoOnlyWhileSneaking = v);
        addBoolean(entries, information, "holdfish.option.show_nickname", config.showNickname,
                defaults.showNickname, v -> config.showNickname = v);
        addBoolean(entries, information, "holdfish.option.show_item_name", config.showItemName,
                defaults.showItemName, v -> config.showItemName = v);
        addBoolean(entries, information, "holdfish.option.custom_name", config.showCustomName,
                defaults.showCustomName, v -> config.showCustomName = v);
        addBoolean(entries, information, "holdfish.option.show_count", config.showCount,
                defaults.showCount, v -> config.showCount = v);
        addBoolean(entries, information, "holdfish.option.enchantments", config.showEnchantments,
                defaults.showEnchantments, v -> config.showEnchantments = v);
        addBoolean(entries, information, "holdfish.option.durability", config.showDurability,
                defaults.showDurability, v -> config.showDurability = v);
        addBoolean(entries, information, "holdfish.option.all_components", config.showAllComponents,
                defaults.showAllComponents, v -> config.showAllComponents = v);

        ConfigCategory fishSettings = builder.getOrCreateCategory(Component.translatable("holdfish.category.fish"));
        addBoolean(entries, fishSettings, "holdfish.option.scale_fish", config.scaleFishBySize,
                defaults.scaleFishBySize, v -> config.scaleFishBySize = v);
        addDouble(entries, fishSettings, "holdfish.option.size_scale_modifier", config.fishSizeScaleModifier,
                defaults.fishSizeScaleModifier, 0.0, 0.25, v -> config.fishSizeScaleModifier = v);
        fishSettings.addEntry(entries.startTextDescription(
                Component.translatable("holdfish.description.fish_scaling")
        ).build());

        addTransform(builder, entries, "holdfish.category.item_above_head", config.item, defaults.item, 4.0);
        addTransform(builder, entries, "holdfish.category.item_in_front", config.frontItem, defaults.frontItem, 4.0);
        ConfigCategory infoLayout = builder.getOrCreateCategory(Component.translatable("holdfish.category.info_layout"));
        addDouble(entries, infoLayout, "holdfish.option.max_block_width", config.infoMaxWidth,
                defaults.infoMaxWidth, 40, 320, v -> config.infoMaxWidth = v);
        addPosition(builder, entries, "holdfish.category.info_position", config.info, defaults.info);
        addTransform(builder, entries, "holdfish.category.fish_transform", config.fish, defaults.fish, 8.0);

        ConfigCategory debug = builder.getOrCreateCategory(Component.translatable("holdfish.category.debug"));
        addBoolean(entries, debug, "holdfish.option.debug_info", config.showDebug, defaults.showDebug,
                v -> config.showDebug = v);
        addBoolean(entries, debug, "holdfish.option.anchor", config.showAnchor, defaults.showAnchor,
                v -> config.showAnchor = v);
        addBoolean(entries, debug, "holdfish.option.axes", config.showAxes, defaults.showAxes,
                v -> config.showAxes = v);
        addBoolean(entries, debug, "holdfish.option.log_render", config.logRenderInfo, defaults.logRenderInfo,
                v -> config.logRenderInfo = v);

        return builder.build();
    }

    private static void addBoolean(ConfigEntryBuilder entries, ConfigCategory category, String key,
                                   boolean value, boolean defaultValue,
                                   java.util.function.Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(Component.translatable(key), value)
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
        addDouble(entries, category, "holdfish.option.rotation_x", transform.rotationX, defaults.rotationX,
                -180, 180, v -> transform.rotationX = v);
        addDouble(entries, category, "holdfish.option.rotation_y", transform.rotationY, defaults.rotationY,
                -180, 180, v -> transform.rotationY = v);
        addDouble(entries, category, "holdfish.option.rotation_z", transform.rotationZ, defaults.rotationZ,
                -180, 180, v -> transform.rotationZ = v);
        addDouble(entries, category, "holdfish.option.scale", transform.scale, defaults.scale,
                0.05, scaleMax, v -> transform.scale = v);
    }

    private static void addDouble(ConfigEntryBuilder entries, ConfigCategory category, String key,
                                  double value, double defaultValue, double min, double max,
                                  java.util.function.Consumer<Double> save) {
        category.addEntry(entries.startDoubleField(Component.translatable(key), value)
                .setDefaultValue(defaultValue).setMin(min).setMax(max).setSaveConsumer(save).build());
    }
}
