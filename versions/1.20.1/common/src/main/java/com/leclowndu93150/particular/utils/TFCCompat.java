package com.leclowndu93150.particular.utils;

import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.climate.ClimateModels;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class TFCCompat {
    public static boolean isCold(Level level, BlockPos pos) {
        return Climate.getTemperature(level, pos) <= 0f;
    }

    public static boolean simulatesRain(Level level) {
        return Climate.model(level).type() != ClimateModels.BIOME_BASED.get();
    }

    public static boolean warmEnoughToRain(Level level, BlockPos pos) {
        return Climate.warmEnoughToRain(level, pos);
    }
}
