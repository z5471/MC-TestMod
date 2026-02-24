package com.example.handcannon;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HandCannonMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> HAND_CANNON_TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.handcannon.main"))
                    .icon(() -> ModItems.HAND_CANNON.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(ModItems.HAND_CANNON.get()))
                    .build());
}
