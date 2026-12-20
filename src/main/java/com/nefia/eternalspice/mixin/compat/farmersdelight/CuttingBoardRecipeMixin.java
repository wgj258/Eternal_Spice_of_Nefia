package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

import java.util.List;

/** Farmer's Delight cutting board: every rolled output copies the actual cut ingredient's data. */
@Mixin(value = CuttingBoardRecipe.class, remap = false)
public abstract class CuttingBoardRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampAssembled(RecipeWrapper inventory, RegistryAccess provider,
                                     CallbackInfoReturnable<ItemStack> cir) {
        ItemStack input = inventory.getContainerSize() > 0 ? inventory.getItem(0) : ItemStack.EMPTY;
        FoodStacks.stampFromSingle(cir.getReturnValue(), input);
    }

    @Inject(method = "rollResults", at = @At("RETURN"))
    private void nefia$stampRolled(RandomSource random, int fortuneLevel, RecipeWrapper inventory,
                                   CallbackInfoReturnable<List<ItemStack>> cir) {
        ItemStack input = inventory.getContainerSize() > 0 ? inventory.getItem(0) : ItemStack.EMPTY;
        for (ItemStack output : cir.getReturnValue()) {
            FoodStacks.stampFromSingle(output, input);
        }
    }
}
