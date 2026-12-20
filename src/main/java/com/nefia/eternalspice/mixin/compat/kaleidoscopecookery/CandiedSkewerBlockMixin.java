package com.nefia.eternalspice.mixin.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.CandiedSkewerBlock;
import com.nefia.eternalspice.placed.PlacedFoodData;
import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Taking candied skewers from a placed stack carries the placed snapshot; last-take clears it. */
@Mixin(value = CandiedSkewerBlock.class, remap = false)
public abstract class CandiedSkewerBlockMixin {
    @Shadow
    public abstract IntegerProperty getCountProperty();

    @Redirect(method = "m_6227_", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private void nefia$stampGivenSkewer(Player recipient, ItemStack given, BlockState state,
                                        Level level, BlockPos pos, Player player, InteractionHand hand,
                                        BlockHitResult hit) {
        if (level.isClientSide) return;
        nefia$stampAndMaybeClear(given, state, level, pos);
        ItemHandlerHelper.giveItemToPlayer(recipient, given);
    }

    @Redirect(method = "m_6227_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;m_152435_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/item/ItemStack;)V"))
    private void nefia$stampPoppedSkewer(Level calledLevel, BlockPos calledPos, Direction direction, ItemStack given,
                                         BlockState state, Level level, BlockPos pos,
                                         Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return;
        nefia$stampAndMaybeClear(given, state, level, pos);
        Block.popResourceFromFace(calledLevel, calledPos, direction, given);
    }

    private void nefia$stampAndMaybeClear(ItemStack given, BlockState state, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        FoodStacks.applyStoredSnapshot(given, PlacedFoodData.getAt(serverLevel, pos));
        if (state.getValue(getCountProperty()) <= 1) PlacedFoodData.remove(serverLevel, pos);
    }
}
