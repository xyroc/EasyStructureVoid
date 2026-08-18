package com.github.xyroc.esv;


import com.github.xyroc.esv.payload.ESVTriggerPlacementC2SPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Constants.MOD_ID)
public class EasyStructureVoid {

    public EasyStructureVoid(IEventBus eventBus) {
        eventBus.register(EasyStructureVoid.class);
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ESVTriggerPlacementC2SPayload.PAYLOAD_TYPE, ESVTriggerPlacementC2SPayload.CODEC,
                (payload, context) -> payload.handle(context.player().level(), context.player()));
    }
}