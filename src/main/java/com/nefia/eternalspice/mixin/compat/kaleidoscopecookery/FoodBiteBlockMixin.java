package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.player.GourmetProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** KSC food-bite blocks (the placed forms of bowl-block meals) award using their placed snapshot. */
@Mixin(value = FoodBiteBlock.class, remap = false)
public abstract class FoodBiteBlockMixin {
    @Redirect(method = "eat", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;m_38707_(IF)V"))
    private void nefia$awardFoodBite(net.minecraft.world.food.FoodData hunger, int nutrition, float saturation,
                                     Level level, BlockPos pos, BlockState state, Player player) {
        int before = hunger.getFoodLevel();
        FoodData stored = level instanceof ServerLevel serverLevel
                ? PlacedFoodData.getAt(serverLevel, pos) : FoodData.EMPTY;
        hunger.eat(nutrition, saturation);
        if (level instanceof ServerLevel) {
            GourmetProgress.recordEaten(player, new ItemStack(state.getBlock().asItem()));
        }
        if (!stored.isEmpty()) {
            PlayerNutrition.afterEating(player, stored, Math.max(0, hunger.getFoodLevel() - before));
        }
    }
}
