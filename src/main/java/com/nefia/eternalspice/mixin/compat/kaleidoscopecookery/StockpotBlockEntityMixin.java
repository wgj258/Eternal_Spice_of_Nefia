package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * The sugar-syrup serving path calls recipe.result() directly instead of assemble(), so the
 * candied skewer would otherwise lose the sugar base's data and the carrier skewer's snapshot.
 * Combine the already assembled pot result (sugar) with the actual carrier stack.
 */
@Mixin(value = StockpotBlockEntity.class, remap = false)
public abstract class StockpotBlockEntityMixin {
    @Shadow
    private ItemStack result;

    @Inject(method = "getSyrupResult", at = @At("RETURN"))
    private void nefia$stampSyrupResult(Level level, ItemStack carrier,
                                        CallbackInfoReturnable<ItemStack> cir) {
        if (level.isClientSide()) return;
        ItemStack output = cir.getReturnValue();
        if (output == null || output.isEmpty()) return;
        FoodStacks.stampFromSlots(output, List.of(this.result, carrier));
    }
}
