package com.example.handcannon;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HandCannonMod.MOD_ID)
public class HandCannonMod {
    public static final String MOD_ID = "handcannon";

    public HandCannonMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModCreativeTab.CREATIVE_MODE_TABS.register(modBus);
    }
}
