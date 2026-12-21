package com.nefia.eternalspice.config;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Loads the human-editable TOML config and optional datapack JSON rule files.
 * The TOML file is the full user-facing balance file; datapack rules extend it.
 */
public final class RuleLoader {
    public static final String DEFAULT_CONFIG_DIR_RESOURCE = "/default-config";
    public static final String CONFIG_DIR_NAME = "eternal_spice_of_nefia";
    public static final String LEGACY_CONFIG_FILE_NAME = "eternal_spice_of_nefia.toml";
    public static final String SETTINGS_FILE = "settings.toml";
    public static final String VALUES_FILE = "values.toml";
    public static final String GROWTH_FILE = "growth.toml";
    public static final String FOODS_FILE = "foods.toml";
    public static final String[] CONFIG_FILES = {SETTINGS_FILE, VALUES_FILE, GROWTH_FILE, FOODS_FILE};
    /** Bumped when the bundled default rule table or config layout changes. */
    public static final int CONFIG_SCHEMA_VERSION = 6;
    private static final int LEGACY_SCHEMA_VERSION = 4;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger LOGGER = LoggerFactory.getLogger("EternalSpiceOfNefia/Config");

    // Defaults used only when a field is omitted from a hand-written config.
    private static final double DEFAULT_VALUE_BASE = 110.0D;
    private static final double DEFAULT_VALUE_GROWTH = 1.1D;
    private static final int DEFAULT_VALUE_ROUND_DIGITS = 2;
    private static final double[] DEFAULT_THRESHOLDS = {1.0, 3.0, 5.0, 7.0, 9.0};
    private static final double[] DEFAULT_FACTORS = {0.5, 0.75, 1.0, 1.25, 1.5};

    private RuleLoader() {
    }

    /** Creates a config folder from defaults or a legacy single file, then parses all four files. */
    public static Rules loadOrCreate(Path configDir) {
        try {
            Files.createDirectories(configDir);
            if (!Files.isRegularFile(configDir.resolve(SETTINGS_FILE))) {
                Path legacy = configDir.resolveSibling(LEGACY_CONFIG_FILE_NAME);
                if (Files.isRegularFile(legacy)) {
                    migrateLegacyConfig(legacy, configDir);
                } else {
                    copyMissingDefaultFiles(configDir);
                    LOGGER.info("Created default config folder at {}", configDir);
                }
            } else {
                copyMissingDefaultFiles(configDir);
            }
            migrateFolderIfNeeded(configDir);
            Rules rules = parseToml(new StringReader(readConfigText(configDir)));
            LOGGER.info("Loaded {} food rules from config folder {}", rules.foodRules.size(),
                    configDir.toAbsolutePath());
            return rules;
        } catch (Exception e) {
            LOGGER.error("Could not load TOML config folder at {}; using the bundled defaults", configDir, e);
            try {
                return loadBundledDefaults();
            } catch (Exception fallbackError) {
                throw new IllegalStateException("Bundled default config is invalid", fallbackError);
            }
        }
    }

    public static Rules loadBundledDefaults() throws IOException {
        StringBuilder all = new StringBuilder();
        for (String name : CONFIG_FILES) {
            all.append(bundledFileText(name)).append('\n');
        }
        return parseToml(new StringReader(all.toString()));
    }

    private static String bundledFileText(String name) throws IOException {
        try (InputStream in = RuleLoader.class.getResourceAsStream(DEFAULT_CONFIG_DIR_RESOURCE + "/" + name)) {
            if (in == null) throw new IOException("Missing bundled config file " + name);
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                StringBuilder text = new StringBuilder();
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) >= 0) text.append(buffer, 0, read);
                return text.toString();
            }
        }
    }

    private static String readConfigText(Path dir) throws IOException {
        StringBuilder all = new StringBuilder();
        for (String name : CONFIG_FILES) {
            all.append(Files.readString(dir.resolve(name), StandardCharsets.UTF_8)).append('\n');
        }
        return all.toString();
    }

    /** Updates only the settings.toml values editable from the in-game host settings page. */
    public static void updateInteractiveSettings(Path configDir, int foodLevelCap,
                                                 boolean elinDescription, boolean showIntuitiveDescription,
                                                 boolean gourmetSystem) throws IOException {
        Path settingsPath = configDir.resolve(SETTINGS_FILE);
        String updated = Files.readString(settingsPath, StandardCharsets.UTF_8);
        updated = replaceScalar(updated, "food_level_cap",
                Integer.toString(Math.max(1, Math.min(foodLevelCap, FoodData.MAX_LEVEL))));
        updated = replaceScalar(updated, "elin_description", Boolean.toString(elinDescription));
        updated = replaceScalar(updated, "show_intuitive_description", Boolean.toString(showIntuitiveDescription));
        updated = replaceScalar(updated, "gourmet_system", Boolean.toString(gourmetSystem));
        Files.writeString(settingsPath, updated, StandardCharsets.UTF_8);
        LOGGER.info("Updated interactive settings in {} (cap={}, elin={}, intuitive={}, gourmet={})",
                settingsPath, foodLevelCap, elinDescription, showIntuitiveDescription, gourmetSystem);
    }

    /**
     * Edits one real rule in foods.toml (the default config), preserving comments and all other
     * rules. New item/tag rules are appended. The expression is passed without a leading '#'.
     */
    public static void updateFoodRuleLevels(Path configDir, String kindKey, String expression,
                                            int[] levels, boolean addIfMissing) throws IOException {
        if (levels.length != Nutrient.COUNT) throw new IOException("Expected eight nutrient levels");
        String kind = kindKey == null ? "" : kindKey.toUpperCase(java.util.Locale.ROOT);
        if (kind.equals("TAG") && expression.startsWith("#")) expression = expression.substring(1);
        String field = switch (kind) {
            case "ITEM" -> "item";
            case "TAG" -> "tag";
            case "REGEX" -> "regex";
            default -> throw new IOException("Unknown food rule kind " + kindKey);
        };
        if (!kind.equals("REGEX") && ResourceLocation.tryParse(expression) == null) {
            throw new IOException("Invalid food rule id " + expression);
        }
        Path foodsPath = configDir.resolve(FOODS_FILE);
        String original = Files.readString(foodsPath, StandardCharsets.UTF_8);
        String content = original;
        String newLevels = "levels = " + levelsLiteral(levels);
        boolean found = false;
        for (BlockScan scan : scanFoodBlocks(content)) {
            if (!scan.kind().equals(field) || !scan.expression().equals(expression)) continue;
            content = content.substring(0, scan.levelsStart()) + newLevels + content.substring(scan.levelsEnd());
            found = true;
            break;
        }
        if (!found) {
            if (!addIfMissing) throw new IOException("Food rule not found: " + kind + " " + expression);
            if (kind.equals("REGEX")) throw new IOException("New regex rules must be added in the config file");
            FoodRule added = switch (kind) {
                case "ITEM" -> FoodRule.item(ResourceLocation.tryParse(expression), 100, foodData(levels));
                case "TAG" -> FoodRule.tag(ResourceLocation.tryParse(expression), 0, foodData(levels));
                default -> throw new IOException("Unsupported new rule kind " + kind);
            };
            if (!content.endsWith("\n")) content += '\n';
            content += "\n" + formatRuleForConfig(added);
        }
        Files.writeString(foodsPath, content, StandardCharsets.UTF_8);
        try {
            parseToml(new StringReader(readConfigText(configDir)));
        } catch (RuntimeException error) {
            Files.writeString(foodsPath, original, StandardCharsets.UTF_8);
            throw new IOException("Edited food rule is invalid; old foods.toml restored", error);
        }
        LOGGER.info("Updated foods.toml rule {} '{}' (new={})", kind, expression, !found);
    }

    private static FoodData foodData(int[] levels) {
        FoodData.Builder builder = FoodData.builder();
        for (Nutrient nutrient : Nutrient.ALL) {
            int value = Math.max(-FoodData.MAX_LEVEL, Math.min(levels[nutrient.ordinal()], FoodData.MAX_LEVEL));
            if (value != 0) builder.set(nutrient, value);
        }
        return builder.build();
    }

    private static String levelsLiteral(int[] levels) {
        StringBuilder out = new StringBuilder("{ ");
        boolean first = true;
        for (Nutrient nutrient : Nutrient.ALL) {
            int value = Math.max(-FoodData.MAX_LEVEL, Math.min(levels[nutrient.ordinal()], FoodData.MAX_LEVEL));
            if (value == 0) continue;
            if (!first) out.append(", ");
            out.append(nutrient.id()).append(" = ").append(value);
            first = false;
        }
        return out.append(" }").toString();
    }

    private static void copyMissingDefaultFiles(Path dir) throws IOException {
        Files.createDirectories(dir);
        for (String name : CONFIG_FILES) {
            Path target = dir.resolve(name);
            if (Files.exists(target)) continue;
            Files.writeString(target, bundledFileText(name), StandardCharsets.UTF_8);
        }
    }

    /** Adds new bundled rules (for example Crockpot/crop additions) to an existing split config folder. */
    static void migrateFolderIfNeeded(Path dir) throws IOException {
        Path settingsPath = dir.resolve(SETTINGS_FILE);
        String settings = Files.readString(settingsPath, StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("(?m)^[ \\t]*schema[ \\t]*=[ \\t]*(\\d+)[ \\t]*\\r?$").matcher(settings);
        if (!matcher.find()) return;
        int oldSchema = Integer.parseInt(matcher.group(1));
        if (oldSchema >= CONFIG_SCHEMA_VERSION) return;
        Path foodsPath = dir.resolve(FOODS_FILE);
        String foods = Files.readString(foodsPath, StandardCharsets.UTF_8);
        int[] added = {0};
        String updatedFoods = appendMissingDefaultRules(foods, added);
        Files.copy(settingsPath, settingsPath.resolveSibling(SETTINGS_FILE + ".v" + oldSchema + ".bak"),
                StandardCopyOption.REPLACE_EXISTING);
        Files.copy(foodsPath, foodsPath.resolveSibling(FOODS_FILE + ".v" + oldSchema + ".bak"),
                StandardCopyOption.REPLACE_EXISTING);
        if (added[0] > 0) Files.writeString(foodsPath, updatedFoods, StandardCharsets.UTF_8);
        String updatedSettings = Pattern.compile("(?m)^([ \\t]*schema[ \\t]*=[ \\t]*)" + oldSchema + "\\b")
                .matcher(settings).replaceFirst("$1" + CONFIG_SCHEMA_VERSION);
        Files.writeString(settingsPath, updatedSettings, StandardCharsets.UTF_8);
        LOGGER.info("Migrated config folder schema {} -> {} at {} (appended {} default food rules)",
                oldSchema, CONFIG_SCHEMA_VERSION, dir, added[0]);
    }

    /** Nutrient of each crop rule whose bundled Lv2 was lowered to Lv1 in schema 3. */
    private static final Map<String, String> V2_CROP_LV2_NERFS = Map.ofEntries(
            Map.entry("eternal_spice_of_nefia:foods/carrot", "perception"),
            Map.entry("eternal_spice_of_nefia:foods/potato", "willpower"),
            Map.entry("eternal_spice_of_nefia:foods/beetroot", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/pumpkin", "strength"),
            Map.entry("eternal_spice_of_nefia:foods/sugar_cane", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/apple", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/sweet_berry", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/glow_berry", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/vegetable/cabbage", "perception"),
            Map.entry("eternal_spice_of_nefia:foods/vegetable/chili", "magic"),
            Map.entry("eternal_spice_of_nefia:foods/fruit/grape", "magic")
    );

    /**
     * Converts a legacy single eternal_spice_of_nefia.toml into the four-file config folder.
     * Existing custom rules/numbers are preserved, old default Lv9 is upgraded to the new
     * default Lv15, and the old file becomes a .v4.bak backup.
     */
    static void migrateLegacyConfig(Path legacyFile, Path configDir) throws IOException {
        // Normalize older schemas (rules/crop levels/display section) in the legacy format first.
        migrateConfigIfNeeded(legacyFile);
        // A schema4 file already has the old normalized shape, but the new schema5 defaults may
        // contain rules added since it was generated (for example Crockpot/crop rules).
        int[] appendedDuringSplit = {0};
        String beforeDefaults = Files.readString(legacyFile, StandardCharsets.UTF_8);
        String withNewDefaults = appendMissingDefaultRules(beforeDefaults, appendedDuringSplit);
        if (appendedDuringSplit[0] > 0) {
            try (Reader reader = new StringReader(withNewDefaults)) {
                parseToml(reader);
            }
            Files.writeString(legacyFile, withNewDefaults, StandardCharsets.UTF_8);
        }
        Rules old;
        try (Reader reader = Files.newBufferedReader(legacyFile, StandardCharsets.UTF_8)) {
            old = parseToml(reader);
        }
        Files.createDirectories(configDir);

        boolean standardValues = matchesFormula(old.levelValues, old.foodLevelCap);
        int newCap = old.foodLevelCap == 9 && standardValues ? 15 : old.foodLevelCap;

        String settings = bundledFileText(SETTINGS_FILE);
        settings = replaceScalar(settings, "food_level_cap", Integer.toString(newCap));
        settings = replaceScalar(settings, "min_food_inputs", Integer.toString(old.minFoodInputs));
        settings = replaceScalar(settings, "elin_description", Boolean.toString(old.elinDescription));
        settings = replaceScalar(settings, "show_intuitive_description",
                Boolean.toString(old.showIntuitiveDescription));
        settings = replaceScalar(settings, "gourmet_system", Boolean.toString(old.gourmetSystem));
        Files.writeString(configDir.resolve(SETTINGS_FILE), settings, StandardCharsets.UTF_8);

        String values = bundledFileText(VALUES_FILE);
        values = replaceArray(values, "thresholds", old.efficiencyThresholds);
        values = replaceArray(values, "multipliers", old.efficiencyFactors);
        if (!standardValues) {
            values += """

                    # 旧版自定义的等级表；存在时会优先于上方的自动公式。
                    [level_values]
                    values = %s
                    """.formatted(arrayLiteral(old.levelValues));
        }
        Files.writeString(configDir.resolve(VALUES_FILE), values, StandardCharsets.UTF_8);

        Rules defaults = loadBundledDefaults();
        if (sameGrowth(old, defaults)) {
            Files.writeString(configDir.resolve(GROWTH_FILE), bundledFileText(GROWTH_FILE), StandardCharsets.UTF_8);
        } else {
            Files.writeString(configDir.resolve(GROWTH_FILE), serializeGrowth(old), StandardCharsets.UTF_8);
        }
        if (sameRules(old.foodRules, defaults.foodRules) && sameRules(old.blacklist, defaults.blacklist)) {
            Files.writeString(configDir.resolve(FOODS_FILE), bundledFileText(FOODS_FILE), StandardCharsets.UTF_8);
        } else {
            Files.writeString(configDir.resolve(FOODS_FILE), serializeRules(old.foodRules, old.blacklist),
                    StandardCharsets.UTF_8);
        }
        Path backup = legacyFile.resolveSibling(legacyFile.getFileName() + ".v4.bak");
        Files.copy(legacyFile, backup, StandardCopyOption.REPLACE_EXISTING);
        Files.delete(legacyFile);
        LOGGER.info("Migrated legacy single-file config into folder {} (cap {} -> {}, backup {})",
                configDir, old.foodLevelCap, newCap, backup);
    }

    private static String replaceScalar(String text, String key, String value) {
        Pattern pattern = Pattern.compile("(?m)^([ \\t]*" + Pattern.quote(key) + "[ \\t]*=[ \\t]*)[^\\r\\n]*$");
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) return text + (text.endsWith("\n") ? "" : "\n") + key + " = " + value + "\n";
        return matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + value));
    }

    private static String replaceArray(String text, String key, double[] values) {
        Pattern pattern = Pattern.compile("(?m)^([ \\t]*" + Pattern.quote(key) + "[ \\t]*=[ \\t]*)\\[[^\\r\\n]*\\]");
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) throw new IllegalStateException("Missing bundled array " + key);
        return matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + arrayLiteral(values)));
    }

    private static String arrayLiteral(double[] values) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) out.append(", ");
            out.append(Double.toString(values[i]));
        }
        return out.append(']').toString();
    }

    private static boolean sameGrowth(Rules a, Rules b) {
        for (Nutrient nutrient : Nutrient.ALL) {
            Growth left = a.growth(nutrient);
            Growth right = b.growth(nutrient);
            if (left.maxLevel != right.maxLevel || left.pointsPerLevel != right.pointsPerLevel
                    || !left.bonuses.equals(right.bonuses)) return false;
        }
        return true;
    }

    private static boolean sameRules(List<FoodRule> a, List<FoodRule> b) {
        if (a.size() != b.size()) return false;
        Map<String, String> left = new java.util.HashMap<>();
        for (FoodRule rule : a) left.put(ruleKey(rule), formatRuleForConfig(rule));
        if (left.size() != a.size()) return false;
        for (FoodRule rule : b) {
            if (!formatRuleForConfig(rule).equals(left.remove(ruleKey(rule)))) return false;
        }
        return left.isEmpty();
    }

    private static String serializeGrowth(Rules rules) {
        StringBuilder out = new StringBuilder("# 从旧版配置迁移的自定义成长数值。\n\n");
        for (Nutrient nutrient : Nutrient.ALL) {
            Growth growth = rules.growth(nutrient);
            out.append("[growth.").append(nutrient.id()).append("]\n");
            out.append("max_level = ").append(growth.maxLevel).append('\n');
            out.append("points_per_level = ").append(growth.pointsPerLevel).append('\n');
            out.append("[growth.").append(nutrient.id()).append(".bonuses]\n");
            for (Map.Entry<String, Double> entry : growth.bonuses.entrySet()) {
                out.append(entry.getKey()).append(" = ").append(Double.toString(entry.getValue())).append('\n');
            }
            out.append('\n');
        }
        return out.toString();
    }

    private static String serializeRules(List<FoodRule> foods, List<FoodRule> blacklist) {
        StringBuilder out = new StringBuilder("# 从旧版配置迁移的食物词条规则。\n\n");
        for (FoodRule rule : foods) out.append(formatRuleForConfig(rule)).append('\n');
        for (FoodRule rule : blacklist) out.append(formatRuleForConfig(rule, "[[blacklist]]")).append('\n');
        return out.toString();
    }

    private static double[] generateLevelValues(int cap, double base, double growth, int roundDigits) {
        int effectiveCap = Math.max(0, Math.min(cap, FoodData.MAX_LEVEL));
        double[] values = new double[effectiveCap + 1];
        double scale = Math.pow(10.0D, Math.max(0, Math.min(10, roundDigits)));
        for (int level = 1; level <= effectiveCap; level++) {
            double raw = base * level * Math.pow(growth, level - 1);
            values[level] = Math.rint(raw * scale) / scale;
        }
        return values;
    }

    private static boolean matchesFormula(double[] values, int cap) {
        if (values.length != cap + 1) return false;
        double[] formula = generateLevelValues(cap, DEFAULT_VALUE_BASE, DEFAULT_VALUE_GROWTH,
                DEFAULT_VALUE_ROUND_DIGITS);
        for (int i = 0; i <= cap; i++) {
            if (Math.abs(values[i] - formula[i]) > 1.0E-7D) return false;
        }
        return true;
    }

    /**
     * Non-destructive config migration: keep every existing rule/value/comment, append only
     * bundled rules whose kind+expression is absent, migrate former bundled Lv2 crop levels to
     * Lv1 when the rule is still exactly the old default, then bump the schema marker. A backup
     * of the pre-migration file is written next to it.
     */
    static void migrateConfigIfNeeded(Path configPath) throws IOException {
        String content = Files.readString(configPath, StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("(?m)^[ \\t]*schema[ \\t]*=[ \\t]*(\\d+)[ \\t]*\\r?$").matcher(content);
        if (!matcher.find()) return;
        int oldSchema = Integer.parseInt(matcher.group(1));
        if (oldSchema >= LEGACY_SCHEMA_VERSION) return;

        int[] added = {0};
        String updated = appendMissingDefaultRules(content, added);
        int nerfed = oldSchema <= 2 ? nerfFormerDefaultCropLevels(updated) : 0;
        if (oldSchema <= 2) updated = nerfFormerDefaultCropLevelsText(updated);
        boolean displayAdded = false;
        if (!Pattern.compile("(?m)^[ \\t]*\\[display\\][ \\t]*\\r?$").matcher(updated).find()) {
            updated = updated + (updated.endsWith("\n") ? "" : "\n") + """

                    [display]
                    # 是否用 Elin 形态词描述食物词条（默认开启）。关闭后显示直观描述，如 [魔力Lv1]。
                    elin_description = true
                    # 在 Elin 描述后同时附加直观属性名，如 [Lv9 丝般口感(力量)]；默认关闭。
                    show_intuitive_description = false
                    # 美食家成长系统（默认开启）。关闭后所有食物特性立即可见；可随时在配置文件中重新开启。
                    gourmet_system = true
                    """;
            displayAdded = true;
        }
        updated = Pattern.compile("(?m)^([ \\t]*schema[ \\t]*=[ \\t]*)" + oldSchema + "\\b")
                .matcher(updated).replaceFirst("$1" + LEGACY_SCHEMA_VERSION);
        // Validate in memory before replacing the file.
        try (Reader reader = new StringReader(updated)) {
            parseToml(reader);
        }
        Path backup = configPath.resolveSibling(configPath.getFileName() + ".v" + oldSchema + ".bak");
        Files.copy(configPath, backup, StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(configPath, updated, StandardCharsets.UTF_8);
        LOGGER.info("Migrated legacy config schema {} -> {} at {} (appended {} default rules; updated {} crop levels; display section added={}; backup {})",
                oldSchema, LEGACY_SCHEMA_VERSION, configPath, added[0], nerfed, displayAdded, backup);
    }

    private static String appendMissingDefaultRules(String content, int[] addedOut) throws IOException {
        Rules current;
        try (Reader reader = new StringReader(content)) {
            current = parseToml(reader);
        }
        Set<String> existing = current.foodRules.stream().map(RuleLoader::ruleKey).collect(Collectors.toSet());
        StringBuilder additions = new StringBuilder();
        int added = 0;
        for (FoodRule rule : loadBundledDefaults().foodRules) {
            if (existing.contains(ruleKey(rule))) continue;
            additions.append('\n').append(formatRuleForConfig(rule));
            added++;
        }
        addedOut[0] = added;
        String updated = content;
        if (!additions.isEmpty()) {
            if (!updated.endsWith("\n")) updated += "\n";
            updated += "\n# --- 配置升级自动追加的新默认词条 ---" + additions;
        }
        return updated;
    }

    /** Number of rule blocks that currently exactly match the old schema-2 bundled crop defaults. */
    private static int nerfFormerDefaultCropLevels(String content) {
        int count = 0;
        for (BlockScan scan : scanFoodBlocks(content)) {
            String nutrient = V2_CROP_LV2_NERFS.get(scan.expression());
            if (nutrient != null && scan.isExactlyOneLevel(nutrient, 2)) count++;
        }
        return count;
    }

    private static String nerfFormerDefaultCropLevelsText(String content) {
        String normalized = content.replace("\r\n", "\n");
        StringBuilder out = new StringBuilder();
        int pos = 0;
        for (BlockScan scan : scanFoodBlocks(normalized)) {
            String nutrient = V2_CROP_LV2_NERFS.get(scan.expression());
            if (nutrient == null || !scan.isExactlyOneLevel(nutrient, 2)) continue;
            out.append(normalized, pos, scan.start());
            out.append("levels = { ").append(nutrient).append(" = 1 }");
            pos = scan.levelsEnd();
        }
        out.append(normalized, pos, normalized.length());
        return out.toString();
    }

    private record BlockScan(int start, String kind, String expression, int levelsStart, int levelsEnd, String levelsText) {
        boolean isExactlyOneLevel(String nutrient, int value) {
            java.util.HashMap<String, Integer> parsed = new java.util.HashMap<>();
            for (String part : levelsText.split(",")) {
                String[] kv = part.split("=");
                if (kv.length != 2) return false;
                try {
                    parsed.put(kv[0].trim(), Integer.parseInt(kv[1].trim()));
                } catch (NumberFormatException e) {
                    return false;
                }
            }
            return parsed.size() == 1 && Integer.valueOf(value).equals(parsed.get(nutrient));
        }
    }

    /** Finds simple [[foods]] blocks and the character range of their single-line levels table. */
    private static List<BlockScan> scanFoodBlocks(String content) {
        List<BlockScan> result = new ArrayList<>();
        // Hand-edited TOML may indent table headers and keys, and may put a comment after a
        // value. TOML allows all of it, so the scanner must not require a column-zero header
        // or a bare line ending (missing a rule here makes the editor append a duplicate and
        // quietly keep the old, higher levels).
        Matcher block = Pattern.compile(
                        "(?ms)^[ \\t]*\\[\\[foods\\]\\][ \\t]*(?:#[^\\r\\n]*)?\\R(.*?)"
                                + "(?=^[ \\t]*\\[\\[|^[ \\t]*\\[[^\\[\\r\\n]+\\][^\\r\\n]*\\R|\\z)")
                .matcher(content);
        while (block.find()) {
            String body = block.group(1);
            Matcher expr = Pattern.compile(
                            "(?m)^[ \\t]*(tag|item|regex)[ \\t]*=[ \\t]*(['\"])(.*?)\\2[ \\t]*(?:#[^\\r\\n]*)?$")
                    .matcher(body);
            if (!expr.find()) continue;
            Matcher levels = Pattern.compile(
                            "(?m)^([ \\t]*)levels[ \\t]*=[ \\t]*\\{([^}]*)\\}[ \\t]*(?:#[^\\r\\n]*)?$")
                    .matcher(body);
            if (!levels.find()) continue;
            int bodyStart = block.start(1);
            int levelsStart = bodyStart + levels.start() + levels.group(1).length();
            // End immediately after '}': indentation, trailing spaces and a trailing comment
            // belong to the surrounding TOML text and survive the replacement untouched.
            int levelsEnd = bodyStart + levels.end(2) + 1;
            result.add(new BlockScan(levelsStart, expr.group(1), expr.group(3),
                    levelsStart, levelsEnd, levels.group(2)));
        }
        return result;
    }

    private static String ruleKey(FoodRule rule) {
        return rule.kind().name() + "|" + rule.expression();
    }

    private static String formatRuleForConfig(FoodRule rule) {
        return formatRuleForConfig(rule, "[[foods]]");
    }

    private static String formatRuleForConfig(FoodRule rule, String header) {
        StringBuilder out = new StringBuilder(header).append('\n');
        String field = switch (rule.kind()) {
            case TAG -> "tag";
            case ITEM -> "item";
            case REGEX -> "regex";
        };
        out.append(field).append(" = ").append(GSON.toJson(rule.expression())).append('\n');
        if (rule.priority() != defaultPriority(rule.kind())) {
            out.append("priority = ").append(rule.priority()).append('\n');
        }
        out.append("levels = { ");
        boolean first = true;
        for (Nutrient nutrient : Nutrient.ALL) {
            int level = rule.levels().get(nutrient);
            if (level == 0) continue;
            if (!first) out.append(", ");
            out.append(nutrient.id()).append(" = ").append(level);
            first = false;
        }
        out.append(" }\n");
        return out.toString();
    }

    private static int defaultPriority(FoodRule.Kind kind) {
        return switch (kind) {
            case TAG -> 0;
            case REGEX -> 10;
            case ITEM -> 100;
        };
    }

    public static Rules parseToml(Reader reader) {
        Config root = new TomlParser().parse(reader);
        Config general = table(root, "general");
        int cap = integer(general, "food_level_cap", 15).intValue();
        cap = Math.max(0, Math.min(cap, FoodData.MAX_LEVEL));
        int minInputs = integer(general, "min_food_inputs", 2).intValue();

        Config valueFormula = table(root, "food_values");
        double valueBase = valueFormula != null && valueFormula.get("base") instanceof Number number
                ? number.doubleValue() : DEFAULT_VALUE_BASE;
        double valueGrowth = valueFormula != null && valueFormula.get("growth") instanceof Number number
                ? number.doubleValue() : DEFAULT_VALUE_GROWTH;
        int valueRoundDigits = valueFormula != null && valueFormula.get("round_digits") instanceof Number number
                ? number.intValue() : DEFAULT_VALUE_ROUND_DIGITS;
        double[] generatedValues = generateLevelValues(cap, valueBase, valueGrowth, valueRoundDigits);
        Config legacyValueTable = table(root, "level_values");
        double[] values;
        if (legacyValueTable != null && legacyValueTable.get("values") != null) {
            // Optional explicit table for migrated custom values; missing tail levels follow the formula.
            values = numbers(legacyValueTable.get("values"), generatedValues);
            if (values.length < cap + 1) {
                LOGGER.warn("level_values has {} entries but food_level_cap is {}; filling the rest from the formula",
                        values.length, cap);
                double[] extended = generatedValues.clone();
                System.arraycopy(values, 0, extended, 0, Math.min(values.length, extended.length));
                values = extended;
            }
        } else {
            values = generatedValues;
        }

        Config efficiency = table(root, "efficiency");
        double[] thresholds = numbers(efficiency == null ? null : efficiency.get("thresholds"), DEFAULT_THRESHOLDS);
        double[] factors = numbers(efficiency == null ? null : efficiency.get("multipliers"), DEFAULT_FACTORS);
        if (thresholds.length != factors.length) {
            LOGGER.warn("efficiency thresholds/multipliers length mismatch ({} vs {}); using the shorter one",
                    thresholds.length, factors.length);
        }
        int usable = Math.min(thresholds.length, factors.length);
        Integer[] order = new Integer[usable];
        for (int i = 0; i < usable; i++) order[i] = i;
        java.util.Arrays.sort(order, Comparator.comparingDouble(i -> thresholds[i]));
        double[] sortedThresholds = new double[usable];
        double[] sortedFactors = new double[usable];
        for (int i = 0; i < usable; i++) {
            sortedThresholds[i] = thresholds[order[i]];
            sortedFactors[i] = factors[order[i]];
        }

        EnumMap<Nutrient, Growth> growth = new EnumMap<>(Nutrient.class);
        Config growthRoot = table(root, "growth");
        for (Nutrient nutrient : Nutrient.ALL) {
            Config section = growthRoot == null ? null : table(growthRoot, nutrient.id());
            int maxLevel = section == null ? 20 : integer(section, "max_level", 20).intValue();
            int pointsPerLevel = section == null ? 10000 : integer(section, "points_per_level", 10000).intValue();
            java.util.LinkedHashMap<String, Double> bonuses = new java.util.LinkedHashMap<>();
            Config bonusTable = section == null ? null : table(section, "bonuses");
            if (bonusTable != null) {
                for (Config.Entry entry : bonusTable.entrySet()) {
                    if (entry.getValue() instanceof Number number) {
                        bonuses.put(entry.getKey(), number.doubleValue());
                    }
                }
            }
            growth.put(nutrient, new Growth(nutrient, maxLevel, pointsPerLevel, bonuses));
        }

        List<FoodRule> foods = new ArrayList<>();
        collectTomlRules(root.get("foods"), foods, false);
        List<FoodRule> blacklist = new ArrayList<>();
        collectTomlRules(root.get("blacklist"), blacklist, true);
        Config display = table(root, "display");
        boolean elinDescription = boolValue(display, "elin_description", true);
        boolean showIntuitiveDescription = boolValue(display, "show_intuitive_description", false);
        boolean gourmetSystem = boolValue(display, "gourmet_system", true);
        return new Rules(cap, minInputs, values, sortedThresholds, sortedFactors, growth, foods, blacklist,
                elinDescription, showIntuitiveDescription, gourmetSystem);
    }

    private static void collectTomlRules(Object raw, List<FoodRule> out, boolean blacklist) {
        if (raw == null) return;
        List<?> list;
        if (raw instanceof List<?> l) list = l;
        else list = List.of(raw);
        for (Object item : list) {
            if (!(item instanceof Config rule)) {
                LOGGER.warn("Ignoring a food rule that is not a table: {}", item);
                continue;
            }
            FoodRule parsed = ruleFromToml(rule);
            if (parsed == null) {
                LOGGER.warn("Ignoring a food rule without tag/item/regex");
                continue;
            }
            if (blacklist && parsed.kind() == FoodRule.Kind.TAG && parsed.expression().equals("eternal_spice_of_nefia:foods/empty")) {
                continue;
            }
            out.add(parsed);
        }
    }

    private static FoodRule ruleFromToml(Config rule) {
        FoodData levels = FoodData.EMPTY;
        if (!hasText(rule, "tag") && !hasText(rule, "item") && !hasText(rule, "regex")) {
            // For a blacklist, levels are irrelevant and omitted.
        }
        Config levelTable = table(rule, "levels");
        if (levelTable != null) levels = levelsFromConfig(levelTable);
        Integer priority = rule.get("priority") instanceof Number number ? number.intValue() : null;
        if (hasText(rule, "tag")) {
            ResourceLocation id = ResourceLocation.tryParse(string(rule, "tag"));
            return id == null ? null : FoodRule.tag(id, priority == null ? 0 : priority, levels);
        }
        if (hasText(rule, "item")) {
            ResourceLocation id = ResourceLocation.tryParse(string(rule, "item"));
            return id == null ? null : FoodRule.item(id, priority == null ? 100 : priority, levels);
        }
        if (hasText(rule, "regex")) {
            try {
                return FoodRule.regex(string(rule, "regex"), priority == null ? 10 : priority, levels);
            } catch (RuntimeException e) {
                LOGGER.warn("Invalid regex '{}': {}", string(rule, "regex"), e.getMessage());
                return null;
            }
        }
        return null;
    }

    private static FoodData levelsFromConfig(Config table) {
        FoodData.Builder builder = FoodData.builder();
        for (Config.Entry entry : table.entrySet()) {
            Optional<Nutrient> nutrient = Nutrient.byId(entry.getKey());
            if (nutrient.isEmpty()) {
                LOGGER.warn("Unknown nutrient id '{}' in food rule", entry.getKey());
                continue;
            }
            if (entry.getValue() instanceof Number number) {
                builder.set(nutrient.get(), number.intValue());
            }
        }
        return builder.build();
    }

    /** Parses all JSON rule files found under the mod's datapack directory. */
    public static DataPackRules parseDataPack(Map<ResourceLocation, JsonElement> resources) {
        List<FoodRule> foods = new ArrayList<>();
        List<FoodRule> blacklist = new ArrayList<>();
        resources.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .forEach(entry -> {
                    try {
                        JsonElement root = entry.getValue();
                        if (root.isJsonArray()) {
                            parseJsonRules(root.getAsJsonArray(), foods);
                        } else if (root.isJsonObject()) {
                            JsonObject object = root.getAsJsonObject();
                            if (object.has("foods")) parseJsonRules(object.get("foods"), foods);
                            if (object.has("blacklist")) parseJsonRules(object.get("blacklist"), blacklist);
                            if (!object.has("foods") && !object.has("blacklist")) parseJsonRules(object, foods);
                        }
                    } catch (RuntimeException e) {
                        LOGGER.error("Could not parse datapack food rules from {}: {}", entry.getKey(), e.getMessage());
                    }
                });
        return new DataPackRules(List.copyOf(foods), List.copyOf(blacklist));
    }

    private static void parseJsonRules(JsonElement element, List<FoodRule> out) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) parseJsonRuleElement(child, out);
        } else {
            parseJsonRuleElement(element, out);
        }
    }

    private static void parseJsonRuleElement(JsonElement element, List<FoodRule> out) {
        if (!element.isJsonObject()) return;
        FoodRule rule = ruleFromJson(element.getAsJsonObject());
        if (rule != null) out.add(rule);
    }

    private static FoodRule ruleFromJson(JsonObject object) {
        String kind = optString(object, "kind", null);
        String expression = null;
        FoodRule.Kind parsedKind = null;
        if (kind != null) {
            try {
                parsedKind = FoodRule.Kind.valueOf(kind.toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (object.has("tag")) {
            expression = string(object, "tag");
            parsedKind = FoodRule.Kind.TAG;
        } else if (object.has("item") || object.has("id")) {
            expression = object.has("item") ? string(object, "item") : string(object, "id");
            parsedKind = FoodRule.Kind.ITEM;
        } else if (object.has("regex")) {
            expression = string(object, "regex");
            parsedKind = FoodRule.Kind.REGEX;
        } else if (parsedKind != null && object.has("expression")) {
            expression = string(object, "expression");
        }
        if (parsedKind == null || expression == null) return null;

        FoodData levels = object.has("levels") && object.get("levels").isJsonObject()
                ? levelsFromJson(object.getAsJsonObject("levels")) : FoodData.EMPTY;
        int defaultPriority = switch (parsedKind) {
            case TAG -> 0;
            case REGEX -> 10;
            case ITEM -> 100;
        };
        int priority = object.has("priority") ? object.get("priority").getAsInt() : defaultPriority;
        try {
            return switch (parsedKind) {
                case TAG -> {
                    ResourceLocation id = ResourceLocation.tryParse(expression);
                    yield id == null ? null : FoodRule.tag(id, priority, levels);
                }
                case ITEM -> {
                    ResourceLocation id = ResourceLocation.tryParse(expression);
                    yield id == null ? null : FoodRule.item(id, priority, levels);
                }
                case REGEX -> FoodRule.regex(expression, priority, levels);
            };
        } catch (RuntimeException e) {
            LOGGER.warn("Invalid food rule '{}': {}", expression, e.getMessage());
            return null;
        }
    }

    private static FoodData levelsFromJson(JsonObject object) {
        FoodData.Builder builder = FoodData.builder();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            Optional<Nutrient> nutrient = Nutrient.byId(entry.getKey());
            if (nutrient.isPresent() && entry.getValue().isJsonPrimitive()) {
                try {
                    builder.set(nutrient.get(), entry.getValue().getAsInt());
                } catch (RuntimeException ignored) {
                }
            }
        }
        return builder.build();
    }

    public static String toJson(Rules rules) {
        JsonObject root = new JsonObject();
        root.addProperty("schema", Rules.SCHEMA_VERSION);
        root.addProperty("foodLevelCap", rules.foodLevelCap);
        root.addProperty("minFoodInputs", rules.minFoodInputs);
        root.addProperty("elinDescription", rules.elinDescription);
        root.addProperty("showIntuitiveDescription", rules.showIntuitiveDescription);
        root.addProperty("gourmetSystem", rules.gourmetSystem);
        root.add("levelValues", doubleArray(rules.levelValues));
        root.add("efficiencyThresholds", doubleArray(rules.efficiencyThresholds));
        root.add("efficiencyFactors", doubleArray(rules.efficiencyFactors));
        JsonObject growth = new JsonObject();
        for (Nutrient nutrient : Nutrient.ALL) {
            Growth value = rules.growth(nutrient);
            JsonObject section = new JsonObject();
            section.addProperty("maxLevel", value.maxLevel);
            section.addProperty("pointsPerLevel", value.pointsPerLevel);
            JsonObject bonuses = new JsonObject();
            value.bonuses.forEach(bonuses::addProperty);
            section.add("bonuses", bonuses);
            growth.add(nutrient.id(), section);
        }
        root.add("growth", growth);
        root.add("foodRules", ruleArray(rules.foodRules));
        root.add("blacklist", ruleArray(rules.blacklist));
        return GSON.toJson(root);
    }

    public static Rules fromJson(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (root.has("schema") && root.get("schema").getAsInt() != Rules.SCHEMA_VERSION) {
            throw new JsonParseException("Unsupported rules schema " + root.get("schema"));
        }
        int cap = root.has("foodLevelCap") ? root.get("foodLevelCap").getAsInt() : 15;
        int minInputs = root.has("minFoodInputs") ? root.get("minFoodInputs").getAsInt() : 2;
        double[] values = jsonNumbers(root.get("levelValues"),
                generateLevelValues(cap, DEFAULT_VALUE_BASE, DEFAULT_VALUE_GROWTH, DEFAULT_VALUE_ROUND_DIGITS));
        double[] thresholds = jsonNumbers(root.get("efficiencyThresholds"), DEFAULT_THRESHOLDS);
        double[] factors = jsonNumbers(root.get("efficiencyFactors"), DEFAULT_FACTORS);
        EnumMap<Nutrient, Growth> growth = new EnumMap<>(Nutrient.class);
        JsonObject growthJson = root.has("growth") ? root.getAsJsonObject("growth") : new JsonObject();
        for (Nutrient nutrient : Nutrient.ALL) {
            JsonObject section = growthJson.has(nutrient.id())
                    ? growthJson.getAsJsonObject(nutrient.id()) : new JsonObject();
            int maxLevel = section.has("maxLevel") ? section.get("maxLevel").getAsInt() : 20;
            int perLevel = section.has("pointsPerLevel") ? section.get("pointsPerLevel").getAsInt() : 10000;
            java.util.LinkedHashMap<String, Double> bonuses = new java.util.LinkedHashMap<>();
            if (section.has("bonuses") && section.get("bonuses").isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : section.getAsJsonObject("bonuses").entrySet()) {
                    if (entry.getValue().isJsonPrimitive()) {
                        try {
                            bonuses.put(entry.getKey(), entry.getValue().getAsDouble());
                        } catch (RuntimeException ignored) {
                        }
                    }
                }
            }
            growth.put(nutrient, new Growth(nutrient, maxLevel, perLevel, bonuses));
        }
        List<FoodRule> foods = new ArrayList<>();
        if (root.has("foodRules")) parseJsonRules(root.get("foodRules"), foods);
        List<FoodRule> blacklist = new ArrayList<>();
        if (root.has("blacklist")) parseJsonRules(root.get("blacklist"), blacklist);
        boolean elinDescription = root.has("elinDescription") ? root.get("elinDescription").getAsBoolean() : true;
        boolean showIntuitiveDescription = root.has("showIntuitiveDescription")
                && root.get("showIntuitiveDescription").getAsBoolean();
        boolean gourmetSystem = !root.has("gourmetSystem") || root.get("gourmetSystem").getAsBoolean();
        return new Rules(cap, minInputs, values, thresholds, factors, growth, foods, blacklist,
                elinDescription, showIntuitiveDescription, gourmetSystem);
    }

    private static JsonArray ruleArray(List<FoodRule> rules) {
        JsonArray array = new JsonArray();
        for (FoodRule rule : rules) {
            JsonObject object = new JsonObject();
            object.addProperty("kind", rule.kind().name());
            object.addProperty("expression", rule.expression());
            object.addProperty("priority", rule.priority());
            JsonObject levels = new JsonObject();
            for (Nutrient nutrient : Nutrient.ALL) {
                int level = rule.levels().get(nutrient);
                if (level != 0) levels.addProperty(nutrient.id(), level);
            }
            object.add("levels", levels);
            array.add(object);
        }
        return array;
    }

    private static JsonArray doubleArray(double[] values) {
        JsonArray array = new JsonArray();
        for (double value : values) array.add(new JsonPrimitive(value));
        return array;
    }

    private static double[] jsonNumbers(JsonElement element, double[] fallback) {
        if (element == null || !element.isJsonArray()) return fallback;
        JsonArray array = element.getAsJsonArray();
        double[] result = new double[array.size()];
        for (int i = 0; i < result.length; i++) {
            try {
                result[i] = array.get(i).getAsDouble();
            } catch (RuntimeException e) {
                return fallback;
            }
        }
        return result;
    }

    private static double[] numbers(Object raw, double[] fallback) {
        if (!(raw instanceof List<?> list)) return fallback;
        double[] result = new double[list.size()];
        for (int i = 0; i < result.length; i++) {
            if (!(list.get(i) instanceof Number number)) return fallback;
            result[i] = number.doubleValue();
        }
        return result;
    }

    private static Config table(Config parent, String key) {
        Object value = parent.get(key);
        return value instanceof Config config ? config : null;
    }

    private static boolean hasText(Config table, String key) {
        Object value = table.get(key);
        return value instanceof String string && !string.isBlank();
    }

    private static String string(Config table, String key) {
        // The generic Config#get return type must be erased to Object here; otherwise the
        // compiler selects String.valueOf(char[]) for this argument shape.
        return String.valueOf((Object) table.get(key));
    }

    private static Number integer(Config table, String key, int fallback) {
        return table != null && table.get(key) instanceof Number number ? number : fallback;
    }

    private static boolean boolValue(Config table, String key, boolean fallback) {
        return table != null && table.get(key) instanceof Boolean value ? value : fallback;
    }

    private static String optString(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonPrimitive()) throw new JsonParseException("Missing string: " + key);
        return value.getAsString();
    }

    public record DataPackRules(List<FoodRule> foods, List<FoodRule> blacklist) {
        public static final DataPackRules EMPTY = new DataPackRules(List.of(), List.of());
    }
}
