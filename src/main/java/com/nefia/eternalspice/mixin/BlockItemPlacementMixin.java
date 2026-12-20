package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Captures FOOD_NATURES on a successfully placed BlockItem into the per-level placed-food
 * sidecar. We deliberately do NOT hook ItemStack.shrink here: 1.20.1 BlockItem.place skips
 * shrink(1) in creative mode (instabuild), so a shrink-based capture silently does nothing
 * for creative players. Remember the pre-placement stack at HEAD, then commit the snapshot
 * at RETURN only when the placement result consumes the action. This works for both
 * survival (where the stack has already shrunk/emptied) and creative (where it is untouched).
 * Successful placements without a snapshot also clear a stale entry at that position.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemPlacementMixin {
    @Unique
    private ItemStack nefia$placingStack = ItemStack.EMPTY;
    @Unique
    private BlockPos nefia$placingPos;
    @Unique
    private ServerLevel nefia$placingLevel;

    @Inject(method = "place", at = @At("HEAD"))
    private void nefia$rememberFoodToPlace(BlockPlaceContext context,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        nefia$placingStack = ItemStack.EMPTY;
        nefia$placingPos = null;
        nefia$placingLevel = null;
        if (context.getLevel() instanceof ServerLevel level) {
            nefia$placingStack = context.getItemInHand().copy();
            nefia$placingPos = context.getClickedPos();
            nefia$placingLevel = level;
        }
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void nefia$capturePlacedFood(BlockPlaceContext context,
                                         CallbackInfoReturnable<InteractionResult> cir) {
        ServerLevel level = nefia$placingLevel;
        BlockPos pos = nefia$placingPos;
        ItemStack stack = nefia$placingStack;
        nefia$placingStack = ItemStack.EMPTY;
        nefia$placingPos = null;
        nefia$placingLevel = null;
        InteractionResult result = cir.getReturnValue();
        if (level == null || pos == null || result == null || !result.consumesAction()) return;
        FoodData data = ModComponents.get(stack);
        PlacedFoodData.put(level, pos, data == null ? FoodData.EMPTY : data);
    }
}
