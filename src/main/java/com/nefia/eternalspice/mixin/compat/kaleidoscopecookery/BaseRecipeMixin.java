package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.BaseRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModSoupBases;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Kaleidoscope's pot, flexible pot, stockpot and flexible stockpot all inherit this default
 * assemble method. Their RecipeInput lists contain the actually used ingredient slots.
 */
@Mixin(value = BaseRecipe.class, remap = false)
public interface BaseRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampBaseRecipe(RecipeInput input, HolderLookup.Provider registryAccess,
                                       CallbackInfoReturnable<ItemStack> cir) {
        if (input instanceof StockpotInput stockpot && stockpot.getSoupBase().equals(ModSoupBases.MILK)) {
            // Milk is a fluid soup base, not an item slot: count a virtual milk bucket so it
            // contributes its natures and counts toward the multi-ingredient threshold.
            List<ItemStack> stacks = new ArrayList<>(input.size() + 1);
            for (int i = 0; i < input.size(); i++) stacks.add(input.getItem(i));
            stacks.add(new ItemStack(Items.MILK_BUCKET));
            FoodStacks.stampFromSlots(cir.getReturnValue(), stacks);
        } else {
            FoodStacks.stampFromRecipeInput(cir.getReturnValue(), input);
        }
    }
}
