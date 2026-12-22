package com.leclowndu93150.particular.utils;

import com.leclowndu93150.particular.ParticularConfig;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

public class WetDrips {
    private static final double RANGE_SQ = 32.0 * 32.0;
    private static final float DRIPS_PER_TICK = 0.5f;
    private static final float MAX_BODY_SIZE = 4f;
    private static final double BODY_HEIGHT = 0.75;

    private static final Int2IntOpenHashMap wetTicks = new Int2IntOpenHashMap();

    public static void tick(ClientLevel level) {
        if (!ParticularConfig.wetDrips()) {
            clear();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;

        int duration = ParticularConfig.COMMON.wetDripsDuration.get() * 20;
        float amount = ParticularConfig.COMMON.wetDripsAmount.get().floatValue();
        boolean mobs = ParticularConfig.COMMON.wetDripsMobs.get();
        boolean hideOwn = mc.options.getCameraType().isFirstPerson() && !ParticularConfig.COMMON.wetDripsFirstPerson.get();

        wetTicks.keySet().removeIf(id -> level.getEntity(id) == null);

        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living)) continue;

            int id = living.getId();
            if (!mobs && !(living instanceof Player) || living.distanceToSqr(mc.player) > RANGE_SQ || !staysWet(living)) {
                wetTicks.remove(id);
                continue;
            }

            if (living.isInWater()) {
                wetTicks.put(id, duration);
                continue;
            }

            int wet = Math.min(wetTicks.get(id), duration);
            if (wet <= 0) continue;

            if (wet == 1) {
                wetTicks.remove(id);
            } else {
                wetTicks.put(id, wet - 1);
            }

            if (hideOwn && living == mc.player) continue;
            drip(level, living, amount * wet / duration);
        }
    }

    public static void clear() {
        wetTicks.clear();
    }

    private static boolean staysWet(LivingEntity living) {
        return living.isAlive()
                && !(living instanceof ArmorStand)
                && !living.isInvisible()
                && !living.isSpectator()
                && !living.isOnFire();
    }

    private static void drip(ClientLevel level, LivingEntity living, float wetness) {
        RandomSource random = level.getRandom();
        float width = living.getBbWidth();
        float size = Math.min(width * living.getBbHeight(), MAX_BODY_SIZE);

        for (float drips = size * wetness * DRIPS_PER_TICK; random.nextFloat() < drips; drips--) {
            double side = (random.nextBoolean() ? 0.5 : -0.5) * width;
            double along = (random.nextDouble() - 0.5) * width;
            boolean alongX = random.nextBoolean();

            level.addParticle(ParticleTypes.FALLING_WATER,
                    living.getX() + (alongX ? along : side),
                    living.getY() + random.nextDouble() * living.getBbHeight() * BODY_HEIGHT,
                    living.getZ() + (alongX ? side : along),
                    0, 0, 0);
        }
    }
}
