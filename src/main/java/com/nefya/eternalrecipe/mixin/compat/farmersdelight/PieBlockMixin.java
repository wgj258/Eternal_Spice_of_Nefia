package com.nefya.eternalrecipe.mixin.compat.farmersdelight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.nefya.eternalrecipe.core.FoodData;
import com.nefya.eternalrecipe.placed.PlacedFoodData;
import com.nefya.eternalrecipe.player.PlayerNutrition;
import com.nefya.eternalrecipe.player.GourmetProgress;
import com.nefya.eternalrecipe.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.PieBlock;

/** Farmer's Delight pies: direct bites and knife-cut slices both preserve the placed snapshot. */
@Mixin(value = PieBlock.class, remap = false)
public abstract class PieBlockMixin {
    @Redirect(method = "consumeBite", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;eat(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void nefya$awardPieBite(net.minecraft.world.food.FoodData hunger, FoodProperties food,
                                     Level level, BlockPos pos, BlockState state, Player player) {
        int before = hunger.getFoodLevel();
        FoodData stored = level instanceof ServerLevel serverLevel
                ? PlacedFoodData.getAt(serverLevel, pos) : FoodData.EMPTY;
        hunger.eat(food);
        if (level instanceof ServerLevel) {
            GourmetProgress.recordEaten(player, ((PieBlock)(Object)this).getPieSliceItem());
        }
        if (!stored.isEmpty()) {
            PlayerNutrition.afterEating(player, stored, Math.max(0, hunger.getFoodLevel() - before));
        }
    }

    @ModifyExpressionValue(method = "cutSlice", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/block/PieBlock;getPieSliceItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nefya$stampPieSlice(ItemStack original, Level level, BlockPos pos, BlockState state,
                                          Player player, Item knife) {
        if (level instanceof ServerLevel serverLevel) {
            FoodStacks.applyStoredSnapshot(original, PlacedFoodData.getAt(serverLevel, pos));
        }
        return original;
    }

    @Inject(method = "consumeBite", at = @At("RETURN"))
    private void nefya$clearEatenPie(Level level, BlockPos pos, BlockState state, Player player,
                                     CallbackInfoReturnable<InteractionResult> cir) {
        if (level instanceof ServerLevel serverLevel && level.getBlockState(pos).isAir()) {
            PlacedFoodData.remove(serverLevel, pos);
        }
    }

    @Inject(method = "cutSlice", at = @At("RETURN"))
    private void nefya$clearCutPie(Level level, BlockPos pos, BlockState state, Player player, Item knife,
                                   CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (level instanceof ServerLevel serverLevel && level.getBlockState(pos).isAir()) {
            PlacedFoodData.remove(serverLevel, pos);
        }
    }
}
