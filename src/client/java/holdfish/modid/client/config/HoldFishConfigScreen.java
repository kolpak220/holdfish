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
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("HoldFish Settings"))
                .setSavingRunnable(HoldFishConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory display = builder.getOrCreateCategory(Component.literal("Display"));
        addBoolean(entries, display, "Enable HoldFish", config.enabled, v -> config.enabled = v, true);
        addBoolean(entries, display, "Show item icon", config.showItemIcon, v -> config.showItemIcon = v, true);
        display.addEntry(entries.startIntField(Component.literal("Holding mode (0=None, 1=Front one hand, 2=Front two hands, 3=Above head two hands)"), config.animationMode)
                .setDefaultValue(0).setMin(0).setMax(3)
                .setSaveConsumer(v -> config.animationMode = v).build());
        display.addEntry(entries.startStrField(Component.literal("Animation item pool (comma/newline-separated IDs)"), config.animationItemPool)
                .setDefaultValue("*")
                .setSaveConsumer(v -> config.animationItemPool = v).build());
        display.addEntry(entries.startBooleanToggle(Component.literal("Require fish metadata (CustomFishing)"), config.requireFishMetadata)
                .setDefaultValue(true).setSaveConsumer(v -> config.requireFishMetadata = v).build());
        display.addEntry(entries.startTextDescription(Component.literal(
                "Default pool: * (all recognized fish). With fish metadata required, every item containing CustomFishing data can trigger the arm pose, regardless of its Minecraft base item. Replace * with specific registry IDs to narrow the pool."
        )).build());
        display.addEntry(entries.startTextDescription(Component.literal(
                "Full config backup: press F8 to export all settings to config/holdfish-export.json; press F9 to import that file. You can rebind both keys in Controls."
        )).build());
        display.addEntry(entries.startDoubleField(Component.literal("Maximum distance"), config.maxDistance)
                .setDefaultValue(32.0).setMin(1.0).setMax(128.0)
                .setSaveConsumer(v -> config.maxDistance = v).build());

        ConfigCategory information = builder.getOrCreateCategory(Component.literal("Information"));
        addBoolean(entries, information, "Enable custom information display", config.showInfo,
                v -> config.showInfo = v, true);
        addBoolean(entries, information, "Show information only while sneaking", config.infoOnlyWhileSneaking,
                v -> config.infoOnlyWhileSneaking = v, false);
        addBoolean(entries, information, "Show player nickname while holding", config.showNickname,
                v -> config.showNickname = v, true);
        addBoolean(entries, information, "Show item name", config.showItemName, v -> config.showItemName = v, true);
        addBoolean(entries, information, "Use custom item name", config.showCustomName, v -> config.showCustomName = v, true);
        addBoolean(entries, information, "Show stack count", config.showCount, v -> config.showCount = v, true);
        addBoolean(entries, information, "Show enchantments", config.showEnchantments, v -> config.showEnchantments = v, false);
        addBoolean(entries, information, "Show durability", config.showDurability, v -> config.showDurability = v, false);
        addBoolean(entries, information, "Show all item components", config.showAllComponents,
                v -> config.showAllComponents = v, false);

        ConfigCategory fishSettings = builder.getOrCreateCategory(Component.literal("Fish"));
        addBoolean(entries, fishSettings, "Scale fish according to size", config.scaleFishBySize,
                v -> config.scaleFishBySize = v, true);
        addDouble(entries, fishSettings, "Scale change per centimeter", config.fishSizeScaleModifier,
                0.0, 0.25, v -> config.fishSizeScaleModifier = v);
        fishSettings.addEntry(entries.startTextDescription(
                Component.literal("5 cm is the neutral size. Larger fish grow and smaller fish shrink; the result is clamped between 0.5x and 2.5x.")
        ).build());

        addTransform(builder, entries, "Item transform (above head)", config.item, 4.0);
        addTransform(builder, entries, "Item transform (in front)", config.frontItem, 4.0);
        ConfigCategory infoLayout = builder.getOrCreateCategory(Component.literal("Information layout"));
        addDouble(entries, infoLayout, "Maximum block width (pixels)", config.infoMaxWidth, 40, 320, v -> config.infoMaxWidth = v);
        addPosition(builder, entries, "Information position", config.info);
        addTransform(builder, entries, "Fish transform (future)", config.fish, 8.0);

        ConfigCategory debug = builder.getOrCreateCategory(Component.literal("Debug"));
        addBoolean(entries, debug, "Show debug information", config.showDebug, v -> config.showDebug = v, false);
        addBoolean(entries, debug, "Show anchor marker", config.showAnchor, v -> config.showAnchor = v, false);
        addBoolean(entries, debug, "Show coordinate axes", config.showAxes, v -> config.showAxes = v, false);
        addBoolean(entries, debug, "Log render information", config.logRenderInfo, v -> config.logRenderInfo = v, false);

        return builder.build();
    }

    private static void addBoolean(ConfigEntryBuilder entries, ConfigCategory category, String label,
                                   boolean value, java.util.function.Consumer<Boolean> save, boolean defaultValue) {
        category.addEntry(entries.startBooleanToggle(Component.literal(label), value)
                .setDefaultValue(defaultValue).setSaveConsumer(save).build());
    }

    private static void addPosition(ConfigBuilder builder, ConfigEntryBuilder entries, String title,
                                    HoldFishConfig.Transform transform) {
        ConfigCategory category = builder.getOrCreateCategory(Component.literal(title));
        addDouble(entries, category, "Position X", transform.x, -4, 4, v -> transform.x = v);
        addDouble(entries, category, "Position Y", transform.y, -8, 8, v -> transform.y = v);
        addDouble(entries, category, "Position Z", transform.z, -4, 4, v -> transform.z = v);
    }

    private static void addTransform(ConfigBuilder builder, ConfigEntryBuilder entries, String title,
                                     HoldFishConfig.Transform transform, double scaleMax) {
        ConfigCategory category = builder.getOrCreateCategory(Component.literal(title));
        addPosition(builder, entries, title, transform);
        addDouble(entries, category, "Rotation X", transform.rotationX, -180, 180, v -> transform.rotationX = v);
        addDouble(entries, category, "Rotation Y", transform.rotationY, -180, 180, v -> transform.rotationY = v);
        addDouble(entries, category, "Rotation Z", transform.rotationZ, -180, 180, v -> transform.rotationZ = v);
        addDouble(entries, category, "Scale", transform.scale, 0.05, scaleMax, v -> transform.scale = v);
    }

    private static void addDouble(ConfigEntryBuilder entries, ConfigCategory category, String label,
                                   double value, double min, double max,
                                   java.util.function.Consumer<Double> save) {
        category.addEntry(entries.startDoubleField(Component.literal(label), value)
                .setDefaultValue(value).setMin(min).setMax(max).setSaveConsumer(save).build());
    }
}
