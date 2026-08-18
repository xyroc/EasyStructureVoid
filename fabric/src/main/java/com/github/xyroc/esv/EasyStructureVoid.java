package com.github.xyroc.esv;

import com.github.xyroc.esv.payload.ESVTriggerPlacementC2SPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class EasyStructureVoid implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ESVTriggerPlacementC2SPayload.PAYLOAD_TYPE, ESVTriggerPlacementC2SPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ESVTriggerPlacementC2SPayload.PAYLOAD_TYPE,
                (payload, context) -> payload.handle(context.player().level(), context.player()));
    }
}
