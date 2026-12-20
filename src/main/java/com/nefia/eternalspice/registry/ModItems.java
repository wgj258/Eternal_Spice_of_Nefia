package com.nefia.eternalspice.registry;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.item.EternalSpiceItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EternalSpiceOfNefia.MOD_ID);
    public static final DeferredItem<Item> ETERNAL_SPICE =
            ITEMS.register("eternal_spice", () -> new EternalSpiceItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
