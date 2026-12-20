package com.nefia.eternalspice.network;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Host-only edit of one real foods.toml rule. Levels are eight comma-separated integers. */
public record EditFoodRulePayload(String kind, String expression, String levels, boolean addIfMissing)
        implements CustomPacketPayload {
    public static final Type<EditFoodRulePayload> TYPE = new Type<>(EternalSpiceOfNefia.id("edit_food_rule"));
    public static final StreamCodec<ByteBuf, EditFoodRulePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, EditFoodRulePayload::kind,
            ByteBufCodecs.STRING_UTF8, EditFoodRulePayload::expression,
            ByteBufCodecs.STRING_UTF8, EditFoodRulePayload::levels,
            ByteBufCodecs.BOOL, EditFoodRulePayload::addIfMissing,
            EditFoodRulePayload::new);

    public int[] levelsArray() {
        String[] parts = levels == null ? new String[0] : levels.split(",", -1);
        int[] parsed = new int[8];
        for (int i = 0; i < Math.min(8, parts.length); i++) {
            try {
                parsed[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignored) {
            }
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

    @Override
    public Type<EditFoodRulePayload> type() {
        return TYPE;
    }
}
