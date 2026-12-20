package com.nefia.eternalspice.player;

import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.network.Network;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Per-player collection of distinct eaten food item IDs. Progress is intentionally keyed by
 * item ID, so ingredient variants of one finished dish still count as one kind of food.
 */
public final class GourmetProgress {
    private static final String DATA_KEY = "eternal_spice_of_nefia_gourmet";

    private GourmetProgress() {
    }

    public static int getCount(Player player) {
        return player.getPersistentData().getList(DATA_KEY, Tag.TAG_STRING).size();
    }

    /** Records one completed meal of a food with positive nutrition; returns the new count. */
    public static int recordEaten(Player player, ItemStack eaten) {
        if (eaten.isEmpty()) return getCount(player);
        String id = BuiltInRegistries.ITEM.getKey(eaten.getItem()).toString();
        CompoundTag persistent = player.getPersistentData();
        ListTag list = persistent.getList(DATA_KEY, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            if (id.equals(list.getString(i))) return list.size();
        }
        int previousCount = list.size();
        list.add(StringTag.valueOf(id));
        persistent.put(DATA_KEY, list);
        int count = list.size();
        Network.syncGourmet(player);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null
                && !rankKey(previousCount).equals(rankKey(count))) {
            serverPlayer.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return count;
    }

    public static void copyOnClone(Player original, Player replacement) {
        ListTag list = original.getPersistentData().getList(DATA_KEY, Tag.TAG_STRING);
        if (!list.isEmpty()) replacement.getPersistentData().put(DATA_KEY, list.copy());
    }

    /** Developer/test helper: forget this player's distinct-food collection. */
    public static void clear(Player player) {
        player.getPersistentData().remove(DATA_KEY);
    }

    /** Cheat-command/testing helper: directly sets the visible distinct-food count. */
    public static void setCount(Player player, int count) {
        int clamped = Math.max(0, Math.min(count, 10000));
        ListTag list = new ListTag();
        for (int i = 0; i < clamped; i++) {
            list.add(StringTag.valueOf("eternal_spice_of_nefia:test_food_" + i));
        }
        player.getPersistentData().put(DATA_KEY, list);
        Network.syncGourmet(player);
    }

    public static int visibleTraits(int eatenCount) {
        if (eatenCount >= 15) return Nutrient.COUNT;
        if (eatenCount >= 10) return 3;
        if (eatenCount >= 5) return 2;
        if (eatenCount >= 1) return 1;
        return 0;
    }

    public static boolean intuitiveAtHunter(int eatenCount) {
        return eatenCount >= 15;
    }

    /** 0 = 无名者, 1-4 = 贪食者, 5-9 = 料理人, 10-14 = 美食家, 15+ = 美食猎人. */
    public static String rankKey(int eatenCount) {
        if (eatenCount <= 0) return "gourmet.eternal_spice_of_nefia.rank.nobody";
        if (eatenCount < 5) return "gourmet.eternal_spice_of_nefia.rank.glutton";
        if (eatenCount < 10) return "gourmet.eternal_spice_of_nefia.rank.cook";
        if (eatenCount < 15) return "gourmet.eternal_spice_of_nefia.rank.gourmet";
        return "gourmet.eternal_spice_of_nefia.rank.hunter";
    }

    /** Next threshold relevant for the current count, or -1 when already at the final one. */
    public static int nextThreshold(int eatenCount) {
        if (eatenCount < 1) return 1;
        if (eatenCount < 5) return 5;
        if (eatenCount < 10) return 10;
        if (eatenCount < 15) return 15;
        return -1;
    }
}
