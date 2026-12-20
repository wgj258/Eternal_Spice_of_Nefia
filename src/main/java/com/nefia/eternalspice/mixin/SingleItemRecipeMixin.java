package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One-input recipe families (for example Kaleidoscope's steamer / pressing tub, or vanilla
 * stonecutting) never raise levels; their outputs inherit the one ingredient's snapshot.
 */
@Mixin(SingleItemRecipe.class)
public abstract class SingleItemRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampSingleIngredient(SingleRecipeInput input, HolderLookup.Provider provider,
                                             CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromSingle(cir.getReturnValue(), input.getItem(0));
    }
}
