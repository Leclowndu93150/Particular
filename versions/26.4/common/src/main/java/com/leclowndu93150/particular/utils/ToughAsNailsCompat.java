package com.leclowndu93150.particular.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import toughasnails.api.temperature.TemperatureHelper;
import toughasnails.api.temperature.TemperatureLevel;

public class ToughAsNailsCompat {
    public static boolean isTemperatureEnabled() {
        return TemperatureHelper.isTemperatureEnabled();
    }

    public static boolean isCold(Level level, BlockPos pos) {
        TemperatureLevel temperature = TemperatureHelper.getTemperatureAtPos(level, pos);
        return temperature == TemperatureLevel.ICY || temperature == TemperatureLevel.COLD;
    }
}
