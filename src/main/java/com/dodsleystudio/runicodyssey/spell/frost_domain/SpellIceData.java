package com.dodsleystudio.runicodyssey.spell.frost_domain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class SpellIceData extends SavedData {
    public record IceProgress(BlockState originalState, int thaw, boolean timed) {}

    private static final String NAME = "runic_odyssey_spell_ice";
    private static final String ENTRIES_KEY = "Entries";
    private static final String POS_KEY = "Pos";
    private static final String STATE_KEY = "State";
    private static final String THAW_KEY = "Thaw";
    private static final String TIMED_KEY = "Timed";

    private final Map<BlockPos, IceProgress> ice = new HashMap<>();

    public static SpellIceData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(SpellIceData::new, SpellIceData::load, null), NAME);
    }

    private static SpellIceData load(CompoundTag tag, HolderLookup.Provider registries) {
        SpellIceData data = new SpellIceData();
        HolderGetter<Block> blocks = registries.lookupOrThrow(Registries.BLOCK);

        for (Tag entryTag : tag.getList(ENTRIES_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) entryTag;
            data.ice.put(BlockPos.of(entry.getLong(POS_KEY)), new IceProgress(
                    NbtUtils.readBlockState(blocks, entry.getCompound(STATE_KEY)),
                    entry.getInt(THAW_KEY),
                    entry.getBoolean(TIMED_KEY)
            ));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        ice.forEach((pos, progress) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong(POS_KEY, pos.asLong());
            entry.put(STATE_KEY, NbtUtils.writeBlockState(progress.originalState()));
            entry.putInt(THAW_KEY, progress.thaw());
            entry.putBoolean(TIMED_KEY, progress.timed());
            entries.add(entry);
        });
        tag.put(ENTRIES_KEY, entries);
        return tag;
    }

    public void track(BlockPos pos, BlockState originalState) {
        track(pos, originalState, false);
    }

    // Timed ice is held by a freezing sphere, which restores it itself when it expires, so it never thaws on its own.
    public void trackTimed(BlockPos pos, BlockState originalState) {
        track(pos, originalState, true);
    }

    private void track(BlockPos pos, BlockState originalState, boolean timed) {
        if (ice.putIfAbsent(pos.immutable(), new IceProgress(originalState, 0, timed)) == null) {
            setDirty();
        }
    }

    public void untrack(BlockPos pos) {
        if (ice.remove(pos) != null) {
            setDirty();
        }
    }

    public void update(BlockPos pos, IceProgress progress) {
        ice.put(pos.immutable(), progress);
        setDirty();
    }

    public IceProgress get(BlockPos pos) {
        return ice.get(pos);
    }

    public boolean isEmpty() {
        return ice.isEmpty();
    }

    public Map<BlockPos, IceProgress> snapshot() {
        return new HashMap<>(ice);
    }

    public Map<BlockPos, BlockState> timedSnapshot() {
        Map<BlockPos, BlockState> timed = new HashMap<>();
        ice.forEach((pos, progress) -> {
            if (progress.timed()) {
                timed.put(pos, progress.originalState());
            }
        });
        return timed;
    }
}
