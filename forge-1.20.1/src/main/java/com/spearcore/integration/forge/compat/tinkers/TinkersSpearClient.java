package com.spearcore.integration.forge.compat.tinkers;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.client.model.TinkerItemProperties;

final class TinkersSpearClient {
    private TinkersSpearClient() {
    }

    static void registerClient(IEventBus modEventBus, RegistryObject<Item> item) {
        modEventBus.addListener((FMLClientSetupEvent event) ->
                event.enqueueWork(() -> TinkerItemProperties.registerBrokenProperty(item.get())));
    }
}
