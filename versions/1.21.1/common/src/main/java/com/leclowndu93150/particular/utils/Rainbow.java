package com.leclowndu93150.particular.utils;

import com.leclowndu93150.particular.ParticularConfig;
import com.leclowndu93150.particular.platform.Services;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Arrays;

public class Rainbow {
    private static final boolean TFC = Services.PLATFORM.isModLoaded("tfc");
    private static final float RAIN_THRESHOLD = 0.5f;
    private static final int FADE_IN_TICKS = 200;
    private static final int FADE_OUT_TICKS = 400;
    private static final float MAX_SUN_ELEVATION = 20f * Mth.DEG_TO_RAD;
    private static final float DAWN_ELEVATION = -2f * Mth.DEG_TO_RAD;
    private static final float DAY_ELEVATION = 6f * Mth.DEG_TO_RAD;
    private static final float PRIMARY_INNER = 37f;
    private static final float PRIMARY_OUTER = 44f;
    private static final float SECONDARY_INNER = 50f;
    private static final float SECONDARY_OUTER = 57f;
    private static final float GLOW_START = 18f;
    private static final float GLOW_END = 38.5f;
    private static final int PRIMARY_RINGS = 16;
    private static final int SECONDARY_RINGS = 12;
    private static final int GLOW_RINGS = 6;
    private static final float SECONDARY_RATIO = 0.35f;
    private static final float GLOW_RATIO = 0.22f;
    private static final float DARK_RATIO = 0.18f;
    private static final float LUMINOSITY = 0.2f;
    private static final float HORIZON_FADE = 0.12f;
    private static final float HORIZON_DEPTH = 0.1f;
    private static final float ANCHOR_DISTANCE = 1800f;
    private static final float RENDER_RADIUS = 100f;
    private static final int SEGMENTS = 96;
    private static final float FLAT_STEP = 0.2f;
    private static final float FLAT_GLOW_STEP = 1f;
    private static final float[][] CORNERS = new float[4][3];
    private static final float[] FADES = new float[4];
    private static final ResourceLocation WHITE_TEXTURE = ResourceLocation.fromNamespaceAndPath("particular", "textures/misc/white.png");

    private static final float[] SPECTRUM_STOPS = {0f, 0.18f, 0.36f, 0.52f, 0.68f, 0.84f, 1f};
    private static final float[][] SPECTRUM = {
            {0.50f, 0.20f, 0.85f},
            {0.25f, 0.35f, 0.95f},
            {0.20f, 0.70f, 0.95f},
            {0.25f, 0.90f, 0.35f},
            {1.00f, 0.95f, 0.25f},
            {1.00f, 0.55f, 0.15f},
            {0.95f, 0.18f, 0.15f},
    };
    private static final float[] WHITE = {1f, 1f, 1f};
    private static final float[] BLACK = {0f, 0f, 0f};

    private static final float[] SEGMENT_COS = new float[SEGMENTS + 1];
    private static final float[] SEGMENT_SIN = new float[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            SEGMENT_COS[i] = Mth.cos(i * Mth.TWO_PI / SEGMENTS);
            SEGMENT_SIN[i] = Mth.sin(i * Mth.TWO_PI / SEGMENTS);
        }
    }

    private static boolean wasRaining;
    private static int duration;
    private static int ticksLeft;
    private static Vec3 origin = Vec3.ZERO;
    private static float axisX;
    private static float axisY;
    private static float yaw;

    public static void tick(ClientLevel level) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;

        if (!ParticularConfig.rainbows()) {
            ticksLeft = 0;
            wasRaining = false;
            return;
        }

        boolean raining = level.getRainLevel(1f) > RAIN_THRESHOLD;
        if (wasRaining && !raining && rainedHere(level, mc.player.blockPosition())
                && level.random.nextDouble() < ParticularConfig.COMMON.rainbowChance.get()) {
            place(level, mc);
        }
        wasRaining = raining;

        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    public static void clear() {
        ticksLeft = 0;
        wasRaining = false;
    }

    private static void place(ClientLevel level, Minecraft mc) {
        boolean tfcSky = TFC && TFCSkyCompat.rendersSky(level);
        float sunAngle = level.getSunAngle(1f);
        float elevation = tfcSky
                ? TFCSkyCompat.sunElevation(level, mc.player.blockPosition())
                : (float) Math.asin(Mth.clamp(Mth.cos(sunAngle), -1f, 1f));
        if (elevation < DAWN_ELEVATION) return;

        float bowElevation = Math.min(elevation, MAX_SUN_ELEVATION);
        float side = tfcSky || -Mth.sin(sunAngle) < 0f ? -1f : 1f;
        axisX = -side * Mth.cos(bowElevation);
        axisY = -Mth.sin(bowElevation);
        yaw = tfcSky ? TFCSkyCompat.sunAzimuth(level, mc.player.blockPosition()) - Mth.HALF_PI : 0f;
        origin = mc.player.getEyePosition();
        duration = ParticularConfig.COMMON.rainbowDuration.get() * 20;
        ticksLeft = duration;
    }

    private static boolean rainedHere(ClientLevel level, BlockPos pos) {
        if (!level.dimensionType().hasSkyLight()) return false;
        if (TFC && TFCCompat.simulatesRain(level)) return TFCCompat.warmEnoughToRain(level, pos);
        return level.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.RAIN;
    }

    public static void renderAfterSky(Matrix4f frustumMatrix, float partialTick, Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        if (!TFC || mc.level == null || !TFCSkyCompat.rendersSky(mc.level)) return;

        Vec3 position = camera.getPosition();
        boolean foggy = mc.level.effects().isFoggyAt(Mth.floor(position.x), Mth.floor(position.z))
                || mc.gui.getBossOverlay().shouldCreateWorldFog();
        render(frustumMatrix, partialTick, camera, foggy);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    public static void render(Matrix4f frustumMatrix, float partialTick, Camera camera, boolean foggy) {
        if (ticksLeft <= 0 || foggy) return;

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return;

        FogType fog = camera.getFluidInCamera();
        if (fog == FogType.POWDER_SNOW || fog == FogType.LAVA) return;

        float elevation = TFC && TFCSkyCompat.rendersSky(level)
                ? TFCSkyCompat.sunElevation(level, camera.getBlockPosition())
                : (float) Math.asin(Mth.clamp(Mth.cos(level.getSunAngle(partialTick)), -1f, 1f));

        float age = duration - ticksLeft + partialTick;
        float strength = Math.min(1f, Math.min(age / FADE_IN_TICKS, (float) ticksLeft / FADE_OUT_TICKS));
        strength *= 1f - level.getRainLevel(partialTick);
        strength *= Mth.clamp((elevation - DAWN_ELEVATION) / (DAY_ELEVATION - DAWN_ELEVATION), 0f, 1f);
        strength *= ParticularConfig.COMMON.rainbowOpacity.get().floatValue();
        if (strength <= 0.01f) return;

        boolean shaders = IrisCompat.isShaderPackInUse();
        if (shaders && !ParticularConfig.COMMON.rainbowsWithShaders.get()) return;
        Vec3 offset = origin.subtract(camera.getPosition()).yRot(-yaw);
        Matrix4f matrix = new Matrix4f(frustumMatrix).rotateY(yaw);

        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, WHITE_TEXTURE);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        if (shaders) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
            draw(matrix, offset, Layer.SHADE, strength);
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            draw(matrix, offset, Layer.LIGHT, strength);
        } else {
            RenderSystem.defaultBlendFunc();
            draw(matrix, offset, Layer.BLEND, strength);
        }
        RenderSystem.enableCull();
    }

    private static void draw(Matrix4f matrix, Vec3 offset, Layer layer, float strength) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bow(buffer, matrix, offset, layer, strength);
        MeshData mesh = buffer.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    private static void bow(BufferBuilder buffer, Matrix4f matrix, Vec3 offset, Layer layer, float strength) {
        Bow bow = new Bow(buffer, matrix, axisX, axisY, -axisY, axisX,
                (float) offset.x, (float) offset.y, (float) offset.z, layer);

        float darkMiddle = (PRIMARY_OUTER + SECONDARY_INNER) * 0.5f;
        float dark = strength * DARK_RATIO;
        bow.ring(PRIMARY_OUTER, darkMiddle, BLACK, 0f, BLACK, dark, true);
        bow.ring(darkMiddle, SECONDARY_INNER, BLACK, dark, BLACK, 0f, true);

        float glow = strength * GLOW_RATIO;
        for (int i = 0; i < GLOW_RINGS; i++) {
            float from = (float) i / GLOW_RINGS;
            float to = (float) (i + 1) / GLOW_RINGS;
            bow.ring(Mth.lerp(from, GLOW_START, PRIMARY_INNER), Mth.lerp(to, GLOW_START, PRIMARY_INNER),
                    WHITE, glow * smoothstep(from), WHITE, glow * smoothstep(to), false);
        }
        bow.ring(PRIMARY_INNER, GLOW_END, WHITE, glow, WHITE, 0f, false);

        spectrumBand(bow, PRIMARY_INNER, PRIMARY_OUTER, PRIMARY_RINGS, strength, false);
        spectrumBand(bow, SECONDARY_INNER, SECONDARY_OUTER, SECONDARY_RINGS, strength * SECONDARY_RATIO, true);
    }

    private static void spectrumBand(Bow bow, float inner, float outer, int rings, float strength, boolean reversed) {
        float[] fromColour = new float[3];
        float[] toColour = new float[3];
        for (int i = 0; i < rings; i++) {
            float from = (float) i / rings;
            float to = (float) (i + 1) / rings;
            float fromSpectrum = reversed ? 1f - from : from;
            float toSpectrum = reversed ? 1f - to : to;
            spectrum(fromSpectrum, fromColour);
            spectrum(toSpectrum, toColour);
            bow.ring(Mth.lerp(from, inner, outer), Mth.lerp(to, inner, outer),
                    fromColour, strength * envelope(fromSpectrum), toColour, strength * envelope(toSpectrum), true);
        }
    }

    private static void spectrum(float position, float[] colour) {
        int index = 0;
        while (index < SPECTRUM_STOPS.length - 2 && position > SPECTRUM_STOPS[index + 1]) {
            index++;
        }

        float blend = Mth.clamp((position - SPECTRUM_STOPS[index]) / (SPECTRUM_STOPS[index + 1] - SPECTRUM_STOPS[index]), 0f, 1f);
        for (int channel = 0; channel < 3; channel++) {
            float pure = Mth.lerp(blend, SPECTRUM[index][channel], SPECTRUM[index + 1][channel]);
            colour[channel] = pure * (1f - LUMINOSITY) + LUMINOSITY;
        }
    }

    private static float envelope(float position) {
        return smoothstep(position / 0.25f) * (1f - smoothstep((position - 0.88f) / 0.12f));
    }

    private static float smoothstep(float value) {
        float t = Mth.clamp(value, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private record Bow(BufferBuilder buffer, Matrix4f matrix, float axisX, float axisY, float upX, float upY,
                       float offsetX, float offsetY, float offsetZ, Layer layer) {
        void ring(float innerDegrees, float outerDegrees, float[] innerColour, float innerAlpha, float[] outerColour, float outerAlpha, boolean covers) {
            if (layer == Layer.BLEND) {
                band(innerDegrees, outerDegrees, innerColour, innerAlpha, outerColour, outerAlpha, covers);
                return;
            }

            int steps = Math.max(1, Mth.ceil((outerDegrees - innerDegrees) / (covers ? FLAT_STEP : FLAT_GLOW_STEP)));
            float[] colour = new float[3];
            for (int step = 0; step < steps; step++) {
                float middle = (step + 0.5f) / steps;
                for (int channel = 0; channel < 3; channel++) {
                    colour[channel] = Mth.lerp(middle, innerColour[channel], outerColour[channel]);
                }
                float alpha = Mth.lerp(middle, innerAlpha, outerAlpha);
                band(Mth.lerp((float) step / steps, innerDegrees, outerDegrees), Mth.lerp((float) (step + 1) / steps, innerDegrees, outerDegrees),
                        colour, alpha, colour, alpha, covers);
            }
        }

        private void band(float innerDegrees, float outerDegrees, float[] innerColour, float innerAlpha, float[] outerColour, float outerAlpha, boolean covers) {
            float innerAlong = Mth.cos(innerDegrees * Mth.DEG_TO_RAD);
            float innerOut = Mth.sin(innerDegrees * Mth.DEG_TO_RAD);
            float outerAlong = Mth.cos(outerDegrees * Mth.DEG_TO_RAD);
            float outerOut = Mth.sin(outerDegrees * Mth.DEG_TO_RAD);

            for (int segment = 0; segment < SEGMENTS; segment++) {
                float highest = Math.max(
                        Math.max(height(innerAlong, innerOut, segment), height(outerAlong, outerOut, segment)),
                        Math.max(height(innerAlong, innerOut, segment + 1), height(outerAlong, outerOut, segment + 1)));
                if (highest <= -HORIZON_DEPTH * 2f * ANCHOR_DISTANCE) continue;

                corner(0, innerAlong, innerOut, segment);
                corner(1, outerAlong, outerOut, segment);
                corner(2, outerAlong, outerOut, segment + 1);
                corner(3, innerAlong, innerOut, segment + 1);
                if (layer != Layer.BLEND) {
                    Arrays.fill(FADES, (FADES[0] + FADES[1] + FADES[2] + FADES[3]) * 0.25f);
                }

                vertex(0, innerColour, innerAlpha, covers);
                vertex(1, outerColour, outerAlpha, covers);
                vertex(2, outerColour, outerAlpha, covers);
                vertex(3, innerColour, innerAlpha, covers);
            }
        }

        private float height(float along, float out, int segment) {
            return offsetY + (axisY * along + upY * SEGMENT_COS[segment] * out) * ANCHOR_DISTANCE / along;
        }

        private void corner(int index, float along, float out, int segment) {
            float scale = ANCHOR_DISTANCE / along;
            float x = offsetX + (axisX * along + upX * SEGMENT_COS[segment] * out) * scale;
            float y = offsetY + (axisY * along + upY * SEGMENT_COS[segment] * out) * scale;
            float z = offsetZ + SEGMENT_SIN[segment] * out * scale;
            float toSphere = RENDER_RADIUS / Mth.sqrt(x * x + y * y + z * z);
            CORNERS[index][0] = x * toSphere;
            CORNERS[index][1] = y * toSphere;
            CORNERS[index][2] = z * toSphere;
            FADES[index] = Mth.clamp((y * toSphere / RENDER_RADIUS + HORIZON_DEPTH) / HORIZON_FADE, 0f, 1f);
        }

        private void vertex(int index, float[] colour, float alpha, boolean covers) {
            float[] corner = CORNERS[index];
            float faded = alpha * FADES[index];
            buffer.addVertex(matrix, corner[0], corner[1], corner[2]).setUv(0.5f, 0.5f);
            if (layer == Layer.BLEND) {
                buffer.setColor(colour[0], colour[1], colour[2], faded);
            } else {
                float opacity = covers ? 1f - (1f - faded) * (1f - faded) : faded;
                float amount = Mth.sqrt(opacity);
                if (layer == Layer.SHADE) {
                    float shade = covers ? amount : 0f;
                    buffer.setColor(shade, shade, shade, 1f);
                } else {
                    buffer.setColor(colour[0] * amount, colour[1] * amount, colour[2] * amount, 1f);
                }
            }
        }
    }

    private enum Layer {
        BLEND,
        SHADE,
        LIGHT
    }
}
