package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity.Kind;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

/**
 * Every owner's doorways, and which one leads to which. An owner has at most three: a home, and up to two away
 * doorways. Each has a partner or none, and a doorway with none leads nowhere.
 * <p>
 * Who links to whom is decided when a doorway is placed, using a test for whether two spots are within reach of
 * each other (which depends on the rune's power, so it comes from the caller):
 * <ul>
 *   <li>A new away doorway within reach of home links to home, and the owner's other away doorways are destroyed.</li>
 *   <li>Otherwise home is ignored. The new one links to the owner's remaining away doorway if within reach of it,
 *   or else that one is destroyed and the new one stands alone. A third away doorway replaces the oldest first.</li>
 *   <li>A new home replaces the old one. If any away doorway is within reach, the newest of those links to it and
 *   the other away doorway, if there is one, is destroyed. If none is, they are left alone.</li>
 * </ul>
 * This is stored with the world, not the player, so punching a doorway can update its owner's record whether or not
 * they are online.
 */
public class DimensionDoorData extends SavedData {
    private static final String NAME = "runic_odyssey_dimension_doors";
    private static final String OWNERS_KEY = "Owners";
    private static final String OWNER_KEY = "Owner";
    private static final String HOME_KEY = "Home";
    private static final String AWAYS_KEY = "Aways";
    private static final String POS_KEY = "Pos";
    private static final String PARTNER_KEY = "Partner";

    private static final int MAX_AWAYS = 2;

    private final Map<UUID, DoorSet> owners = new HashMap<>();

    public static DimensionDoorData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(DimensionDoorData::new, DimensionDoorData::load, null), NAME);
    }

    // === Queries ===

    public boolean contains(UUID owner, GlobalPos pos) {
        DoorSet set = owners.get(owner);
        return set != null && set.find(pos) != null;
    }

    /** The doorway {@code pos} leads to, or null if it leads nowhere (or isn't one of the owner's). */
    @Nullable
    public GlobalPos partnerOf(UUID owner, GlobalPos pos) {
        DoorSet set = owners.get(owner);
        Door door = set == null ? null : set.find(pos);
        return door == null ? null : door.partner;
    }

    public boolean hasHome(UUID owner) {
        DoorSet set = owners.get(owner);
        return set != null && set.home != null;
    }

    public boolean isHome(UUID owner, GlobalPos pos) {
        DoorSet set = owners.get(owner);
        return set != null && set.home != null && set.home.pos.equals(pos);
    }

    // === Changes ===

    /**
     * Records a new doorway and links it by the rules above. Returns the doorways that had to go, whose blocks the
     * caller removes.
     *
     * @param reach whether two spots are close enough to link
     */
    public List<GlobalPos> place(UUID owner, Kind kind, GlobalPos pos, BiPredicate<GlobalPos, GlobalPos> reach) {
        DoorSet set = owners.computeIfAbsent(owner, id -> new DoorSet());
        List<GlobalPos> destroyed = kind == Kind.HOME ? set.placeHome(pos, reach) : set.placeAway(pos, reach);
        setDirty();
        return destroyed;
    }

    /** Forgets a doorway, leaving its partner with nowhere to lead. Safe to call for one that is already gone. */
    public void remove(UUID owner, GlobalPos pos) {
        DoorSet set = owners.get(owner);
        if (set == null || !set.remove(pos)) return;

        if (set.isEmpty()) {
            owners.remove(owner);
        }
        setDirty();
    }

    // === Saving ===

    private static DimensionDoorData load(CompoundTag tag, HolderLookup.Provider registries) {
        DimensionDoorData data = new DimensionDoorData();

        for (Tag ownerTag : tag.getList(OWNERS_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) ownerTag;
            if (!entry.hasUUID(OWNER_KEY)) continue;

            DoorSet set = new DoorSet();
            if (entry.contains(HOME_KEY)) {
                set.home = readDoor(entry.getCompound(HOME_KEY));
            }
            for (Tag awayTag : entry.getList(AWAYS_KEY, Tag.TAG_COMPOUND)) {
                Door away = readDoor((CompoundTag) awayTag);
                if (away != null) {
                    set.aways.add(away);
                }
            }

            if (!set.isEmpty()) {
                data.owners.put(entry.getUUID(OWNER_KEY), set);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        owners.forEach((owner, set) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID(OWNER_KEY, owner);
            if (set.home != null) {
                entry.put(HOME_KEY, writeDoor(set.home));
            }

            ListTag aways = new ListTag();
            set.aways.forEach(away -> aways.add(writeDoor(away)));
            entry.put(AWAYS_KEY, aways);

            list.add(entry);
        });
        tag.put(OWNERS_KEY, list);
        return tag;
    }

    private static CompoundTag writeDoor(Door door) {
        CompoundTag tag = new CompoundTag();
        writePos(door.pos).ifPresent(value -> tag.put(POS_KEY, value));
        if (door.partner != null) {
            writePos(door.partner).ifPresent(value -> tag.put(PARTNER_KEY, value));
        }
        return tag;
    }

    @Nullable
    private static Door readDoor(CompoundTag tag) {
        GlobalPos pos = readPos(tag.get(POS_KEY));
        if (pos == null) return null;

        Door door = new Door(pos);
        door.partner = readPos(tag.get(PARTNER_KEY));
        return door;
    }

    private static Optional<Tag> writePos(GlobalPos pos) {
        return GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).result();
    }

    @Nullable
    private static GlobalPos readPos(@Nullable Tag tag) {
        return tag == null ? null : GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
    }

    private static final class Door {
        private final GlobalPos pos;
        @Nullable
        private GlobalPos partner;

        private Door(GlobalPos pos) {
            this.pos = pos;
        }
    }

    /** One owner's doorways: an optional home, and away doorways oldest first. */
    private static final class DoorSet {
        @Nullable
        private Door home;
        private final List<Door> aways = new ArrayList<>();

        private boolean isEmpty() {
            return home == null && aways.isEmpty();
        }

        @Nullable
        private Door find(GlobalPos pos) {
            if (home != null && home.pos.equals(pos)) return home;
            for (Door away : aways) {
                if (away.pos.equals(pos)) return away;
            }
            return null;
        }

        private List<GlobalPos> placeAway(GlobalPos pos, BiPredicate<GlobalPos, GlobalPos> reach) {
            List<GlobalPos> destroyed = new ArrayList<>();
            Door added = new Door(pos);

            if (home != null && reach.test(pos, home.pos)) {
                // Home takes priority: it gets the new doorway and nothing else of the owner's stays
                for (Door away : aways) {
                    unlink(away);
                    destroyed.add(away.pos);
                }
                aways.clear();
                unlink(home);
                aways.add(added);
                link(home, added);
                return destroyed;
            }

            // Home is out of reach or absent, so the away doorways pair up with each other
            if (aways.size() >= MAX_AWAYS) {
                Door oldest = aways.remove(0);
                unlink(oldest);
                destroyed.add(oldest.pos);
            }

            if (aways.size() == 1) {
                Door other = aways.get(0);
                unlink(other); // drops whatever it led to, home included
                if (reach.test(pos, other.pos)) {
                    link(other, added);
                } else {
                    aways.remove(other);
                    destroyed.add(other.pos);
                }
            }

            aways.add(added);
            return destroyed;
        }

        private List<GlobalPos> placeHome(GlobalPos pos, BiPredicate<GlobalPos, GlobalPos> reach) {
            List<GlobalPos> destroyed = new ArrayList<>();

            if (home != null) {
                unlink(home);
                destroyed.add(home.pos);
            }
            Door added = new Door(pos);
            home = added;

            // The newest away doorway within reach gets linked, which is the last one found as they run oldest first
            Door chosen = null;
            for (Door away : aways) {
                if (reach.test(pos, away.pos)) {
                    chosen = away;
                }
            }
            if (chosen == null) return destroyed; // the new home stands alone and the away doorways are left as they are

            for (Door away : new ArrayList<>(aways)) {
                if (away != chosen) {
                    unlink(away);
                    aways.remove(away);
                    destroyed.add(away.pos);
                }
            }
            unlink(chosen);
            link(added, chosen);
            return destroyed;
        }

        private boolean remove(GlobalPos pos) {
            Door door = find(pos);
            if (door == null) return false;

            unlink(door);
            if (door == home) {
                home = null;
            } else {
                aways.remove(door);
            }
            return true;
        }

        private void link(Door a, Door b) {
            a.partner = b.pos;
            b.partner = a.pos;
        }

        // Clears a doorway's link at both ends
        private void unlink(Door door) {
            if (door.partner != null) {
                Door partner = find(door.partner);
                if (partner != null && door.pos.equals(partner.partner)) {
                    partner.partner = null;
                }
            }
            door.partner = null;
        }
    }
}
