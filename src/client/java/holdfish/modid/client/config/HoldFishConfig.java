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
    public int animationMode = 0;
    public boolean showInfo = true;
    public boolean infoOnlyWhileSneaking = false;
    public boolean showItemName = true;
    public boolean showCount = true;
    public boolean showCustomName = true;
    public boolean showEnchantments = false;
    public boolean showDurability = false;
    public boolean showAllComponents = false;
    /** Whether vanilla player nameplates remain visible while the player holds an item. */
    public boolean showNickname = true;
    public boolean showDebug = false;
    public boolean showAnchor = false;
    public boolean showAxes = false;
    public boolean logRenderInfo = false;
    public boolean scaleFishBySize = true;
    public double fishSizeScaleModifier = 0.05;
    public double maxDistance = 32.0;
    /** Maximum rendered width of each information block, in font pixels. */
    public double infoMaxWidth = 120.0;

    /** Existing above-head item transform; also used by the no-animation mode. */
    public Transform item = new Transform(0.2, 1.0, -0.2, 0.0, 0.0, 130.0, 2.0);
    /** Independent transform for the in-front holding modes. */
    public Transform frontItem = new Transform(0.0, 1.25, -0.35, 0.0, 0.0, 0.0, 0.45);
    public Transform info = new Transform(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0);
    public Transform fish = new Transform(0.0, 0.8, 0.0, 0.0, 0.0, 0.0, 1.0);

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

    private static HoldFishConfig defaults() {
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
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            HoldFish.LOGGER.error("Could not save HoldFish configuration", exception);
        }
    }

    private static final Set<String> VANILLA_FISH_ITEMS = Set.of(
            "minecraft:cod",
            "minecraft:cooked_cod",
            "minecraft:salmon",
            "minecraft:cooked_salmon",
            "minecraft:tropical_fish",
            "minecraft:pufferfish",
            "minecraft:cod_bucket",
            "minecraft:salmon_bucket",
            "minecraft:tropical_fish_bucket",
            "minecraft:pufferfish_bucket"
    );

    /** Returns true only for the supported vanilla fish item IDs. */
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
        maxDistance = clamp(maxDistance, 1.0, 128.0);
        infoMaxWidth = clamp(infoMaxWidth, 40.0, 320.0);
        fishSizeScaleModifier = clamp(fishSizeScaleModifier, 0.0, 0.25);
        sanitizeTransform(item, 4.0);
        sanitizeTransform(frontItem, 4.0);
        sanitizeTransform(info, 4.0);
        sanitizeTransform(fish, 8.0);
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
