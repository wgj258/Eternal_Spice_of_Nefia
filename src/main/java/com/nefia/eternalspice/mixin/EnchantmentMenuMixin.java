package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.EnchantmentBonusContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Unique
    private Player nefia$owner;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN"))
    private void nefia$captureOwner(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.nefia$owner = inventory.player;
    }

    /*
     * Both places that compute costs/enchantments wrap the whole ContainerLevelAccess.execute
     * call. The context therefore covers every EnchantmentHelper call inside the lambda and is
     * released in EnchantmentBonusContext.run's finally block on both normal and exceptional
     * exits. (Injecting at HEAD/RETURN only covers the normal return path and leaks the owner.)
     */
    @WrapOperation(method = "slotsChanged", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"))
    private void nefia$runSlotsWithOwner(ContainerLevelAccess access, BiConsumer<Level, BlockPos> action,
                                        Operation<Void> original, Container container) {
        EnchantmentBonusContext.run(this.nefia$owner, () -> original.call(access, action));
    }

    @WrapOperation(method = "clickMenuButton", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"))
    private void nefia$runClickWithOwner(ContainerLevelAccess access, BiConsumer<Level, BlockPos> action,
                                         Operation<Void> original, Player player, int slot) {
        EnchantmentBonusContext.run(this.nefia$owner, () -> original.call(access, action));
    }
}
