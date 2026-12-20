package com.nefia.eternalspice.network;

/** Host-only edit of one real foods.toml rule. Levels are eight comma-separated integers. */
public record EditFoodRulePayload(String kind, String expression, String levels, boolean addIfMissing) {
    public int[] levelsArray() {
        String[] parts = levels == null ? new String[0] : levels.split(",", -1);
        int[] parsed = new int[8];
        for (int i = 0; i < Math.min(8, parts.length); i++) {
            try { parsed[i] = Integer.parseInt(parts[i]); } catch (NumberFormatException ignored) {}
        }
        return parsed;
    }

    public static String encodeLevels(int[] levels) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < levels.length; i++) {
            if (i > 0) out.append(',');
            out.append(levels[i]);
        }
        return out.toString();
    }
}
