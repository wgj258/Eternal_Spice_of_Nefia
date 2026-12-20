package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Covers furnace, blasting, smoking, campfire cooking, Farmer's Delight skillets and
 * any other machine that assembles an AbstractCookingRecipe. Stamping at assemble time
 * also keeps furnace output stacking consistent.
 */
@Mixin(AbstractCookingRecipe.class)
public abstract class AbstractCookingRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampSingleIngredient(SingleRecipeInput input, HolderLookup.Provider provider,
                                             CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromSingle(cir.getReturnValue(), input.getItem(0));
    }
}
