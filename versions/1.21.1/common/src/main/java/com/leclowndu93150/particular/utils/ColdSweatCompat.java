package com.leclowndu93150.particular.utils;

import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.config.ConfigSettings;
import com.momosoftworks.coldsweat.util.world.WorldHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ColdSweatCompat {
    public static boolean isCold(Level level, LivingEntity living, BlockPos pos) {
        double temperature = EntityTempManager.isTemperatureEnabled(living)
                ? Temperature.get(living, Temperature.Trait.WORLD)
                : WorldHelper.getBiomeTemperature(level, level.getBiome(pos));
        return temperature < ConfigSettings.MIN_TEMP.get();
    }
}
