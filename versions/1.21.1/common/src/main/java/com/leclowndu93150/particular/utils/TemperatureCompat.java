package com.leclowndu93150.particular.utils;

import com.leclowndu93150.particular.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class TemperatureCompat {
    private static final boolean COLD_SWEAT = Services.PLATFORM.isModLoaded("cold_sweat");
    private static final boolean TOUGH_AS_NAILS = Services.PLATFORM.isModLoaded("toughasnails");
    private static final boolean TFC = Services.PLATFORM.isModLoaded("tfc");

    public static boolean isCold(Level level, LivingEntity living, BlockPos pos) {
        if (COLD_SWEAT) return ColdSweatCompat.isCold(level, living, pos);
        if (TOUGH_AS_NAILS && ToughAsNailsCompat.isTemperatureEnabled()) return ToughAsNailsCompat.isCold(level, pos);
        if (TFC) return TFCCompat.isCold(level, pos);
        return level.getBiome(pos).value().coldEnoughToSnow(pos);
    }
}
