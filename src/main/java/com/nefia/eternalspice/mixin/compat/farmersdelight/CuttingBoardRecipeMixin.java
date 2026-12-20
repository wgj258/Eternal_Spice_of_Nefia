package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput;

import java.util.List;

/** Farmer's Delight cutting board: every rolled output copies the actual cut ingredient's data. */
@Mixin(value = CuttingBoardRecipe.class, remap = false)
public abstract class CuttingBoardRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampAssembled(CuttingBoardRecipeInput input, HolderLookup.Provider provider,
                                     CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromSingle(cir.getReturnValue(), input.item());
    }

    @Inject(method = "rollResults", at = @At("RETURN"))
    private void nefia$stampRolled(RandomSource random, int fortuneLevel, RecipeWrapper inventory,
                                   CallbackInfoReturnable<List<ItemStack>> cir) {
        ItemStack input = inventory.size() > 0 ? inventory.getItem(0) : ItemStack.EMPTY;
        for (ItemStack output : cir.getReturnValue()) {
            FoodStacks.stampFromSingle(output, input);
        }
    }
}
