package com.example.handcannon;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HandCannonMod.MOD_ID);

    public static final RegistryObject<Item> HAND_CANNON = ITEMS.register("hand_cannon",
            () -> new HandCannonItem(new Item.Properties().stacksTo(1).durability(650)));
}
