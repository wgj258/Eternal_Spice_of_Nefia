package com.nefia.eternalspice.event;

import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.registry.ModItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Mod-bus registrations that do not depend on optional cooking/magic mods. */
public final class ModEvents {
    private ModEvents() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        Network.registerPayloads(event);
    }

    public static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS
                || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.ETERNAL_SPICE.get().getDefaultInstance(),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
}
