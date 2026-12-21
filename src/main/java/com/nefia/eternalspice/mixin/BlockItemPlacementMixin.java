package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Captures FOOD_NATURES on a successfully placed BlockItem (before its stack shrinks) into the
 * per-level placed-food sidecar. Successful placements without a snapshot also clear a stale
 * entry at that position.
 *
 * <p>This is hooked on {@code placeBlock(BlockPlaceContext, BlockState)} rather than on
 * {@code place}: the context handed to placeBlock is the result of
 * {@code updatePlacementContext()}, so {@code getClickedPos()} is the final position even for
 * block items that adjust their placement context. The hook is completely stateless: BlockItem
 * is a shared singleton, so keeping pending placement data in instance fields raced between the
 * client's placement prediction and the integrated server thread (and was also wrong for a
 * re-entrant placement). Here the context and the pre-shrink stack are read from the method's own
 * arguments, which are local to the calling thread.</p>
 */
@Mixin(BlockItem.class)
public abstract class BlockItemPlacementMixin {
    @Inject(method = "placeBlock", at = @At("RETURN"))
    private void nefia$capturePlacedFood(BlockPlaceContext context, BlockState state,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        if (!(context.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        FoodData data = stack.get(ModComponents.FOOD_NATURES.get());
        PlacedFoodData.put(level, pos, data == null ? FoodData.EMPTY : data);
    }
}
