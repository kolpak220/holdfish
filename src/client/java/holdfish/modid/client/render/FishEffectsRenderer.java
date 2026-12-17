package holdfish.modid.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Static, camera-facing decoration geometry for the fish item. */
public final class FishEffectsRenderer {
    private static final double TAU = Math.PI * 2.0;
    private static final int RING_SEGMENTS = 48;

    private FishEffectsRenderer() {}

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector,
                              FishItemData fish, HoldFishConfig config) {
        if (!config.effectsEnabled || fish == null) return;

        int quality = qualityTier(fish.quality());
        int priceTier = priceTier(fish.price(), config);
        if (quality == 0 && priceTier == 0) return;

        int silver = parseColor(config.effectSilverColor, 0xC8D2DF);
        int gold = parseColor(config.effectGoldColor, 0xFFD45A);
        int priceGold = parseColor(config.effectPriceColor, 0xFFB52E);
        int qualityColor = quality == 1 ? silver : gold;

        double sizeScale = 1.0;
        if (config.effectSizeScaling && fish.size() != null && Float.isFinite(fish.size())) {
            double normalized = clamp((fish.size() - 1.0) / 99.0, 0.0, 1.0);
            sizeScale = lerp(config.effectSizeMinScale, config.effectSizeMaxScale, normalized);
        }

        final double scale = sizeScale;
        final double time = System.nanoTime() / 1_000_000_000.0;
        final int q = quality;
        final int p = priceTier;
        final int qColor = qualityColor;
        final int pColor = priceGold;
        final double auraRadius = config.effectAuraRadius * scale;
        final double auraWidth = config.effectAuraWidth * scale;
        final double auraOpacity = config.effectAuraOpacity;
        final double haloRadius = config.effectHaloRadius * scale;
        final double haloWidth = config.effectHaloWidth * scale;
        final double haloAngle = time * Math.toRadians(config.effectHaloRotationSpeed);
        final int sparkleCount = config.effectPriceSparkles
                ? Math.min(config.effectSparkleCount, switch (priceTier) {
                    case 1 -> 1; case 2 -> 2; case 3 -> 3; case 4 -> 5; case 5 -> 8; default -> 0;
                }) : 0;
        final double sparkleSize = config.effectSparkleSize * scale;
        final double sparkleSpeed = config.effectSparkleSpeed;
        final int fragmentCount = config.effectTreasureFragments && priceTier >= 5
                ? config.effectFragmentCount : 0;
        final double fragmentSize = config.effectFragmentSize * scale;
        final double fragmentSpeed = config.effectFragmentSpeed;
        final double highlightWidth = config.effectHighlightWidth * scale;
        final double highlightSpeed = config.effectHighlightSpeed;
        final boolean drawAura = config.effectQualityAura && q > 0;
        final boolean drawHalo = (config.effectQualityHalo && q > 0)
                || (config.effectPriceGlow && p >= 4);
        final boolean drawPriceGlow = config.effectPriceGlow && p >= 3;
        final boolean drawHighlight = config.effectMetallicHighlight && q > 0;

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            // Quality aura: layered additive rings, not an animated fish model.
            if (drawAura) {
                for (int layer = 0; layer < 3; layer++) {
                    double radius = auraRadius * (0.82 + layer * 0.13);
                    double width = auraWidth * (1.0 + layer * 0.35);
                    float alpha = (float) (auraOpacity * (0.42 - layer * 0.10));
                    emitRing(buffer, pose, radius, width, qColor, alpha, time * 0.08 + layer * 0.12);
                }
            }

            // Price adds warm gold light independently of the quality color.
            if (drawPriceGlow) {
                double strength = 0.45 + Math.min(0.45, (p - 3) * 0.16);
                emitRing(buffer, pose, auraRadius * 1.12, auraWidth * 0.75,
                        pColor, (float) (auraOpacity * strength), -time * 0.10);
            }

            // Quality halo: silver gets one ring; gold gets two.
            if (drawHalo) {
                emitRing(buffer, pose, haloRadius, haloWidth, q > 0 ? qColor : pColor,
                        0.95f, haloAngle);
                if (q == 2 || p >= 5) {
                    emitRing(buffer, pose, haloRadius * 1.12, haloWidth * 0.72,
                            q == 2 ? qColor : pColor, 0.78f, -haloAngle * 0.72 + 0.4);
                }
            }

            // Price sparkles are deterministic local sprites, so no per-frame particle spawning.
            for (int i = 0; i < sparkleCount; i++) {
                double phase = time * sparkleSpeed + (TAU * i / Math.max(1, sparkleCount));
                double orbit = haloRadius * (1.08 + 0.12 * Math.sin(time * 1.7 + i));
                double x = Math.cos(phase) * orbit;
                double y = Math.sin(phase * 1.17) * orbit * 0.72;
                double pulse = 0.55 + 0.45 * Math.sin(time * 3.0 + i * 1.7);
                emitSparkle(buffer, pose, x, y, -0.16,
                        sparkleSize * (0.65 + pulse * 0.55), pColor, (float) pulse);
            }

            // High-value treasure fragments: small diamonds orbiting the static item.
            for (int i = 0; i < fragmentCount; i++) {
                double phase = -time * fragmentSpeed + TAU * i / Math.max(1, fragmentCount);
                double radius = auraRadius * 1.18;
                double x = Math.cos(phase) * radius;
                double y = Math.sin(phase) * radius * 0.78;
                emitDiamond(buffer, pose, x, y, -0.19, fragmentSize, pColor, 0.95f);
            }

            // A narrow moving highlight across the item silhouette.
            if (drawHighlight) {
                double sweep = (time * highlightSpeed % 2.0) - 1.0;
                double x = sweep * 0.58;
                emitQuad(buffer, pose,
                        x - highlightWidth, -0.48, -0.22,
                        x + highlightWidth, -0.48, -0.22,
                        x + highlightWidth + 0.22, 0.48, -0.22,
                        x - highlightWidth + 0.22, 0.48, -0.22,
                        qColor, 0.28f);
            }
        });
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

    private static int priceTier(Double price, HoldFishConfig config) {
        if (price == null || !Double.isFinite(price)) return 0;
        if (price >= config.effectPriceTier50) return 5;
        if (price >= config.effectPriceTier40) return 4;
        if (price >= config.effectPriceTier30) return 3;
        if (price >= config.effectPriceTier20) return 2;
        if (price >= config.effectPriceTier10) return 1;
        return 0;
    }

    private static void emitRing(VertexConsumer buffer, PoseStack.Pose pose, double radius,
                                 double width, int color, float alpha, double rotation) {
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double a0 = TAU * i / RING_SEGMENTS + rotation;
            double a1 = TAU * (i + 1) / RING_SEGMENTS + rotation;
            double inner = radius - width * 0.5;
            double outer = radius + width * 0.5;
            emitQuad(buffer, pose,
                    Math.cos(a0) * inner, Math.sin(a0) * inner, 0.12,
                    Math.cos(a0) * outer, Math.sin(a0) * outer, 0.12,
                    Math.cos(a1) * outer, Math.sin(a1) * outer, 0.12,
                    Math.cos(a1) * inner, Math.sin(a1) * inner, 0.12,
                    color, alpha);
        }
    }

    private static void emitSparkle(VertexConsumer buffer, PoseStack.Pose pose, double x, double y,
                                    double z, double size, int color, float alpha) {
        emitDiamond(buffer, pose, x, y, z, size, color, alpha);
        emitQuad(buffer, pose, x - size * 0.18, y - size * 1.45, z - 0.001,
                x + size * 0.18, y - size * 1.45, z - 0.001,
                x + size * 0.18, y + size * 1.45, z - 0.001,
                x - size * 0.18, y + size * 1.45, z - 0.001, color, alpha * 0.75f);
    }

    private static void emitDiamond(VertexConsumer buffer, PoseStack.Pose pose, double x, double y,
                                    double z, double size, int color, float alpha) {
        emitQuad(buffer, pose, x, y + size, z, x + size * 0.62, y, z,
                x, y - size, z, x - size * 0.62, y, z, color, alpha);
    }

    private static void emitQuad(VertexConsumer buffer, PoseStack.Pose pose,
                                 double x0, double y0, double z0, double x1, double y1, double z1,
                                 double x2, double y2, double z2, double x3, double y3, double z3,
                                 int color, float alpha) {
        float r = ((color >> 16) & 255) / 255.0f;
        float g = ((color >> 8) & 255) / 255.0f;
        float b = (color & 255) / 255.0f;
        float a = clamp((float) alpha, 0.0f, 0.99f);
        vertex(buffer, pose, x0, y0, z0, r, g, b, a);
        vertex(buffer, pose, x1, y1, z1, r, g, b, a);
        vertex(buffer, pose, x2, y2, z2, r, g, b, a);
        vertex(buffer, pose, x3, y3, z3, r, g, b, a);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose,
                               double x, double y, double z, float r, float g, float b, float a) {
        buffer.addVertex(pose, (float) x, (float) y, (float) z).setColor(r, g, b, a);
    }

    private static int parseColor(String value, int fallback) {
        try {
            return value != null && value.matches("#[0-9a-fA-F]{6}")
                    ? Integer.parseInt(value.substring(1), 16) : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
