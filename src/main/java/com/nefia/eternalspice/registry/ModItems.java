package com.nefia.eternalspice.registry;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.item.EternalSpiceItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EternalSpiceOfNefia.MOD_ID);
    public static final RegistryObject<Item> ETERNAL_SPICE =
            ITEMS.register("eternal_spice", () -> new EternalSpiceItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
