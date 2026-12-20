package com.nefia.eternalspice;

import com.nefia.eternalspice.event.GameEvents;
import com.nefia.eternalspice.event.ModEvents;
import com.nefia.eternalspice.registry.ModComponents;
import com.nefia.eternalspice.registry.ModEffects;
import com.nefia.eternalspice.registry.ModItems;
import com.nefia.eternalspice.client.ClientEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(EternalSpiceOfNefia.MOD_ID)
public class EternalSpiceOfNefia {
    public static final String MOD_ID = "eternal_spice_of_nefia";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EternalSpiceOfNefia(IEventBus modEventBus, ModContainer modContainer) {
        ModComponents.COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        modEventBus.addListener(ModEvents::registerPayloads);
        modEventBus.addListener(ModEvents::addCreativeTabItems);
        NeoForge.EVENT_BUS.register(GameEvents.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(ClientEvents.class);
            modEventBus.addListener(com.nefia.eternalspice.client.ClientBootstrap::registerKeys);
            NeoForge.EVENT_BUS.register(com.nefia.eternalspice.client.ClientBootstrap.class);
            if (Boolean.getBoolean("nefia.uiCheck")) {
                NeoForge.EVENT_BUS.register(com.nefia.eternalspice.client.ClientUiSelfCheck.class);
            }
        }
        LOGGER.info("[{}] loaded", MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
