package com.nefya.eternalrecipe.registry;

import com.nefya.eternalrecipe.NefyaEternalRecipe;
import com.nefya.eternalrecipe.item.EternalRecipeItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NefyaEternalRecipe.MOD_ID);
    public static final RegistryObject<Item> ETERNAL_RECIPE =
            ITEMS.register("eternal_recipe", () -> new EternalRecipeItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }
}
