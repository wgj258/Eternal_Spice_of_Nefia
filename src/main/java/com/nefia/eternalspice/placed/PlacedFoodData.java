package com.nefia.eternalspice.placed;

import com.nefia.eternalspice.core.FoodData;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per-dimension sidecar for food snapshots stored on placed meal blocks. These blocks have no
 * block entity and block states cannot hold item components, so placement keeps the packed
 * FoodData here until the food is served, eaten directly, dropped or otherwise removed.
 * All accesses are O(1); nothing polls this map per tick.
 */
public final class PlacedFoodData extends SavedData {
    private static final String SAVE_NAME = "eternal_spice_of_nefia_placed_food";
    private final Long2LongMap entries = new Long2LongOpenHashMap();

    public static PlacedFoodData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(PlacedFoodData::load, PlacedFoodData::new, SAVE_NAME);
    }

    /** Returns the snapshot currently associated with this position, or EMPTY. */
    public static FoodData getAt(ServerLevel level, BlockPos pos) {
        return get(level).getAt(pos);
    }

    /** Instance form used by reload tests and by the static per-level accessor. */
    public FoodData getAt(BlockPos pos) {
        long packed = entries.get(pos.asLong());
        return packed == 0L ? FoodData.EMPTY : new FoodData(packed);
    }

    /** Stores a snapshot; an empty snapshot clears the position. */
    public static void put(ServerLevel level, BlockPos pos, FoodData data) {
        PlacedFoodData saved = get(level);
        long key = pos.asLong();
        if (data == null || data.isEmpty()) {
            if (saved.entries.remove(key) != 0L) saved.setDirty();
            return;
        }
        if (saved.entries.put(key, data.packed()) != data.packed()) saved.setDirty();
    }

    /** Reads and removes the snapshot in one O(1) operation. */
    public static FoodData take(ServerLevel level, BlockPos pos) {
        PlacedFoodData saved = get(level);
        long packed = saved.entries.remove(pos.asLong());
        if (packed == 0L) return FoodData.EMPTY;
        saved.setDirty();
        return new FoodData(packed);
    }

    public static void remove(ServerLevel level, BlockPos pos) {
        take(level, pos);
    }

    /** SavedData factory; also used by tests that reload the file through a fresh storage. */
    public static PlacedFoodData load(CompoundTag tag) {
        PlacedFoodData data = new PlacedFoodData();
        ListTag list = tag.getList("Entries", CompoundTag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            long packed = entry.getLong("Data");
            if (packed != 0L) data.entries.put(entry.getLong("Pos"), packed);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Long2LongMap.Entry entry : entries.long2LongEntrySet()) {
            CompoundTag item = new CompoundTag();
            item.putLong("Pos", entry.getLongKey());
            item.putLong("Data", entry.getLongValue());
            list.add(item);
        }
        tag.put("Entries", list);
        return tag;
    }
}
