package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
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
 *
 * <p>All four 1.20.1 overloads must be covered: the 3-arg and 4-arg variants build their loot
 * list with {@code Block.getDrops(BlockState, ServerLevel, BlockPos, BlockEntity)} directly
 * instead of delegating to the 7-arg variant (which is what the 6-arg variant funnels into).
 * Vanilla's candle cake, rails, diodes, leaves, redstone, sponge, pistons, snow layers and
 * fluids, as well as Farmer's Delight's knife, call one of those shorter overloads.</p>
 */
@Mixin(Block.class)
public abstract class BlockDropResourcesMixin {
    @Redirect(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private static List<ItemStack> nefia$stampBrokenFoodDrops(BlockState state, ServerLevel level, BlockPos pos,
                                                                 @Nullable BlockEntity blockEntity,
                                                                 @Nullable Entity entity, ItemStack tool) {
        return nefia$stampDrops(state, level, pos,
                Block.getDrops(state, level, pos, blockEntity, entity, tool));
    }

    @Redirect(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)Ljava/util/List;"))
    private static List<ItemStack> nefia$stampBrokenFoodDrops3(BlockState state, ServerLevel level, BlockPos pos,
                                                                 @Nullable BlockEntity blockEntity) {
        return nefia$stampDrops(state, level, pos, Block.getDrops(state, level, pos, blockEntity));
    }

    @Redirect(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)Ljava/util/List;"))
    private static List<ItemStack> nefia$stampBrokenFoodDrops4(BlockState state, ServerLevel level, BlockPos pos,
                                                                 @Nullable BlockEntity blockEntity) {
        return nefia$stampDrops(state, level, pos, Block.getDrops(state, level, pos, blockEntity));
    }

    private static List<ItemStack> nefia$stampDrops(BlockState state, ServerLevel level, BlockPos pos,
                                                      List<ItemStack> drops) {
        FoodData stored = PlacedFoodData.getAt(level, pos);
        if (stored.isEmpty()) return drops;
        // Eating a candle cake replaces it with a partly eaten CakeBlock and then calls the
        // 3-arg dropResources for the candle. That drop must not consume the meal snapshot:
        // the remaining cake slices still need it. A normally broken candle cake leaves air
        // (or another block) at pos, so it still releases and clears the snapshot below.
        if (state.getBlock() instanceof CandleCakeBlock
                && level.getBlockState(pos).getBlock() instanceof CakeBlock) {
            return drops;
        }
        for (ItemStack stack : drops) {
            if (FoodStacks.isFoodCarrier(stack)) FoodStacks.applyStoredSnapshot(stack, stored);
        }
        PlacedFoodData.remove(level, pos);
        return drops;
    }
}
