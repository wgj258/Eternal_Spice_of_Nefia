package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.MillstoneBlockEntity;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Kaleidoscope millstone inserts random by-products directly rather than calling assemble. */
@Mixin(value = MillstoneBlockEntity.class, remap = false)
public abstract class MillstoneBlockEntityMixin {
    @Shadow
    private ItemStack input;

    @Redirect(method = "lambda$tick$3", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;insertItemStacked(Lnet/minecraftforge/items/IItemHandler;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nefia$stampBeforeInsert(IItemHandler handler, ItemStack stack, boolean simulate) {
        ItemStack stamped = stack.copy();
        FoodStacks.stampFromSingle(stamped, this.input);
        return ItemHandlerHelper.insertItemStacked(handler, stamped, simulate);
    }
}
