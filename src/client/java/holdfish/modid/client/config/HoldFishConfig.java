package holdfish.modid.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import holdfish.modid.HoldFish;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Persistent client preferences. */
public final class HoldFishConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("holdfish.json");
    private static HoldFishConfig INSTANCE = defaults();

    public boolean enabled = true;
    public boolean showLocalPlayer = true;
    public boolean showOtherPlayers = true;
    public boolean showItemIcon = true;
    /** 0 = no pose, 1 = front one hand, 2 = front two hands, 3 = above-head two hands. */
    public int animationMode = 1;
    public boolean showInfo = true;
    public boolean infoOnlyWhileSneaking = true;
    public boolean showItemName = true;
    public boolean showCount = true;
    public boolean showCustomName = true;
    public boolean showEnchantments = false;
    public boolean showDurability = false;
    public boolean showAllComponents = false;
    public boolean showNickname = false;
    public boolean showDebug = false;
    public boolean showAnchor = false;
    public boolean showAxes = false;
    public boolean logRenderInfo = false;
    public boolean scaleFishBySize = true;
    public double fishSizeScaleModifier = 0.25;
    public double maxDistance = 32.0;
    public double infoMaxWidth = 120.0;
    public boolean showInventoryCounter = true;
    public boolean showInventoryCounterExtended = false;
    public boolean showSneakInspect = true;
    public InventoryCounterPosition inventoryCounterPosition = InventoryCounterPosition.RIGHT_TOP;

    // Fish decoration master switch and independent effect switches.
    public boolean effectsEnabled = true;
    public boolean effectQualityAura = true;
    public boolean effectQualityHalo = true;
    public boolean effectPriceSparkles = true;
    public boolean effectPriceGlow = true;
    public boolean effectSizeScaling = true;
    public boolean effectMetallicHighlight = true;
    public boolean effectTreasureFragments = true;
    public boolean effectFallingChips = true;
    public double effectChipRandomness = 0.85;
    public double effectChipGravity = 1.0;
    public int effectChipCount = 48;
    public double effectChipSize = 0.055;

    // Render colors are editable hexadecimal RGB values.
    public String effectSilverColor = "#C8D2DF";
    public String effectGoldColor = "#FFD45A";
    public String effectPriceColor = "#FFB52E";

    // Geometry and animation properties, in item-local coordinates.
    public double effectAuraRadius = 0.72;
    public double effectAuraWidth = 0.10;
    public double effectAuraOpacity = 0.38;
    public double effectHaloRadius = 0.66;
    public double effectHaloWidth = 0.025;
    public double effectHaloRotationSpeed = 12.0;
    public double effectSparkleSize = 0.045;
    public int effectSparkleCount = 8;
    public double effectSparkleSpeed = 0.65;
    public double effectFragmentSize = 0.045;
    public int effectFragmentCount = 4;
    public double effectFragmentSpeed = 0.30;
    public double effectHighlightWidth = 0.045;
    public double effectHighlightSpeed = 0.8;
    public double effectSizeMinScale = 0.65;
    public double effectSizeMaxScale = 1.40;

    // Price boundaries for chip-count tiers: 1–5, 6–10, 11–20, 21–30, 31–40, 41–50, 51+.
    public double effectPriceTier5 = 5.0;
    public double effectPriceTier10 = 10.0;
    public double effectPriceTier20 = 20.0;
    public double effectPriceTier30 = 30.0;
    public double effectPriceTier40 = 40.0;
    public double effectPriceTier50 = 50.0;

    public Transform item = new Transform(0.2, 1.0, -0.2, 0.0, 0.0, 130.0, 2.0);
    public Transform frontItem = new Transform(-0.3, 2.0, -0.7, 0.0, 0.0, 180.0, 1.0);
    public Transform info = new Transform(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0);
    public Transform fish = new Transform(0.0, 0.8, 0.0, 0.0, 0.0, 0.0, 1.0);

    public enum InventoryCounterPosition { LEFT_TOP, RIGHT_TOP, LEFT_BOTTOM, RIGHT_BOTTOM }

    public static final class Transform {
        public double x, y, z;
        public double rotationX, rotationY, rotationZ;
        public double scale;

        public Transform(double x, double y, double z, double rotationX, double rotationY,
                         double rotationZ, double scale) {
            this.x = x; this.y = y; this.z = z;
            this.rotationX = rotationX; this.rotationY = rotationY; this.rotationZ = rotationZ;
            this.scale = scale;
        }
    }

    static HoldFishConfig defaults() {
        return new HoldFishConfig();
    }

    public static HoldFishConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                HoldFishConfig loaded = GSON.fromJson(Files.readString(FILE), HoldFishConfig.class);
                if (loaded != null) INSTANCE = loaded;
            } else {
                save();
            }
            INSTANCE.sanitize();
        } catch (Exception exception) {
            HoldFish.LOGGER.error("Could not load HoldFish configuration; using defaults", exception);
            INSTANCE = defaults();
        }
    }

    public static void save() {
        try {
            INSTANCE.sanitize();
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            HoldFish.LOGGER.error("Could not save HoldFish configuration", exception);
        }
    }

    private static final Set<String> VANILLA_FISH_ITEMS = Set.of(
            "minecraft:cod", "minecraft:cooked_cod", "minecraft:salmon", "minecraft:cooked_salmon",
            "minecraft:tropical_fish", "minecraft:pufferfish", "minecraft:cod_bucket",
            "minecraft:salmon_bucket", "minecraft:tropical_fish_bucket", "minecraft:pufferfish_bucket"
    );

    public boolean isAnimationItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return VANILLA_FISH_ITEMS.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public static void reset() {
        INSTANCE = defaults();
        save();
    }

    private void sanitize() {
        animationMode = Math.max(0, Math.min(3, animationMode));
        if (item == null) item = defaults().item;
        if (frontItem == null) frontItem = defaults().frontItem;
        if (info == null) info = defaults().info;
        if (fish == null) fish = defaults().fish;
        if (inventoryCounterPosition == null) inventoryCounterPosition = InventoryCounterPosition.RIGHT_TOP;
        maxDistance = clamp(maxDistance, 1.0, 128.0);
        infoMaxWidth = clamp(infoMaxWidth, 40.0, 320.0);
        fishSizeScaleModifier = clamp(fishSizeScaleModifier, 0.0, 0.25);
        effectAuraRadius = clamp(effectAuraRadius, 0.1, 3.0);
        effectAuraWidth = clamp(effectAuraWidth, 0.005, 0.5);
        effectAuraOpacity = clamp(effectAuraOpacity, 0.0, 1.0);
        effectHaloRadius = clamp(effectHaloRadius, 0.1, 3.0);
        effectHaloWidth = clamp(effectHaloWidth, 0.003, 0.2);
        effectHaloRotationSpeed = clamp(effectHaloRotationSpeed, -180.0, 180.0);
        effectSparkleSize = clamp(effectSparkleSize, 0.005, 0.25);
        effectSparkleCount = (int) clamp(effectSparkleCount, 0, 24);
        effectSparkleSpeed = clamp(effectSparkleSpeed, 0.0, 5.0);
        effectFragmentSize = clamp(effectFragmentSize, 0.005, 0.25);
        effectFragmentCount = (int) clamp(effectFragmentCount, 0, 16);
        effectFragmentSpeed = clamp(effectFragmentSpeed, 0.0, 5.0);
        effectChipRandomness = clamp(effectChipRandomness, 0.0, 2.0);
        effectChipGravity = clamp(effectChipGravity, 0.1, 3.0);
        effectChipCount = (int) clamp(effectChipCount, 0, 64);
        effectChipSize = clamp(effectChipSize, 0.005, 0.25);
        effectHighlightWidth = clamp(effectHighlightWidth, 0.005, 0.25);
        effectHighlightSpeed = clamp(effectHighlightSpeed, 0.0, 5.0);
        effectSizeMinScale = clamp(effectSizeMinScale, 0.1, 2.0);
        effectSizeMaxScale = clamp(effectSizeMaxScale, effectSizeMinScale, 3.0);
        effectPriceTier5 = clamp(effectPriceTier5, 0.01, 1000000.0);
        effectPriceTier10 = clamp(effectPriceTier10, effectPriceTier5, 1000000.0);
        effectPriceTier20 = clamp(effectPriceTier20, effectPriceTier10, 1000000.0);
        effectPriceTier30 = clamp(effectPriceTier30, effectPriceTier20, 1000000.0);
        effectPriceTier40 = clamp(effectPriceTier40, effectPriceTier30, 1000000.0);
        effectPriceTier50 = clamp(effectPriceTier50, effectPriceTier40, 1000000.0);
        effectSilverColor = validColor(effectSilverColor, "#C8D2DF");
        effectGoldColor = validColor(effectGoldColor, "#FFD45A");
        effectPriceColor = validColor(effectPriceColor, "#FFB52E");
        sanitizeTransform(item, 4.0);
        sanitizeTransform(frontItem, 4.0);
        sanitizeTransform(info, 4.0);
        sanitizeTransform(fish, 8.0);
    }

    private static String validColor(String value, String fallback) {
        return value != null && value.matches("#[0-9a-fA-F]{6}") ? value.toUpperCase(java.util.Locale.ROOT) : fallback;
    }

    private static void sanitizeTransform(Transform transform, double scaleMax) {
        transform.scale = clamp(transform.scale, 0.05, scaleMax);
        transform.x = clamp(transform.x, -4.0, 4.0);
        transform.y = clamp(transform.y, -8.0, 8.0);
        transform.z = clamp(transform.z, -4.0, 4.0);
        transform.rotationX = clamp(transform.rotationX, -180.0, 180.0);
        transform.rotationY = clamp(transform.rotationY, -180.0, 180.0);
        transform.rotationZ = clamp(transform.rotationZ, -180.0, 180.0);
    }

    private static double clamp(double value, double min, double max) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }
}
