package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Kaleidoscope 1.7 chopping board stores a list of outputs on placing the ingredient. */
@Mixin(value = ChoppingBoardBlockEntity.class, remap = false)
public abstract class ChoppingBoardBlockEntityMixin {
    @Shadow
    private ItemStack currentCutStack;
    @Shadow
    private List<ItemStack> results;

    @Inject(method = "onPutItem", at = @At("RETURN"))
    private void nefia$stampStoredResults(Level level, LivingEntity user, ItemStack putOnItem,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || level.isClientSide || this.results == null || this.results.isEmpty()) return;
        ItemStack source = this.currentCutStack.isEmpty() ? putOnItem : this.currentCutStack;
        List<ItemStack> stamped = new ArrayList<>(this.results.size());
        for (ItemStack result : this.results) {
            ItemStack copy = result.copy();
            FoodStacks.stampFromSingle(copy, source);
            stamped.add(copy);
        }
        this.results = stamped;
    }
}
