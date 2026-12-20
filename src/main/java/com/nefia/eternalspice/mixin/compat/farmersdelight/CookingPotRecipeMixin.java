package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

/** Farmer's Delight cooking pot: first six slots are the consumed ingredient slots. */
@Mixin(value = CookingPotRecipe.class, remap = false)
public abstract class CookingPotRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampCookingPot(RecipeWrapper inventory, HolderLookup.Provider provider,
                                       CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromRecipeInput(cir.getReturnValue(), inventory, 6);
    }
}
