package com.nefia.eternalspice.config;

import com.google.gson.JsonElement;
import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.core.Nutrient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Owns the immutable server-side rule snapshot. */
public final class RuleManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("EternalSpiceOfNefia/Rules");
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve(RuleLoader.CONFIG_DIR_NAME);

    private static Rules configRules;
    private static RuleLoader.DataPackRules dataPackRules = RuleLoader.DataPackRules.EMPTY;
    private static volatile Rules current;

    private RuleManager() {
    }

    public static Path configPath() {
        return CONFIG_PATH;
    }

    public static synchronized Rules reloadFromDisk() {
        configRules = RuleLoader.loadOrCreate(CONFIG_PATH);
        rebuild();
        return current;
    }

    /** Called by the reload listener; the effective snapshot is rebuilt immediately. */
    public static synchronized void acceptDataPack(Map<ResourceLocation, JsonElement> resources) {
        dataPackRules = RuleLoader.parseDataPack(resources);
        LOGGER.info("Loaded {} datapack food rules and {} datapack blacklist entries",
                dataPackRules.foods().size(), dataPackRules.blacklist().size());
        rebuild();
    }

    public static Rules current() {
        Rules snapshot = current;
        if (snapshot != null) return snapshot;
        synchronized (RuleManager.class) {
            if (current != null) return current;
            configRules = RuleLoader.loadOrCreate(CONFIG_PATH);
            rebuild();
            return current;
        }
    }

    private static void rebuild() {
        Rules base = configRules;
        if (base == null) {
            try {
                base = RuleLoader.loadBundledDefaults();
            } catch (Exception e) {
                throw new IllegalStateException("Bundled food rules are invalid", e);
            }
        }
        List<FoodRule> foods = new ArrayList<>(base.foodRules.size() + dataPackRules.foods().size());
        foods.addAll(base.foodRules);
        foods.addAll(dataPackRules.foods());
        List<FoodRule> blacklist = new ArrayList<>(base.blacklist.size() + dataPackRules.blacklist().size());
        blacklist.addAll(base.blacklist);
        blacklist.addAll(dataPackRules.blacklist());
        // Growth maps are immutable; copy to a fresh EnumMap via array initializer.
        java.util.EnumMap<Nutrient, Growth> growth = new java.util.EnumMap<>(Nutrient.class);
        growth.putAll(base.growth);
        current = new Rules(base.foodLevelCap, base.minFoodInputs, base.levelValues,
                base.efficiencyThresholds, base.efficiencyFactors, growth, foods, blacklist,
                base.elinDescription, base.showIntuitiveDescription, base.gourmetSystem);
        EternalSpiceOfNefia.LOGGER.debug("Effective rules: {} food rules, {} blacklist entries",
                current.foodRules.size(), current.blacklist.size());
    }
}
