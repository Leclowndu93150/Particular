package com.leclowndu93150.particular;

import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public class Main implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {
        ConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.CLIENT, ParticularConfig.COMMON_SPEC, Constants.MOD_ID + "-common.toml");
        Particles.init();
        CommonClass.init();
    }

    @Override
    public void onInitializeClient() {
        FabricClientEvents.registerParticleFactories();
        FabricClientEvents.init();
    }
}
