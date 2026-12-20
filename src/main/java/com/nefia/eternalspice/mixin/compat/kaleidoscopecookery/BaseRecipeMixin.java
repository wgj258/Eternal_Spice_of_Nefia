package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotContainer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.BaseRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin 0.8.5 cannot inject directly into interface methods. Add a concrete override of
 * the inherited default assemble implementation to each concrete record instead.
 */
@Mixin(value = {PotRecipe.class, FlexPotRecipe.class, StockpotRecipe.class, FlexStockpotRecipe.class}, remap = false)
public abstract class BaseRecipeMixin {
    public ItemStack m_5874_(Container input, RegistryAccess registryAccess) {
        ItemStack result = ((BaseRecipe<?>) (Object) this).getResultItem(registryAccess).copy();
        if (input instanceof StockpotContainer stockpot && stockpot.getSoupBase().equals(ModSoupBases.MILK)) {
            int size = input.getContainerSize();
            List<ItemStack> stacks = new ArrayList<>(size + 1);
            for (int i = 0; i < size; i++) stacks.add(input.getItem(i));
            stacks.add(new ItemStack(Items.MILK_BUCKET));
            FoodStacks.stampFromSlots(result, stacks);
        } else {
            FoodStacks.stampFromContainer(result, input);
        }
        return result;
    }
}
