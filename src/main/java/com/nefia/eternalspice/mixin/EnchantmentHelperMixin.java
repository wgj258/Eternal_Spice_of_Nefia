package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.EnchantmentBonusContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Adds the player's magic-derived enchantment power without altering item base values. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Redirect(method = "getEnchantmentCost", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentValue()I", remap = false))
    private static int nefia$boostEnchantmentCost(ItemStack stack) {
        int base = stack.getEnchantmentValue();
        return base > 0 ? base + EnchantmentBonusContext.currentBonus() : base;
    }

    @Redirect(method = "selectEnchantment", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentValue()I", remap = false))
    private static int nefia$boostEnchantmentSelection(ItemStack stack) {
        int base = stack.getEnchantmentValue();
        return base > 0 ? base + EnchantmentBonusContext.currentBonus() : base;
    }
}
