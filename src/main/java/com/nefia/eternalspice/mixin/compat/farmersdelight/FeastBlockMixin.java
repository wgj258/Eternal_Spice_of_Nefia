package com.nefia.eternalspice.mixin.compat.farmersdelight;

import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.common.block.FeastBlock;

/** A feast serving item inherits the snapshot saved when its block was placed. */
@Mixin(value = FeastBlock.class, remap = false)
public abstract class FeastBlockMixin {
    @Redirect(method = "takeServing", at = @At(value = "INVOKE",
            target = "Lvectorwing/farmersdelight/common/block/FeastBlock;getServingItem(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nefia$stampServing(FeastBlock block, BlockState servingState, Level level, BlockPos pos,
                                         BlockState state, Player player, InteractionHand hand) {
        ItemStack original = block.getServingItem(servingState);
        if (level instanceof ServerLevel serverLevel) {
            FoodStacks.applyStoredSnapshot(original, PlacedFoodData.getAt(serverLevel, pos));
        }
        return original;
    }

    /**
     * FD's 1.20.1 FeastBlock.use calls takeServing on the client as prediction. On the client we
     * cannot read the server-side placed snapshot, so adding the plain serving would create a
     * second, data-less stack whenever a stamped serving already exists in the inventory (the
     * server merges its stamped serving into the old stack, leaving the client's extra slot as a
     * ghost). Let the server add/drop the real serving and keep the client inventory untouched.
     */
    @Redirect(method = "takeServing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;m_36054_(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean nefia$skipClientPredictionAdd(Inventory inventory, ItemStack stack) {
        if (inventory.player.level().isClientSide) return true;
        return inventory.add(stack);
    }
}
