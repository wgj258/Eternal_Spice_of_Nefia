package com.nefia.eternalspice.mixin.compat.crockpot;

import com.nefia.eternalspice.recipe.FoodStacks;
import com.sihenzhang.crockpot.recipe.cooking.CrockPotCookingRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Crock Pot: the four ingredient stacks contribute their actual food-nurture snapshots to the dish. */
@Mixin(value = CrockPotCookingRecipe.class, remap = false)
public abstract class CrockpotCookingRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampCrockpotResult(CrockPotCookingRecipe.Wrapper input, RegistryAccess registries,
                                           CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result != null && !result.isEmpty()) {
            List<ItemStack> stacks = new ArrayList<>(input.getContainerSize());
            for (int i = 0; i < input.getContainerSize(); i++) stacks.add(input.getItem(i));
            FoodStacks.stampFromSlots(result, stacks);
        }
    }
}
