package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.TeapotContainer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.TeapotRecipe;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TeapotRecipe.class, remap = false)
public abstract class TeapotRecipeMixin {
    @Inject(method = "assemble", at = @At("RETURN"))
    private void nefia$stampTea(TeapotContainer input, RegistryAccess provider,
                               CallbackInfoReturnable<ItemStack> cir) {
        FoodStacks.stampFromContainer(cir.getReturnValue(), input);
    }
}
