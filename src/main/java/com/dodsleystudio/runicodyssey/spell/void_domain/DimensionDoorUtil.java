package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.block.blocks.DimensionDoorBlock;
import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity;
import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.function.BiPredicate;

/** Puts doorways into the world and keeps each owner's {@link DimensionDoorData} in step with them. */
public final class DimensionDoorUtil {

    private DimensionDoorUtil() {}

    /** What a freshly placed doorway ended up linked to, which decides the message the caster sees. */
    public enum Outcome {
        HOME_LINKED_AWAY("home_linked_away"),
        HOME_ALONE("home_alone"),
        AWAY_LINKED_HOME("away_linked_home"),
        AWAY_LINKED_AWAY("away_linked_away"),
        AWAY_HOME_OUT_OF_RANGE("away_home_out_of_range"),
        AWAY_ALONE("away_alone");

        private final String messageKey;

        Outcome(String key) {
            this.messageKey = "message.runic_odyssey.dimension_door_" + key;
        }

        public String messageKey() {
            return messageKey;
        }
    }

    /**
     * Places a doorway and records it, linking it up and destroying any of the owner's that have to go, by the rules
     * in {@link DimensionDoorData}. The caller has checked that the space is free.
     *
     * @param reach whether two spots are close enough to link, which depends on the rune's power
     * @return what the new doorway is linked to
     */
    public static Outcome place(ServerLevel level, BlockPos lowerPos, Direction facing, UUID owner, Kind kind,
                             BiPredicate<GlobalPos, GlobalPos> reach) {
        MinecraftServer server = level.getServer();
        GlobalPos pos = GlobalPos.of(level.dimension(), lowerPos);

        DimensionDoorData data = DimensionDoorData.get(server);
        List<GlobalPos> destroyed = data.place(owner, kind, pos, reach);
        DimensionDoorBlock.place(level, lowerPos, facing, owner, kind);

        destroyed.forEach(door -> removeLater(server, owner, door));

        GlobalPos partner = data.partnerOf(owner, pos);
        if (kind == Kind.HOME) {
            return partner != null ? Outcome.HOME_LINKED_AWAY : Outcome.HOME_ALONE;
        }
        if (partner == null) {
            // An away doorway out of reach of an existing home would have linked to it, so a home that is there is too far
            return data.hasHome(owner) ? Outcome.AWAY_HOME_OUT_OF_RANGE : Outcome.AWAY_ALONE;
        }
        return data.isHome(owner, partner) ? Outcome.AWAY_LINKED_HOME : Outcome.AWAY_LINKED_AWAY;
    }

    /**
     * Takes down a replaced doorway. It may be in an unloaded chunk or another dimension, and loading a chunk
     * mid-tick can freeze the server, so this waits until the tick is over, as the teleport does.
     */
    private static void removeLater(MinecraftServer server, UUID owner, GlobalPos replaced) {
        server.execute(() -> {
            ServerLevel level = server.getLevel(replaced.dimension());
            if (level == null) return;

            level.getChunk(replaced.pos()); // loads the chunk if it isn't already

            // A new doorway may have been put in the same spot while this waited, and that one must stay
            if (DimensionDoorData.get(server).contains(owner, replaced)) return;

            // Only take down the owner's own doorway, never someone else's that has since taken the spot
            if (level.getBlockEntity(replaced.pos()) instanceof DimensionDoorBlockEntity door
                    && owner.equals(door.getOwner())
                    && level.getBlockState(replaced.pos()).is(ModBlocks.DIMENSION_DOOR.get())) {
                level.removeBlock(replaced.pos(), false);
            }
        });
    }

    /** Called when a doorway's blocks are removed, however that happened. */
    public static void onRemoved(ServerLevel level, BlockPos lowerPos, @Nullable UUID owner) {
        if (owner == null) return;
        DimensionDoorData.get(level.getServer()).remove(owner, GlobalPos.of(level.dimension(), lowerPos));
    }
}
