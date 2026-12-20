package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.common.block.FeastBlock;

/** A feast serving item inherits the snapshot saved when its block was placed. */
@Mixin(value = FeastBlock.class, remap = false)
public abstract class FeastBlockMixin {
    @ModifyExpressionValue(method = "takeServing", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/block/FeastBlock;getServingItem(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nefia$stampServing(ItemStack original, LevelAccessor accessor, BlockPos pos,
                                         BlockState state, Player player, InteractionHand hand) {
        if (accessor instanceof ServerLevel level) {
            FoodStacks.applyStoredSnapshot(original, PlacedFoodData.getAt(level, pos));
        }
        return original;
    }
}
