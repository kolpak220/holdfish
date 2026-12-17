package holdfish.modid.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.fish.FishItemData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Builds a volumetric-looking field around the held fish from lightweight 3D ribbons
 * and crossed glints. Geometry is attached to the item transform, not to the camera.
 */
public final class FishEffectsRenderer {
    private static final double TAU = Math.PI * 2.0;
    private static final int SEGMENTS = 64;

    private FishEffectsRenderer() {}

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector,
                              FishItemData fish, HoldFishConfig config) {
        if (!config.effectsEnabled || fish == null) return;

        int quality = qualityTier(fish.quality());
        int price = priceTier(fish.price(), config);
        if (quality == 0 && price == 0) return;

        int silver = parseColor(config.effectSilverColor, 0xC8D2DF);
        int gold = parseColor(config.effectGoldColor, 0xFFD45A);
        int priceColor = parseColor(config.effectPriceColor, 0xFFB52E);
        int qualityColor = quality == 1 ? silver : gold;

        double sizeScale = 1.0;
        if (config.effectSizeScaling && fish.size() != null && Float.isFinite(fish.size())) {
            double normalized = clamp((fish.size() - 1.0) / 99.0, 0.0, 1.0);
            sizeScale = lerp(config.effectSizeMinScale, config.effectSizeMaxScale, normalized);
        }

        // Capture the computed scale in an effectively-final value for the geometry callback.
        final double effectScale = sizeScale;
        double time = System.nanoTime() / 1_000_000_000.0;
        double auraRadius = config.effectAuraRadius * effectScale;
        double auraWidth = config.effectAuraWidth * effectScale;
        double haloRadius = config.effectHaloRadius * effectScale;
        double haloWidth = config.effectHaloWidth * effectScale;
        double haloAngle = time * Math.toRadians(config.effectHaloRotationSpeed);

        int sparkleCount = config.effectPriceSparkles
                ? Math.min(config.effectSparkleCount, switch (price) {
                    case 1 -> 1; case 2 -> 2; case 3 -> 3; case 4 -> 5; case 5 -> 8; default -> 0;
                }) : 0;
        int fragmentCount = config.effectTreasureFragments && price >= 5
                ? config.effectFragmentCount : 0;

        boolean drawAura = config.effectQualityAura && quality > 0;
        boolean drawHalo = (config.effectQualityHalo && quality > 0)
                || (config.effectPriceGlow && price >= 4);
        boolean drawPriceGlow = config.effectPriceGlow && price >= 3;
        boolean drawHighlight = config.effectMetallicHighlight && quality > 0;

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            // Three intersecting, irregular, partial ellipsoid ribbons replace the old flat ring.
            // Their planes and centers differ, so the field remains visible as the view rotates.
            if (drawAura) {
                for (int plane = 0; plane < 3; plane++) {
                    double phase = time * (0.10 + plane * 0.025) + plane * 1.7;
                    emitDiffusionRibbon(buffer, pose, auraRadius * (0.92 + plane * 0.10),
                            auraRadius * (0.58 + plane * 0.07), auraWidth * (1.7 - plane * 0.25),
                            qualityColor, (float) (config.effectAuraOpacity * 0.72),
                            plane, phase, 0.12 + plane * 0.025);
                }
                // A second, offset wisp layer makes the aura read as a loose cloud, not a cage.
                emitDiffusionRibbon(buffer, pose, auraRadius * 1.10, auraRadius * 0.72,
                        auraWidth * 0.72, qualityColor, (float) (config.effectAuraOpacity * 0.40),
                        1, -time * 0.075 + 0.8, 0.18);
            }

            if (drawPriceGlow) {
                emitDiffusionRibbon(buffer, pose, auraRadius * 1.18, auraRadius * 0.82,
                        auraWidth * 0.95, priceColor, (float) (config.effectAuraOpacity
                                * (0.48 + Math.min(0.42, (price - 3) * 0.14))),
                        2, -time * 0.09, 0.23);
            }

            // Halos are now offset 3D orbital arcs rather than a single face-on circle.
            if (drawHalo) {
                emitOrbitalArc(buffer, pose, haloRadius, haloWidth, quality > 0 ? qualityColor : priceColor,
                        0.88f, 0, haloAngle, 0.0);
                emitOrbitalArc(buffer, pose, haloRadius * 0.92, haloWidth * 0.72,
                        quality > 0 ? qualityColor : priceColor, 0.68f, 1,
                        -haloAngle * 0.73 + 0.9, 0.14);
                if (quality == 2 || price >= 5) {
                    emitOrbitalArc(buffer, pose, haloRadius * 1.12, haloWidth * 0.62,
                            quality == 2 ? qualityColor : priceColor, 0.62f, 2,
                            haloAngle * 0.51 + 1.8, -0.12);
                }
            }

            // Glints occupy a 3D ellipsoid around the fish; each is crossed in three planes.
            for (int i = 0; i < sparkleCount; i++) {
                double phase = time * config.effectSparkleSpeed + TAU * i / Math.max(1, sparkleCount);
                double x = Math.cos(phase) * haloRadius * (0.95 + 0.10 * Math.sin(i * 2.1));
                double y = Math.sin(phase * 1.13 + i) * haloRadius * 0.62;
                double z = Math.sin(phase * 0.77 + i * 2.4) * haloRadius * 0.58;
                double pulse = 0.52 + 0.48 * Math.sin(time * 3.0 + i * 1.7);
                emitGlint3D(buffer, pose, x, y, z,
                        config.effectSparkleSize * effectScale * (0.7 + pulse * 0.55),
                        priceColor, (float) (0.48 + pulse * 0.48));
            }

            // Highest-value fish get small 3D fragments drifting on different orbital paths.
            for (int i = 0; i < fragmentCount; i++) {
                double phase = -time * config.effectFragmentSpeed + TAU * i / Math.max(1, fragmentCount);
                double radius = auraRadius * 1.20;
                double x = Math.cos(phase) * radius;
                double y = Math.sin(phase * 0.83 + i) * radius * 0.70;
                double z = Math.sin(phase * 1.21 + i * 1.9) * radius * 0.65;
                emitGlint3D(buffer, pose, x, y, z,
                        config.effectFragmentSize * effectScale, priceColor, 0.92f);
            }

            // Metallic glint is a narrow 3D sweep through the item, not a flat screen-facing quad.
            if (drawHighlight) {
                double sweep = (time * config.effectHighlightSpeed % 2.0) - 1.0;
                emitGlint3D(buffer, pose, sweep * 0.42, 0.0, -0.12,
                        config.effectHighlightWidth * effectScale * 1.8, qualityColor, 0.42f);
            }
        });
    }

    /**
     * An irregular partial ribbon on one of three orthogonal planes. Elliptical proportions,
     * radial wobble, and a broken arc produce a diffuse, organic silhouette.
     */
    private static void emitDiffusionRibbon(VertexConsumer buffer, PoseStack.Pose pose,
            double radiusX, double radiusY, double width, int color, float alpha,
            int plane, double phase, double depthOffset) {
        emitRibbon(buffer, pose, radiusX, radiusY, width, color, alpha,
                plane, phase, depthOffset, 0.20, 1.72 * Math.PI, 0.16);
    }

    private static void emitOrbitalArc(VertexConsumer buffer, PoseStack.Pose pose,
            double radius, double width, int color, float alpha,
            int plane, double phase, double depthOffset) {
        emitRibbon(buffer, pose, radius, radius * 0.72, width, color, alpha,
                plane, phase, depthOffset, 0.02, 1.88 * Math.PI, 0.075);
    }

    private static void emitRibbon(VertexConsumer buffer, PoseStack.Pose pose,
            double radiusX, double radiusY, double width, int color, float alpha,
            int plane, double phase, double depthOffset, double start, double span, double wobble) {
        int steps = 42;
        for (int i = 0; i < steps; i++) {
            double t0 = start + span * i / steps;
            double t1 = start + span * (i + 1) / steps;
            double a0 = t0 + phase;
            double a1 = t1 + phase;
            double r0 = 1.0 + wobble * Math.sin(a0 * 3.0 + phase * 0.7);
            double r1 = 1.0 + wobble * Math.sin(a1 * 3.0 + phase * 0.7);
            double[] p0 = point(plane, Math.cos(a0) * radiusX * r0,
                    Math.sin(a0) * radiusY * r0, depthOffset + 0.07 * Math.sin(a0 * 2.0 + phase));
            double[] p1 = point(plane, Math.cos(a1) * radiusX * r1,
                    Math.sin(a1) * radiusY * r1, depthOffset + 0.07 * Math.sin(a1 * 2.0 + phase));
            double[] n0 = normal(plane, a0, width * 0.5);
            double[] n1 = normal(plane, a1, width * 0.5);
            float fade0 = (float) Math.sin(Math.PI * (i + 0.5) / steps);
            float fade1 = (float) Math.sin(Math.PI * (i + 1.5) / steps);
            float segmentAlpha = alpha * Math.min(fade0, fade1) * (0.82f + 0.18f * (float)Math.sin(a0 * 4.0));
            emitQuad(buffer, pose,
                    p0[0] - n0[0], p0[1] - n0[1], p0[2] - n0[2],
                    p0[0] + n0[0], p0[1] + n0[1], p0[2] + n0[2],
                    p1[0] + n1[0], p1[1] + n1[1], p1[2] + n1[2],
                    p1[0] - n1[0], p1[1] - n1[1], p1[2] - n1[2],
                    color, segmentAlpha);
        }
    }

    private static double[] point(int plane, double u, double v, double depth) {
        return switch (plane) {
            case 1 -> new double[]{u, depth, v}; // XZ
            case 2 -> new double[]{depth, u, v}; // YZ
            default -> new double[]{u, v, depth}; // XY
        };
    }

    private static double[] normal(int plane, double angle, double halfWidth) {
        double u = Math.cos(angle) * halfWidth;
        double v = Math.sin(angle) * halfWidth;
        return switch (plane) {
            case 1 -> new double[]{u, 0.0, v};
            case 2 -> new double[]{0.0, u, v};
            default -> new double[]{u, v, 0.0};
        };
    }

    /** Three orthogonal diamond planes make each sparkle readable from any viewing angle. */
    private static void emitGlint3D(VertexConsumer buffer, PoseStack.Pose pose,
            double x, double y, double z, double size, int color, float alpha) {
        emitQuad(buffer, pose, x, y + size, z, x + size * 0.58, y, z,
                x, y - size, z, x - size * 0.58, y, z, color, alpha);
        emitQuad(buffer, pose, x, y, z + size, x + size * 0.58, y, z,
                x, y, z - size, x - size * 0.58, y, z, color, alpha * 0.82f);
        emitQuad(buffer, pose, x, y + size, z, x, y, z + size * 0.58,
                x, y - size, z, x, y, z - size * 0.58, color, alpha * 0.72f);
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

    private static int priceTier(Double price, HoldFishConfig config) {
        if (price == null || !Double.isFinite(price)) return 0;
        if (price >= config.effectPriceTier50) return 5;
        if (price >= config.effectPriceTier40) return 4;
        if (price >= config.effectPriceTier30) return 3;
        if (price >= config.effectPriceTier20) return 2;
        if (price >= config.effectPriceTier10) return 1;
        return 0;
    }

    private static int parseColor(String value, int fallback) {
        try {
            return value != null && value.matches("#[0-9a-fA-F]{6}")
                    ? Integer.parseInt(value.substring(1), 16) : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
    private static float clamp(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }
}
