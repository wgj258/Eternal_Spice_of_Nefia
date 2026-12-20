package com.nefia.eternalspice.config;

import com.nefia.eternalspice.core.Nutrient;

import java.util.Map;

/** Per-nutrient progression definition. Bonus values are stored in their player-facing units. */
public final class Growth {
    public final Nutrient nutrient;
    public final int maxLevel;
    public final int pointsPerLevel;
    public final Map<String, Double> bonuses;

    public Growth(Nutrient nutrient, int maxLevel, int pointsPerLevel, Map<String, Double> bonuses) {
        this.nutrient = nutrient;
        this.maxLevel = Math.max(0, Math.min(maxLevel, 255));
        this.pointsPerLevel = Math.max(1, pointsPerLevel);
        // Preserve the config order so the guide reads in the same order as the TOML file.
        this.bonuses = java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(bonuses));
    }

    public double bonus(String key) {
        return bonuses.getOrDefault(key, 0.0D);
    }

    public int levelFor(long points) {
        return (int) Math.min(maxLevel, Math.max(0L, points) / pointsPerLevel);
    }

    public long pointsIntoLevel(long points) {
        int level = levelFor(points);
        if (level >= maxLevel) return 0L;
        return Math.max(0L, Math.min(points - (long) level * pointsPerLevel, pointsPerLevel));
    }

    public long pointsForMaxLevel() {
        return (long) maxLevel * pointsPerLevel;
    }
}
