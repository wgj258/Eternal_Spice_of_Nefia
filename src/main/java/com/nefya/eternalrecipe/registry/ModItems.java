package com.nefya.eternalrecipe.registry;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import com.nefya.eternalrecipe.item.EternalRecipeItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NefyaEternalRecipe.MOD_ID);
    public static final DeferredItem<Item> ETERNAL_RECIPE =
            ITEMS.register("eternal_recipe", () -> new EternalRecipeItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
