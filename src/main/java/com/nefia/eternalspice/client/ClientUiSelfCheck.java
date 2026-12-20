package com.nefia.eternalspice.client;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.network.ClientState;
import com.nefia.eternalspice.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

/**
 * Developer-only UI smoke check, enabled by -Dnefia.uiCheck=true. It is not registered in
 * normal launches. It opens the real guide screen, takes one in-game screenshot per page,
 * and exits the client after all seven pages have been rendered.
 */
public final class ClientUiSelfCheck {
    private static int ticks = -1;
    private static int page = 0;
    private static boolean opened = false;
    private static boolean editorOpened = false;
    /** Value observed right before the self-check toggles the intuitive setting. */
    private static boolean intuitiveBeforeToggle = false;

    private ClientUiSelfCheck() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        ticks++;
        if (!opened && ticks >= 20) {
            if (ClientState.rulesOrNull() == null) {
                EternalSpiceOfNefia.LOGGER.warn("[ui-check] waiting for synced rules...");
                return;
            }
            // Creative tabs are normally rebuilt lazily when the creative screen is first opened.
            // Trigger the same rebuild here before inspecting them.
            CreativeModeTabs.tryRebuildTabContents(mc.player.level().enabledFeatures(), true,
                    mc.player.level().registryAccess());
            CreativeModeTab foodTab = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.FOOD_AND_DRINKS);
            CreativeModeTab toolsTab = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.TOOLS_AND_UTILITIES);
            boolean inFoodTab = foodTab != null && foodTab.getDisplayItems().stream()
                    .anyMatch(stack -> stack.is(ModItems.ETERNAL_SPICE.get()));
            boolean inToolsTab = toolsTab != null && toolsTab.getDisplayItems().stream()
                    .anyMatch(stack -> stack.is(ModItems.ETERNAL_SPICE.get()));
            EternalSpiceOfNefia.LOGGER.info("[ui-check] guide in creative tabs: food={}, tools={}",
                    inFoodTab, inToolsTab);
            if (!inFoodTab || !inToolsTab) {
                EternalSpiceOfNefia.LOGGER.error("[ui-check] guide missing from a creative tab");
                mc.stop();
                return;
            }
            // Synthetic, non-gameplay progress values so every label/column is exercised.
            ClientState.acceptProgress("12345,26000,1500,4000,12000,900,24000,777");
            ClientState.acceptGourmet(7);
            checkTooltip(mc);
            mc.getTutorial().stop();
            mc.getToasts().clear(); // keep self-check screenshots free of first-join tutorial overlays
            mc.setScreen(new GuideScreen());
            opened = true;
            ticks = 0;
            EternalSpiceOfNefia.LOGGER.info("[ui-check] opened guide with synced rules");
            return;
        }
        if (!opened) return;
        if (editorOpened) {
            if (ticks == 10) screenshot(mc, "nefia_food_editor");
            if (ticks == 25) {
                EternalSpiceOfNefia.LOGGER.info("[ui-check] food-rule editor rendered; stopping client");
                mc.stop();
            }
            return;
        }
        if (ticks == 9 && page == 0 && mc.screen instanceof GuideScreen guide) {
            guide.setForcedHoverEntryForSelfCheck(0);
        }
        if (ticks == 10) {
            screenshot(mc, page);
        } else if (ticks == 15 && page == 6 && mc.screen instanceof GuideScreen guide) {
            var current = ClientState.rulesOrNull();
            intuitiveBeforeToggle = current != null && current.showIntuitiveDescription;
            guide.toggleIntuitiveForSelfCheck();
        } else if (ticks == 22 && page == 6) {
            var rules = ClientState.rulesOrNull();
            // The toggle must flip the value the server held before the click; the starting
            // value depends on the developer's local config, so compare against the observed one.
            if (rules != null && rules.showIntuitiveDescription != intuitiveBeforeToggle) {
                EternalSpiceOfNefia.LOGGER.info("[ui-check] host settings edit round-trip applied through server");
            } else {
                EternalSpiceOfNefia.LOGGER.error("[ui-check] host settings edit did not reach the server state");
            }
        } else if (ticks == 25) {
            if (page < 6) {
                page++;
                if (mc.screen instanceof GuideScreen guide) guide.setPageForSelfCheck(page);
                ticks = 0;
            } else {
                if (mc.screen instanceof GuideScreen) {
                    editorOpened = true;
                    ticks = 0;
                    mc.setScreen(new FoodRuleEditorScreen(mc.screen));
                    EternalSpiceOfNefia.LOGGER.info("[ui-check] all seven guide pages rendered; opening food-rule editor");
                } else {
                    mc.stop();
                }
            }
        }
    }

    private static void screenshot(Minecraft mc, int page) {
        screenshot(mc, "nefia_guide_page_" + (page + 1));
    }

    /**
     * Renders the real food tooltip path for a few sample stacks and logs the resulting lines.
     * This exercises the client-side rules snapshot, Elin phrases, the gourmet trait limit and
     * the max-level rainbow formatting without needing a GUI.
     */
    private static void checkTooltip(Minecraft mc) {
        var rules = ClientState.rulesOrNull();
        if (rules == null) return;
        for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[]{
                net.minecraft.world.item.Items.APPLE,
                net.minecraft.world.item.Items.COOKED_BEEF,
                net.minecraft.world.item.Items.ROTTEN_FLESH,
                net.minecraft.world.item.Items.CAKE}) {
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item);
            java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                    new net.minecraftforge.event.entity.player.ItemTooltipEvent(stack, mc.player, lines,
                            net.minecraft.world.item.TooltipFlag.Default.NORMAL));
            StringBuilder text = new StringBuilder();
            for (var line : lines) {
                if (text.length() > 0) text.append(" | ");
                text.append(line.getString());
            }
            EternalSpiceOfNefia.LOGGER.info("[ui-check] tooltip {}: {}", stack.getItem(), text);
        }
    }

    private static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(),
                message -> EternalSpiceOfNefia.LOGGER.info("[ui-check] screenshot {}", message.getString()));
    }
}
