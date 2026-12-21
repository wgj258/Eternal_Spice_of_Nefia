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
 * Captures FOOD_NATURES on a successfully placed BlockItem into the per-level placed-food
 * sidecar. The hook runs when {@code placeBlock} returns true, which is the success path of
 * {@code BlockItem.place} for both survival and creative players (creative skips shrink(1), so a
 * shrink-based capture would miss it). Successful placements without a snapshot also clear a
 * stale entry at that position.
 *
 * <p>The hook is completely stateless. BlockItem is a shared singleton and the same instance is
 * used by the client's placement prediction and by the integrated server thread; the previous
 * HEAD/RETURN implementation kept the pending stack, position and level in instance fields, so a
 * client-side HEAD could clear the fields between the server's HEAD and RETURN and silently drop
 * the snapshot. It was also wrong for a re-entrant placement. Reading the context and the
 * pre-shrink stack from this method's own arguments avoids all shared state. The context passed
 * to placeBlock is the result of {@code updatePlacementContext()}, so its clicked position is the
 * final one.</p>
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
        FoodData data = ModComponents.get(stack);
        PlacedFoodData.put(level, pos, data == null ? FoodData.EMPTY : data);
    }
}
