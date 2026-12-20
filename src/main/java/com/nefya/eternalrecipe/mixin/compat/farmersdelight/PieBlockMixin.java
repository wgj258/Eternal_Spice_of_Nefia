package com.nefya.eternalrecipe.mixin.compat.farmersdelight;

import com.nefya.eternalrecipe.core.FoodData;
import com.nefya.eternalrecipe.placed.PlacedFoodData;
import com.nefya.eternalrecipe.player.PlayerNutrition;
import com.nefya.eternalrecipe.player.GourmetProgress;
import com.nefya.eternalrecipe.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import vectorwing.farmersdelight.common.utility.ItemUtils;

/** Farmer's Delight pies: direct bites and knife-cut slices both preserve the placed snapshot. */
@Mixin(value = PieBlock.class, remap = false)
public abstract class PieBlockMixin {
    @Redirect(method = "consumeBite", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;m_38712_(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/ItemStack;)V"))
    private void nefya$awardPieBite(net.minecraft.world.food.FoodData hunger, Item item, ItemStack slice,
                                     Level level, BlockPos pos, BlockState state, Player player) {
        int before = hunger.getFoodLevel();
        FoodData stored = level instanceof ServerLevel serverLevel
                ? PlacedFoodData.getAt(serverLevel, pos) : FoodData.EMPTY;
        hunger.eat(item, slice);
        if (level instanceof ServerLevel) {
            GourmetProgress.recordEaten(player, ((PieBlock)(Object)this).getPieSliceItem());
        }
        if (!stored.isEmpty()) {
            PlayerNutrition.afterEating(player, stored, Math.max(0, hunger.getFoodLevel() - before));
        }
    }

    @Redirect(method = "cutSlice", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/block/PieBlock;getPieSliceItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nefya$stampPieSlice(PieBlock block, Level level, BlockPos pos, BlockState state,
                                          Player player, Item knife) {
        ItemStack original = block.getPieSliceItem();
        if (level instanceof ServerLevel serverLevel) {
            FoodStacks.applyStoredSnapshot(original, PlacedFoodData.getAt(serverLevel, pos));
        }
        return original;
    }

    /**
     * The client also runs cutSlice() for prediction, but cannot see the placed snapshot. Let
     * only the server spawn the slice entity (with its stamped stack); otherwise the client
     * spawns a plain slice in addition to the server's stamped one.
     */
    @Redirect(method = "cutSlice", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/utility/ItemUtils;spawnItemEntity(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;DDDDDD)V"))
    private void nefya$skipClientPieSliceEntity(Level level, ItemStack stack, double x, double y, double z,
                                                double xSpeed, double ySpeed, double zSpeed) {
        if (level.isClientSide) return;
        ItemUtils.spawnItemEntity(level, stack, x, y, z, xSpeed, ySpeed, zSpeed);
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
                                   CallbackInfoReturnable<InteractionResult> cir) {
        if (level instanceof ServerLevel serverLevel && level.getBlockState(pos).isAir()) {
            PlacedFoodData.remove(serverLevel, pos);
        }
    }
}
