package com.nefia.eternalspice.mixin.compat.kaleidoscopetavern;

import com.github.ysbbbbbb.kaleidoscopetavern.crafting.container.BarrelRecipeContainer;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.BarrelRecipe;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tavern barrel: each item slot is one ingredient type in the batch; counts scale output only. */
@Mixin(value = BarrelRecipe.class, remap = false)
public abstract class BarrelRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampBarrel(BarrelRecipeContainer container, HolderLookup.Provider registries,
                                   CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromSlots(cir.getReturnValue(), container.getItems());
    }
}
