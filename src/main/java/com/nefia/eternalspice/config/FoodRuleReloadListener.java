package com.nefia.eternalspice.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

/** Reads data/<namespace>/eternal_spice_of_nefia/foods/*.json without replacing vanilla reloaders. */
public final class FoodRuleReloadListener extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "eternal_spice_of_nefia/foods";
    private static final Gson GSON = new GsonBuilder().setLenient().create();

    public FoodRuleReloadListener() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        RuleManager.acceptDataPack(object);
    }
}
