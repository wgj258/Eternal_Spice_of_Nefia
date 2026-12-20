package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.PlateBlock;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Consumer;

/** KSC plate servings (whether given to the player or popped out) receive the plate's snapshot. */
@Mixin(value = PlateBlock.class, remap = false)
public abstract class PlateBlockMixin {
    @Redirect(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", ordinal = 0))
    private void nefia$stampGivenServings(List<ItemStack> stacks, Consumer<ItemStack> action,
                                          ItemStack itemInHand, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        nefia$stampStacks(stacks, level, pos);
        for (ItemStack stack : stacks) action.accept(stack);
    }

    @Redirect(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", ordinal = 1))
    private void nefia$stampPoppedServings(List<ItemStack> stacks, Consumer<ItemStack> action,
                                           ItemStack itemInHand, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        nefia$stampStacks(stacks, level, pos);
        for (ItemStack stack : stacks) action.accept(stack);
    }

    /** Refilling a partially eaten plate mixes the incoming item into the per-serving average. */
    @Redirect(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void nefia$recordRefill(ItemStack heldStack, int amount, ItemStack itemInHand, BlockState state,
                                    Level level, BlockPos pos, Player player, InteractionHand hand,
                                    BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            int count = state.getValue(((PlateBlock)(Object)this).getServingsProperty());
            FoodData current = PlacedFoodData.getAt(serverLevel, pos);
            FoodData incoming = FoodStacks.effective(heldStack);
            PlacedFoodData.put(serverLevel, pos, FoodStacks.combineServing(current, count, incoming));
        }
        heldStack.shrink(amount);
    }

    /** Once the final serving is taken, the remaining empty plate must not remember the dish. */
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void nefia$clearEmptyPlate(ItemStack itemInHand, BlockState state, Level level, BlockPos pos,
                                        Player player, InteractionHand hand, BlockHitResult hitResult,
                                        CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState now = level.getBlockState(pos);
            if (now.getBlock() instanceof PlateBlock plate && now.getValue(plate.getServingsProperty()) <= 0) {
                PlacedFoodData.remove(serverLevel, pos);
            }
        }
    }

    private static void nefia$stampStacks(List<ItemStack> stacks, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        FoodData data = PlacedFoodData.getAt(serverLevel, pos);
        if (data.isEmpty()) return;
        for (ItemStack stack : stacks) FoodStacks.applyStoredSnapshot(stack, data);
    }
}
