package com.nefia.eternalspice;

import com.nefia.eternalspice.event.GameEvents;
import com.nefia.eternalspice.event.ModEvents;
import com.nefia.eternalspice.network.Network;
import com.nefia.eternalspice.registry.ModEffects;
import com.nefia.eternalspice.registry.ModItems;
import com.nefia.eternalspice.client.ClientEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;

@Mod(EternalSpiceOfNefia.MOD_ID)
public class EternalSpiceOfNefia {
    public static final String MOD_ID = "eternal_spice_of_nefia";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EternalSpiceOfNefia() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        Network.register();
        modEventBus.addListener(ModEvents::addCreativeTabItems);
        MinecraftForge.EVENT_BUS.register(GameEvents.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
            modEventBus.addListener(com.nefia.eternalspice.client.ClientBootstrap::registerKeys);
            MinecraftForge.EVENT_BUS.register(com.nefia.eternalspice.client.ClientBootstrap.class);
            if (Boolean.getBoolean("nefia.uiCheck")) {
                MinecraftForge.EVENT_BUS.register(com.nefia.eternalspice.client.ClientUiSelfCheck.class);
            }
        }
        LOGGER.info("[{}] loaded", MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
