package com.leclowndu93150.particular.utils;

import net.dries007.tfc.client.overworld.ClientSolarCalculatorBridge;
import net.dries007.tfc.client.overworld.LevelRendererExtension;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class TFCSkyCompat {
    public static boolean rendersSky(ClientLevel level) {
        return level.effects() instanceof LevelRendererExtension;
    }

    public static float sunElevation(ClientLevel level, BlockPos pos) {
        return Mth.HALF_PI - ClientSolarCalculatorBridge.getSunPosition(level, pos).zenith();
    }

    public static float sunAzimuth(ClientLevel level, BlockPos pos) {
        return ClientSolarCalculatorBridge.getSunPosition(level, pos).azimuth();
    }
}
