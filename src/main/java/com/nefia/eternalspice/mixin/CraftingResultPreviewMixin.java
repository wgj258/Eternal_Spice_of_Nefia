package com.nefia.eternalspice.mixin;

import com.nefia.eternalspice.recipe.FoodStacks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Both CraftingMenu (3x3) and InventoryMenu (2x2) build their result preview through
 * CraftingMenu.slotChangedCraftingGrid. Stamp the preview before it is stored and sent to the
 * client. This is essential for shift-click crafting: vanilla copies/moves the preview stack
 * before firing ItemCraftedEvent, so stamping only in that event is too late and also makes the
 * preview unable to merge with already-stamped output.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingResultPreviewMixin {
    @Redirect(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private static void nefia$stampPreviewBeforeSend(ResultContainer resultSlots, int slot, ItemStack stack,
                                                     AbstractContainerMenu menu, Level level, Player player,
                                                     CraftingContainer craftSlots, ResultContainer originalResultSlots,
                                                     RecipeHolder<CraftingRecipe> recipeHolder) {
        FoodStacks.stampFromContainer(stack, craftSlots);
        resultSlots.setItem(slot, stack);
    }
}
