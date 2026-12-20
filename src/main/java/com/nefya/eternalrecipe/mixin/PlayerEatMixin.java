package com.nefya.eternalrecipe.mixin;

import com.nefya.eternalrecipe.player.PlayerNutrition;
import com.nefya.eternalrecipe.player.GourmetProgress;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Captures the hunger level immediately before Player.eat and awards food-nurture points
 * from the actual delta after the bite. Saturation is never consulted.
 */
@Mixin(Player.class)
public abstract class PlayerEatMixin {
    @Unique
    private int nefya$foodLevelBefore;
    @Unique
    private ItemStack nefya$foodBefore = ItemStack.EMPTY;

    @Inject(method = "eat", at = @At("HEAD"))
    private void nefya$beforeEat(Level level, ItemStack stack,
                                 CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide) {
            Player self = (Player) (Object) this;
            this.nefya$foodLevelBefore = self.getFoodData().getFoodLevel();
            this.nefya$foodBefore = stack.copy();
        }
    }

    @Inject(method = "eat", at = @At("RETURN"))
    private void nefya$afterEat(Level level, ItemStack stack,
                                CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide) {
            Player self = (Player) (Object) this;
            int restored = Math.max(0, self.getFoodData().getFoodLevel() - this.nefya$foodLevelBefore);
            ItemStack eaten = this.nefya$foodBefore;
            this.nefya$foodBefore = ItemStack.EMPTY;
            FoodProperties food = eaten.getFoodProperties(self);
            if (food != null && food.getNutrition() > 0) GourmetProgress.recordEaten(self, eaten);
            PlayerNutrition.afterEating(self, eaten, restored);
        }
    }
}
