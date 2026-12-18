package com.leclowndu93150.particular.config;

import com.leclowndu93150.particular.Constants;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import net.fabricmc.loader.api.FabricLoader;

public class ParticularModMenu implements ModMenuApi {
    
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ConfigurationScreen(FabricLoader.getInstance().getModContainer(Constants.MOD_ID).orElseThrow(), parent);
    }
}
