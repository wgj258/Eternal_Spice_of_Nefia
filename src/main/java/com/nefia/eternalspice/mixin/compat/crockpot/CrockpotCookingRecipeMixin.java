package com.nefia.eternalspice.mixin.compat.crockpot;

import com.nefia.eternalspice.recipe.FoodStacks;
import com.sihenzhang.crockpot.recipe.cooking.CrockPotCookingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Crock Pot: the four ingredient stacks contribute their actual food-nurture snapshots to the dish. */
@Mixin(value = CrockPotCookingRecipe.class, remap = false)
public abstract class CrockpotCookingRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampCrockpotResult(CrockPotCookingRecipe.Wrapper input, HolderLookup.Provider registries,
                                           CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result != null && !result.isEmpty()) {
            FoodStacks.stampFromSlots(result, input.items());
        }
    }
}
