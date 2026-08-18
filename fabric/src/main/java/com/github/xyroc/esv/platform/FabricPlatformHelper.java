package com.github.xyroc.esv.platform;

import com.github.xyroc.esv.payload.ESVTriggerPlacementC2SPayload;
import com.github.xyroc.esv.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void triggerStructureVoidPlacement(ESVTriggerPlacementC2SPayload placement) {
        ClientPlayNetworking.send(placement);
    }

}
