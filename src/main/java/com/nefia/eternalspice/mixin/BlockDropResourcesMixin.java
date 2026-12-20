package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Forge 1.20.1 has no BlockDropsEvent. Intercept the loot list inside Block.dropResources
 * instead, stamp stored food snapshot(s) onto carrier drops, and clear the sidecar entry.
 */
@Mixin(Block.class)
public abstract class BlockDropResourcesMixin {
    @Redirect(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private static List<ItemStack> nefia$stampBrokenFoodDrops(BlockState state, ServerLevel level, BlockPos pos,
                                                                 @Nullable BlockEntity blockEntity,
                                                                 @Nullable Entity entity, ItemStack tool) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, blockEntity, entity, tool);
        FoodData stored = PlacedFoodData.getAt(level, pos);
        if (!stored.isEmpty()) {
            for (ItemStack stack : drops) {
                if (FoodStacks.isFoodCarrier(stack)) FoodStacks.applyStoredSnapshot(stack, stored);
            }
            PlacedFoodData.remove(level, pos);
        }
        return drops;
    }
}
