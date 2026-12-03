package com.leclowndu93150.particular.utils;

import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class TFCCompat {
    public static boolean isCold(Level level, BlockPos pos) {
        return Climate.getInstantTemperature(level, pos) <= 0f;
    }

    public static boolean simulatesRain(Level level) {
        return Climate.get(level).supportsRain();
    }

    public static boolean warmEnoughToRain(Level level, BlockPos pos) {
        return Climate.getInstantTemperature(level, pos) > 0f;
    }
}
