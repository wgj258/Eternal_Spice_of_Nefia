package com.nefya.eternalrecipe.mixin;

import com.nefya.eternalrecipe.core.FoodData;
import com.nefya.eternalrecipe.placed.PlacedFoodData;
import com.nefya.eternalrecipe.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Captures FOOD_NATURES on a successfully placed BlockItem (before its stack shrinks) into the
 * per-level placed-food sidecar. Successful placements without a snapshot also clear a stale
 * entry at that position. This call is only reached on the success path of BlockItem.place.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemPlacementMixin {
    @Redirect(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;consume(ILnet/minecraft/world/entity/LivingEntity;)V"))
    private void nefya$capturePlacedFood(ItemStack stack, int amount, LivingEntity consumer,
                                          BlockPlaceContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos();
            BlockState placed = level.getBlockState(pos);
            FoodData data = stack.get(ModComponents.FOOD_NATURES.get());
            PlacedFoodData.put(level, pos, data == null ? FoodData.EMPTY : data);
        }
        stack.consume(amount, consumer);
    }
}
