package com.nefia.eternalspice.core;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The immutable food-nature snapshot stored on a finished dish.
 * Eight signed bytes (one per nutrient) are packed into a long. Positive values are the
 * original 0..127 scale; negative values are encoded as their two's-complement byte.
 */
public record FoodData(long packed) {
    public static final int MAX_LEVEL = 127;
    public static final int MIN_LEVEL = -127;
    public static final FoodData EMPTY = new FoodData(0L);
    public static final Codec<FoodData> CODEC = Codec.LONG.xmap(FoodData::new, FoodData::packed);
    public static final StreamCodec<ByteBuf, FoodData> STREAM_CODEC =
            ByteBufCodecs.VAR_LONG.map(FoodData::new, FoodData::packed);

    public int get(Nutrient nutrient) {
        return (byte) ((packed >>> (nutrient.ordinal() * 8)) & 0xFFL);
    }

    public boolean isEmpty() {
        return packed == 0L;
    }

    public int maxLevel() {
        int result = 0;
        for (Nutrient nutrient : Nutrient.ALL) result = Math.max(result, get(nutrient));
        return result;
    }

    public FoodData capped(int cap) {
        int safeCap = Math.max(0, Math.min(cap, MAX_LEVEL));
        Builder builder = builder();
        for (Nutrient nutrient : Nutrient.ALL) {
            builder.set(nutrient, Math.max(-safeCap, Math.min(get(nutrient), safeCap)));
        }
        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static FoodData of(int... values) {
        Builder builder = builder();
        for (int i = 0; i < Math.min(values.length, Nutrient.COUNT); i++) {
            builder.set(Nutrient.ALL[i], values[i]);
        }
        return builder.build();
    }

    public static final class Builder {
        private final int[] levels = new int[Nutrient.COUNT];

        public Builder set(Nutrient nutrient, int level) {
            levels[nutrient.ordinal()] = Math.max(MIN_LEVEL, Math.min(level, MAX_LEVEL));
            return this;
        }

        public Builder add(Nutrient nutrient, int amount) {
            return set(nutrient, levels[nutrient.ordinal()] + amount);
        }

        public Builder max(Nutrient nutrient, int level) {
            int safe = Math.max(MIN_LEVEL, Math.min(level, MAX_LEVEL));
            int current = levels[nutrient.ordinal()];
            // Zero means "this nutrient was not present", not an explicit zero value.
            if (safe == 0) return this;
            if (current == 0 || safe > current) levels[nutrient.ordinal()] = safe;
            return this;
        }

        public Builder add(FoodData data, int multiplier, int cap) {
            if (data == null || data.isEmpty() || multiplier <= 0) return this;
            int safeCap = Math.max(0, Math.min(cap, MAX_LEVEL));
            for (Nutrient nutrient : Nutrient.ALL) {
                int next = levels[nutrient.ordinal()] + data.get(nutrient) * multiplier;
                levels[nutrient.ordinal()] = Math.max(-safeCap, Math.min(next, safeCap));
            }
            return this;
        }

        public int get(Nutrient nutrient) {
            return levels[nutrient.ordinal()];
        }

        public FoodData build() {
            long packed = 0L;
            for (Nutrient nutrient : Nutrient.ALL) {
                packed |= ((long) levels[nutrient.ordinal()] & 0xFFL) << (nutrient.ordinal() * 8);
            }
            return new FoodData(packed);
        }
    }
}
