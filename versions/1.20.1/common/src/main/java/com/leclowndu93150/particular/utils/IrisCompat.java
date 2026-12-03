package com.leclowndu93150.particular.utils;

import com.leclowndu93150.particular.platform.Services;
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisCompat {
    public static boolean isShaderPackInUse() {
        if (Services.PLATFORM.isModLoaded("iris") || Services.PLATFORM.isModLoaded("oculus")) {
            return IrisApi.getInstance().isShaderPackInUse();
        }
        return false;
    }
}
