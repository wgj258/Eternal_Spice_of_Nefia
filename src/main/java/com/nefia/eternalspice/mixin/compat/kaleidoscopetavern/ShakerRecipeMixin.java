package com.nefia.eternalspice.mixin.compat.kaleidoscopetavern;

import com.github.ysbbbbbb.kaleidoscopetavern.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShakerRecipe.class, remap = false)
public abstract class ShakerRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampShaker(SimpleInput input, HolderLookup.Provider registries,
                                   CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromRecipeInput(cir.getReturnValue(), input);
    }
}
