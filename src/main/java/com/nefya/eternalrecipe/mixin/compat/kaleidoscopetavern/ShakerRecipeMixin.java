package com.nefya.eternalrecipe.mixin.compat.kaleidoscopetavern;

import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
import com.nefya.eternalrecipe.recipe.FoodStacks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShakerRecipe.class, remap = false)
public abstract class ShakerRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefya$stampShaker(SimpleContainer input, RegistryAccess registries,
                                   CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromContainer(cir.getReturnValue(), input);
    }
}
