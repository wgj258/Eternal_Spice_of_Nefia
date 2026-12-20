package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.StackableFoodBlock;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Taking one item from a KSC stackable food block carries the block's saved snapshot. */
@Mixin(value = StackableFoodBlock.class, remap = false)
public abstract class StackableFoodBlockMixin {
    @Redirect(method = "m_6227_", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private void nefia$stampTakenItem(Player recipient, ItemStack given, BlockState state,
                                      Level level, BlockPos pos, Player player, InteractionHand hand,
                                      BlockHitResult hit) {
        // Client-side prediction has no placed snapshot. Suppress its plain stack so the server
        // can merge the stamped one into an existing stack without leaving a ghost behind.
        if (level.isClientSide) return;
        if (level instanceof ServerLevel serverLevel) {
            FoodStacks.applyStoredSnapshot(given, PlacedFoodData.getAt(serverLevel, pos));
            if (level.getBlockState(pos).isAir()) PlacedFoodData.remove(serverLevel, pos);
        }
        ItemHandlerHelper.giveItemToPlayer(recipient, given);
    }
}
