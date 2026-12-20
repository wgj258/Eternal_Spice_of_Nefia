package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.player.PlayerNutrition;
import com.nefia.eternalspice.player.GourmetProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Vanilla cake (including candle-cake bites routed through CakeBlock.eat) keeps its placed data. */
@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin {
    @Redirect(method = "eat", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodData;eat(IF)V"))
    private static void nefia$awardCakeSlice(net.minecraft.world.food.FoodData hunger, int nutrition,
                                              float saturation, LevelAccessor accessor, BlockPos pos,
                                              BlockState state, Player player) {
        int before = hunger.getFoodLevel();
        if (accessor instanceof ServerLevel level) {
            com.nefia.eternalspice.core.FoodData stored = PlacedFoodData.getAt(level, pos);
            BlockState actual = level.getBlockState(pos);
            hunger.eat(nutrition, saturation);
            int restored = Math.max(0, hunger.getFoodLevel() - before);
            GourmetProgress.recordEaten(player, new ItemStack(Items.CAKE));
            if (!stored.isEmpty()) PlayerNutrition.afterEating(player, stored, restored);
            if (actual.getBlock() instanceof CakeBlock && actual.getValue(CakeBlock.BITES) >= 6) {
                PlacedFoodData.remove(level, pos);
            }
            return;
        }
        hunger.eat(nutrition, saturation);
    }
}
