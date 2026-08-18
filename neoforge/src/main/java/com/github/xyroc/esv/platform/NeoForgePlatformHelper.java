package com.github.xyroc.esv.platform;

import com.github.xyroc.esv.payload.ESVTriggerPlacementC2SPayload;
import com.github.xyroc.esv.platform.services.IPlatformHelper;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public void triggerStructureVoidPlacement(ESVTriggerPlacementC2SPayload placement) {
        PacketDistributor.sendToServer(placement);
    }

}