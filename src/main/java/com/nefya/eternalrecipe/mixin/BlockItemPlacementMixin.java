package com.nefya.eternalrecipe.mixin;

import com.nefya.eternalrecipe.core.FoodData;
import com.nefya.eternalrecipe.placed.PlacedFoodData;
import com.nefya.eternalrecipe.registry.ModComponents;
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
    private ItemStack nefya$placingStack = ItemStack.EMPTY;
    @Unique
    private BlockPos nefya$placingPos;
    @Unique
    private ServerLevel nefya$placingLevel;

    @Inject(method = "place", at = @At("HEAD"))
    private void nefya$rememberFoodToPlace(BlockPlaceContext context,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        nefya$placingStack = ItemStack.EMPTY;
        nefya$placingPos = null;
        nefya$placingLevel = null;
        if (context.getLevel() instanceof ServerLevel level) {
            nefya$placingStack = context.getItemInHand().copy();
            nefya$placingPos = context.getClickedPos();
            nefya$placingLevel = level;
        }
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void nefya$capturePlacedFood(BlockPlaceContext context,
                                         CallbackInfoReturnable<InteractionResult> cir) {
        ServerLevel level = nefya$placingLevel;
        BlockPos pos = nefya$placingPos;
        ItemStack stack = nefya$placingStack;
        nefya$placingStack = ItemStack.EMPTY;
        nefya$placingPos = null;
        nefya$placingLevel = null;
        InteractionResult result = cir.getReturnValue();
        if (level == null || pos == null || result == null || !result.consumesAction()) return;
        FoodData data = ModComponents.get(stack);
        PlacedFoodData.put(level, pos, data == null ? FoodData.EMPTY : data);
    }
}
