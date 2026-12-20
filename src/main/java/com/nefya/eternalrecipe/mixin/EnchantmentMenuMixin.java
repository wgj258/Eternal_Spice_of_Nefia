package com.nefya.eternalrecipe.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Unique
    private Player nefya$owner;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN"))
    private void nefya$captureOwner(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.nefya$owner = inventory.player;
    }

    @Inject(method = "slotsChanged", at = @At("HEAD"))
    private void nefya$enterSlots(Container container, CallbackInfo ci) {
        EnchantmentBonusContext.enter(this.nefya$owner);
    }

    @Inject(method = "slotsChanged", at = @At("RETURN"))
    private void nefya$leaveSlots(Container container, CallbackInfo ci) {
        EnchantmentBonusContext.leave();
    }

    @Inject(method = "getEnchantmentList", at = @At("HEAD"))
    private void nefya$enterList(RegistryAccess registryAccess, ItemStack stack, int slot, int cost,
                                 CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        EnchantmentBonusContext.enter(this.nefya$owner);
    }

    @Inject(method = "getEnchantmentList", at = @At("RETURN"))
    private void nefya$leaveList(RegistryAccess registryAccess, ItemStack stack, int slot, int cost,
                                 CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        EnchantmentBonusContext.leave();
    }
}
