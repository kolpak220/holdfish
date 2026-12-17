package holdfish.modid.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import holdfish.modid.HoldFish;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client preferences. Item and future fish transforms are intentionally independent. */
public final class HoldFishConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("holdfish.json");
    private static HoldFishConfig INSTANCE = defaults();

    public boolean enabled = true;
    public boolean showLocalPlayer = true;
    public boolean showOtherPlayers = true;
    public boolean showItemIcon = true;
    public boolean showItemName = true;
    public boolean showCount = true;
    public boolean showCustomName = true;
    public boolean showEnchantments = false;
    public boolean showDurability = false;
    public boolean showNickname = false;
    public boolean showDebug = false;
    public boolean showAnchor = false;
    public boolean showAxes = false;
    public boolean logRenderInfo = false;
    public double maxDistance = 32.0;

    public Transform item = new Transform(0.0, 0.55, 0.0, 0.0, 0.0, 0.0, 0.45);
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

    public static void reset() {
        INSTANCE = defaults();
        save();
    }

    private void sanitize() {
        if (item == null) item = defaults().item;
        if (fish == null) fish = defaults().fish;
        maxDistance = clamp(maxDistance, 1.0, 128.0);
        item.scale = clamp(item.scale, 0.05, 4.0);
        fish.scale = clamp(fish.scale, 0.05, 8.0);
        item.x = clamp(item.x, -4.0, 4.0);
        item.y = clamp(item.y, -4.0, 8.0);
        item.z = clamp(item.z, -4.0, 4.0);
        fish.x = clamp(fish.x, -4.0, 4.0);
        fish.y = clamp(fish.y, -4.0, 8.0);
        fish.z = clamp(fish.z, -4.0, 4.0);
    }

    private static double clamp(double value, double min, double max) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }
}
