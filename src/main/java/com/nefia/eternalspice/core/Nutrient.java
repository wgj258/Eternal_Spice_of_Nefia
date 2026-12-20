package com.nefia.eternalspice.core;

import java.util.Locale;
import java.util.Optional;

/** The eight independent food-nurture attributes. */
public enum Nutrient {
    STRENGTH,
    CONSTITUTION,
    DEXTERITY,
    PERCEPTION,
    LEARNING,
    WILLPOWER,
    MAGIC,
    CHARISMA;

    public static final Nutrient[] ALL = values();
    public static final int COUNT = ALL.length;

    private final String id = name().toLowerCase(Locale.ROOT);

    public String id() {
        return id;
    }

    public String translationKey() {
        return "nutrient.eternal_spice_of_nefia." + id;
    }

    public static Optional<Nutrient> byId(String value) {
        if (value == null) return Optional.empty();
        for (Nutrient nutrient : ALL) {
            if (nutrient.id.equalsIgnoreCase(value)) return Optional.of(nutrient);
        }
        return Optional.empty();
    }
}
