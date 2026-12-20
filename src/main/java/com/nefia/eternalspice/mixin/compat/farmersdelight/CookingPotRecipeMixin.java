package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.ArrayList;
import java.util.List;

/** Farmer's Delight cooking pot: first six slots are the consumed ingredient slots. */
@Mixin(value = CookingPotRecipe.class, remap = false)
public abstract class CookingPotRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampCookingPot(RecipeWrapper inventory, RegistryAccess provider,
                                       CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result == null || result.isEmpty()) return;
        int slots = Math.min(6, inventory.getContainerSize());
        List<ItemStack> ingredients = new ArrayList<>(slots);
        for (int i = 0; i < slots; i++) ingredients.add(inventory.getItem(i));
        FoodStacks.stampFromSlots(result, ingredients);
    }
}
