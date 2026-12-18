package com.leclowndu93150.particular.utils;

import com.leclowndu93150.particular.platform.Services;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

public class IrisCompat {
    public static void assignSkyPipeline(RenderPipeline pipeline) {
        IrisApi.getInstance().assignPipeline(pipeline, IrisProgram.SKY_TEXTURED);
    }

    public static boolean isShaderPackInUse() {
        if (Services.PLATFORM.isModLoaded("iris") || Services.PLATFORM.isModLoaded("oculus")) {
            return IrisApi.getInstance().isShaderPackInUse();
        }
        return false;
    }
}
