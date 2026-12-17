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
        display.addEntry(entries.startBooleanToggle(Component.literal("Enable HoldFish"), config.enabled)
                .setDefaultValue(true).setSaveConsumer(v -> config.enabled = v).build());
        display.addEntry(entries.startBooleanToggle(Component.literal("Show above yourself"), config.showLocalPlayer)
                .setDefaultValue(true).setSaveConsumer(v -> config.showLocalPlayer = v).build());
        display.addEntry(entries.startBooleanToggle(Component.literal("Show above other players"), config.showOtherPlayers)
                .setDefaultValue(true).setSaveConsumer(v -> config.showOtherPlayers = v).build());
        display.addEntry(entries.startBooleanToggle(Component.literal("Show item icon"), config.showItemIcon)
                .setDefaultValue(true).setSaveConsumer(v -> config.showItemIcon = v).build());
        display.addEntry(entries.startDoubleField(Component.literal("Maximum distance"), config.maxDistance)
                .setDefaultValue(32.0).setMin(1.0).setMax(128.0)
                .setSaveConsumer(v -> config.maxDistance = v).build());

        ConfigCategory information = builder.getOrCreateCategory(Component.literal("Information"));
        information.addEntry(entries.startBooleanToggle(Component.literal("Show item name"), config.showItemName)
                .setDefaultValue(true).setSaveConsumer(v -> config.showItemName = v).build());
        information.addEntry(entries.startBooleanToggle(Component.literal("Show stack count"), config.showCount)
                .setDefaultValue(true).setSaveConsumer(v -> config.showCount = v).build());
        information.addEntry(entries.startBooleanToggle(Component.literal("Prefer custom item name"), config.showCustomName)
                .setDefaultValue(true).setSaveConsumer(v -> config.showCustomName = v).build());
        information.addEntry(entries.startBooleanToggle(Component.literal("Show enchantments"), config.showEnchantments)
                .setDefaultValue(false).setSaveConsumer(v -> config.showEnchantments = v).build());
        information.addEntry(entries.startBooleanToggle(Component.literal("Show durability"), config.showDurability)
                .setDefaultValue(false).setSaveConsumer(v -> config.showDurability = v).build());
        information.addEntry(entries.startBooleanToggle(Component.literal("Show player nickname"), config.showNickname)
                .setDefaultValue(false).setSaveConsumer(v -> config.showNickname = v).build());

        addTransform(builder, entries, "Item transform", config.item, 4.0);
        addTransform(builder, entries, "Fish transform (future)", config.fish, 8.0);

        ConfigCategory debug = builder.getOrCreateCategory(Component.literal("Debug"));
        debug.addEntry(entries.startBooleanToggle(Component.literal("Enable debug overlay"), config.showDebug)
                .setDefaultValue(false).setSaveConsumer(v -> config.showDebug = v).build());
        debug.addEntry(entries.startBooleanToggle(Component.literal("Show render anchor"), config.showAnchor)
                .setDefaultValue(false).setSaveConsumer(v -> config.showAnchor = v).build());
        debug.addEntry(entries.startBooleanToggle(Component.literal("Show position axes"), config.showAxes)
                .setDefaultValue(false).setSaveConsumer(v -> config.showAxes = v).build());
        debug.addEntry(entries.startBooleanToggle(Component.literal("Log render information"), config.logRenderInfo)
                .setDefaultValue(false).setSaveConsumer(v -> config.logRenderInfo = v).build());

        return builder.build();
    }

    private static void addTransform(ConfigBuilder builder, ConfigEntryBuilder entries, String title,
                                     HoldFishConfig.Transform transform, double scaleMax) {
        ConfigCategory category = builder.getOrCreateCategory(Component.literal(title));
        addDouble(entries, category, "Position X", transform.x, -4, 4, v -> transform.x = v);
        addDouble(entries, category, "Position Y", transform.y, -4, 8, v -> transform.y = v);
        addDouble(entries, category, "Position Z", transform.z, -4, 4, v -> transform.z = v);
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
