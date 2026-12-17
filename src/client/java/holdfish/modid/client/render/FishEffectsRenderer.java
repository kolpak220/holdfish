package holdfish.modid.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Minecraft-style dropped-loot effect: small voxel chips break away from the fish,
 * tumble under gravity, and inherit the fish quality as a metallic glow tint.
 */
public final class FishEffectsRenderer {
    private static final double TAU = Math.PI * 2.0;
    private static final double CHIP_LIFETIME = 2.15;

    private FishEffectsRenderer() {}

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector,
                              FishItemData fish, HoldFishConfig config) {
        if (!config.effectsEnabled || fish == null || !config.effectFallingChips) return;

        int quality = qualityTier(fish.quality());
        int price = priceTier(fish.price(), config);
        if (price == 0) return;

        int silver = parseColor(config.effectSilverColor, 0xC8D2DF);
        int gold = parseColor(config.effectGoldColor, 0xFFD45A);
        int priceColor = parseColor(config.effectPriceColor, 0xD99A42);
        int qualityColor = quality == 1 ? silver : quality == 2 ? gold : 0xFFFFFF;

        double sizeScale = 1.0;
        if (config.effectSizeScaling && fish.size() != null && Float.isFinite(fish.size())) {
            double normalized = clamp((fish.size() - 1.0) / 99.0, 0.0, 1.0);
            sizeScale = lerp(config.effectSizeMinScale, config.effectSizeMaxScale, normalized);
        }
        final double effectScale = sizeScale;
        final double time = System.nanoTime() / 1_000_000_000.0;

        // A stable seed gives each fish its own random chip layout without flickering every frame.
        long seed = mix64(fish.id().hashCode() * 0x9E3779B97F4A7C15L
                ^ Double.doubleToLongBits(fish.price() == null ? 0.0 : fish.price())
                ^ Float.floatToIntBits(fish.size() == null ? 0.0f : fish.size())
                ^ (long) quality * 0xD1B54A32D192ED03L);
        int chipCount = chipCountForTier(price, config.effectChipCount, seed);
        double chipScale = config.effectChipSize * effectScale;
        double gravity = config.effectChipGravity;
        double randomness = config.effectChipRandomness;

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            for (int i = 0; i < chipCount; i++) {
                long baseChipSeed = mix64(seed + i * 0x9E3779B97F4A7C15L);
                double phaseOffset = random01(baseChipSeed);
                double cyclePosition = time / CHIP_LIFETIME + phaseOffset;
                long cycle = (long) Math.floor(cyclePosition);
                double age = (cyclePosition - Math.floor(cyclePosition)) * CHIP_LIFETIME;
                long chipSeed = mix64(baseChipSeed ^ (cycle * 0xD1B54A32D192ED03L));
                double r1=random01(chipSeed+1), r2=random01(chipSeed+2), r3=random01(chipSeed+3), r4=random01(chipSeed+4);
                double r5=random01(chipSeed+5), r6=random01(chipSeed+6), r7=random01(chipSeed+7), r8=random01(chipSeed+8);
                double angle=r1*TAU, spread=(0.25+r2*0.75)*randomness, launchRadius=0.08+r3*0.24;
                double startX=Math.cos(angle)*launchRadius, startY=(r4-0.35)*0.30, startZ=Math.sin(angle)*launchRadius;
                double velocityX=(Math.cos(angle)*(0.10+r5*0.34)+(r6-0.5)*0.48)*spread;
                double velocityY=(0.16+r7*0.62)*spread;
                double velocityZ=(Math.sin(angle)*(0.10+r8*0.34)+(random01(chipSeed+9)-0.5)*0.48)*spread;
                double x=startX+velocityX*age+Math.sin(age*(2.1+r7*2.0)+r1*TAU)*0.035;
                double y=startY+velocityY*age-0.5*0.62*gravity*age*age;
                double z=startZ+velocityZ*age+Math.cos(age*(1.7+r5)+r2*TAU)*0.035;
                double width=chipScale*(0.50+r2*1.05), height=chipScale*(0.45+r3*1.10), depth=chipScale*(0.40+r4*0.95);
                double rotationX=age*(2.2+r5*8.0)+r1*TAU, rotationY=age*(2.8+r6*9.0)+r2*TAU, rotationZ=age*(1.8+r7*7.0)+r3*TAU;
                float fadeIn=(float)clamp(age/0.10,0.0,1.0), fadeOut=(float)clamp((CHIP_LIFETIME-age)/0.34,0.0,1.0);
                float alpha=Math.min(fadeIn,fadeOut)*(float)(0.82+0.18*r8);
                if(alpha<=0.01f) continue;
                int chipColor=varyColor(priceColor,0.76+r8*0.42);
                emitVoxelChip(buffer,pose,x,y,z,width,height,depth,rotationX,rotationY,rotationZ,chipColor,qualityColor,quality>0,alpha,(float)(0.18+0.24*r6));
            }
        });
    }

    private static int chipCountForTier(int tier, int configuredMaximum) {
        int[] counts = {0, 8, 14, 22, 30, 38, 48};
        return Math.min(Math.max(0, configuredMaximum), counts[Math.min(6, tier)]);
    }

    private static void emitVoxelChip(VertexConsumer buffer, PoseStack.Pose pose,
            double cx, double cy, double cz, double sx, double sy, double sz,
            double rx, double ry, double rz, int baseColor, int qualityColor,
            boolean glowing, float alpha, float glowStrength) {
        double[][] faces = {
            {-1,-1,-1,  1,-1,-1,  1, 1,-1, -1, 1,-1},
            { 1,-1, 1, -1,-1, 1, -1, 1, 1,  1, 1, 1},
            {-1,-1, 1, -1,-1,-1, -1, 1,-1, -1, 1, 1},
            { 1,-1,-1,  1,-1, 1,  1, 1, 1,  1, 1,-1},
            {-1, 1,-1,  1, 1,-1,  1, 1, 1, -1, 1, 1},
            {-1,-1, 1,  1,-1, 1,  1,-1,-1, -1,-1,-1}
        };
        double[] shade = {0.72, 0.88, 0.62, 0.96, 1.18, 0.52};
        for (int face = 0; face < faces.length; face++) {
            double[] v = faces[face];
            double[] a = rotate(v[0]*sx, v[1]*sy, v[2]*sz, rx, ry, rz);
            double[] b = rotate(v[3]*sx, v[4]*sy, v[5]*sz, rx, ry, rz);
            double[] c = rotate(v[6]*sx, v[7]*sy, v[8]*sz, rx, ry, rz);
            double[] d = rotate(v[9]*sx, v[10]*sy, v[11]*sz, rx, ry, rz);
            int faceColor = varyColor(baseColor, shade[face]);
            if (glowing && (face == 0 || face == 3 || face == 4)) {
                faceColor = blend(faceColor, qualityColor, glowStrength);
            }
            emitQuad(buffer, pose,
                    cx+a[0], cy+a[1], cz+a[2], cx+b[0], cy+b[1], cz+b[2],
                    cx+c[0], cy+c[1], cz+c[2], cx+d[0], cy+d[1], cz+d[2],
                    faceColor, alpha);
        }

        // Tiny bright pixel on one corner sells the enchanted/valuable loot glint.
        if (glowing && glowStrength > 0.05f) {
            double[] glint = rotate(sx * 0.65, sy * 0.68, sz * 0.65, rx, ry, rz);
            double g = Math.min(sx, Math.min(sy, sz)) * 0.22;
            emitQuad(buffer, pose,
                    cx+glint[0]-g, cy+glint[1], cz+glint[2],
                    cx+glint[0], cy+glint[1]+g, cz+glint[2],
                    cx+glint[0]+g, cy+glint[1], cz+glint[2],
                    cx+glint[0], cy+glint[1]-g, cz+glint[2],
                    qualityColor, alpha * glowStrength);
        }
    }

    private static double[] rotate(double x, double y, double z, double rx, double ry, double rz) {
        double cy = Math.cos(ry), sy = Math.sin(ry);
        double x1 = x * cy + z * sy;
        double z1 = -x * sy + z * cy;
        double cx = Math.cos(rx), sx = Math.sin(rx);
        double y2 = y * cx - z1 * sx;
        double z2 = y * sx + z1 * cx;
        double cz = Math.cos(rz), sz = Math.sin(rz);
        return new double[]{x1 * cz - y2 * sz, x1 * sz + y2 * cz, z2};
    }

    private static void emitQuad(VertexConsumer buffer, PoseStack.Pose pose,
            double x0, double y0, double z0, double x1, double y1, double z1,
            double x2, double y2, double z2, double x3, double y3, double z3,
            int color, float alpha) {
        float r = ((color >> 16) & 255) / 255.0f;
        float g = ((color >> 8) & 255) / 255.0f;
        float b = (color & 255) / 255.0f;
        float a = clamp(alpha, 0.0f, 0.99f);
        buffer.addVertex(pose, (float)x0, (float)y0, (float)z0).setColor(r, g, b, a);
        buffer.addVertex(pose, (float)x1, (float)y1, (float)z1).setColor(r, g, b, a);
        buffer.addVertex(pose, (float)x2, (float)y2, (float)z2).setColor(r, g, b, a);
        buffer.addVertex(pose, (float)x3, (float)y3, (float)z3).setColor(r, g, b, a);
    }

    private static int qualityTier(String quality) {
        if (quality == null) return 0;
        String normalized = quality.toLowerCase(java.util.Locale.ROOT);
        if (normalized.contains("превосходного") || normalized.contains("exceptional")
                || normalized.contains("excellent")) return 2;
        if (normalized.contains("высокого") || normalized.contains("high")
                || normalized.contains("superior")) return 1;
        return 0;
    }

    /** Seven price bands: 1–5, 6–10, 11–20, 21–30, 31–40, 41–50, and 51+. */
    private static int priceTier(Double price, HoldFishConfig config) {
        if (price == null || !Double.isFinite(price) || price < 1.0) return 0;
        if (price <= config.effectPriceTier5) return 1;
        if (price <= config.effectPriceTier10) return 2;
        if (price <= config.effectPriceTier20) return 3;
        if (price <= config.effectPriceTier30) return 4;
        if (price <= config.effectPriceTier40) return 5;
        if (price <= config.effectPriceTier50) return 6;
        return 7;
    }

    private static int chipCountForTier(int tier, int configuredMaximum, long seed) {
        int[] minimum = {0, 2, 5, 8, 14, 20, 26, 34};
        int[] maximum = {0, 3, 6, 12, 18, 24, 32, 40};
        if (tier <= 0 || tier >= minimum.length) return 0;
        int range = maximum[tier] - minimum[tier] + 1;
        int randomCount = minimum[tier] + (int) (random01(mix64(seed ^ 0xA0761D6478BD642FL)) * range);
        return Math.min(Math.max(0, configuredMaximum), randomCount);
    }

    private static int varyColor(int color, double factor) {
        int r = (int) clamp(((color >> 16) & 255) * factor, 0, 255);
        int g = (int) clamp(((color >> 8) & 255) * factor, 0, 255);
        int b = (int) clamp((color & 255) * factor, 0, 255);
        return (r << 16) | (g << 8) | b;
    }

    private static int blend(int a, int b, double amount) {
        double t = clamp(amount, 0.0, 1.0);
        int r = (int) lerp((a >> 16) & 255, (b >> 16) & 255, t);
        int g = (int) lerp((a >> 8) & 255, (b >> 8) & 255, t);
        int bl = (int) lerp(a & 255, b & 255, t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int parseColor(String value, int fallback) {
        try {
            return value != null && value.matches("#[0-9a-fA-F]{6}")
                    ? Integer.parseInt(value.substring(1), 16) : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static double random01(long value) {
        return (mix64(value) >>> 11) * 0x1.0p-53;
    }

    private static double fract(double value) { return value - Math.floor(value); }
    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
    private static float clamp(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }
}
