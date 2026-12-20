package com.nefya.eternalrecipe.mixin;

import com.nefya.eternalrecipe.config.Growth;
import com.nefya.eternalrecipe.config.RuleManager;
import com.nefya.eternalrecipe.core.Nutrient;
import com.nefya.eternalrecipe.player.PlayerNutrition;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the charisma purchase-price modifier at the same moment vanilla applies
 * reputation/Hero-of-the-Village pricing. Vanilla resets specialPriceDiff when trading stops.
 */
@Mixin(Villager.class)
public abstract class VillagerDiscountMixin {
    @Inject(method = "startTrading", at = @At("RETURN"))
    private void nefya$applyCharismaDiscount(Player player, CallbackInfo ci) {
        Growth growth = RuleManager.current().growth(Nutrient.CHARISMA);
        int level = growth.levelFor(PlayerNutrition.getPoints(player)[Nutrient.CHARISMA.ordinal()]);
        if (level <= 0) return;
        double discount = level * growth.bonus("villager_price_percent") / 100.0D;
        double multiplier = Math.max(0.0D, 1.0D + discount);
        Villager self = (Villager) (Object) this;
        for (MerchantOffer offer : self.getOffers()) {
            int oldCost = offer.getCostA().getCount();
            int maxStack = offer.getCostA().getMaxStackSize();
            int newCost = Math.max(1, Math.min(maxStack, (int) Math.floor(oldCost * multiplier + 0.5D)));
            offer.addToSpecialPriceDiff(newCost - oldCost);
        }
    }
}
