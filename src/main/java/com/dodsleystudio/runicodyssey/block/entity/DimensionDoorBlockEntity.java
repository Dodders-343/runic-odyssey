package com.dodsleystudio.runicodyssey.block.entity;

import com.dodsleystudio.runicodyssey.block.ModBlockEntities;
import com.dodsleystudio.runicodyssey.block.blocks.DimensionDoorBlock;
import com.dodsleystudio.runicodyssey.spell.void_domain.DimensionDoorData;
import com.dodsleystudio.runicodyssey.spell.void_domain.TeleportUtil;
import com.dodsleystudio.runicodyssey.spell.void_domain.TeleportUtil.Arrival;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.UUID;

/** Lives in the lower half of a doorway. */
public class DimensionDoorBlockEntity extends BlockEntity {

    public enum Kind { HOME, AWAY }

    private static final double DOOR_HEIGHT = 2.0D;
    private static final int EDGE_PARTICLES_PER_TICK = 4;
    private static final DustParticleOptions EDGE_PARTICLE =
            new DustParticleOptions(new Vector3f(0.6F, 0.25F, 0.95F), 0.6F);

    private static final String OWNER_KEY = "Owner";
    private static final String KIND_KEY = "Kind";

    @Nullable
    private UUID owner;
    private Kind kind = Kind.AWAY;

    public DimensionDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIMENSION_DOOR.get(), pos, state);
    }

    public void setup(UUID owner, Kind kind) {
        this.owner = owner;
        this.kind = kind;
        setChanged();
    }

    @Nullable
    public UUID getOwner() {
        return owner;
    }

    public Kind getKind() {
        return kind;
    }

    /** Draws purple dust particles around the edge of the doorway. */
    public static void clientTick(Level level, BlockPos pos, BlockState state, DimensionDoorBlockEntity door) {
        Direction facing = state.getValue(DimensionDoorBlock.FACING);
        RandomSource random = level.random;

        for (int i = 0; i < EDGE_PARTICLES_PER_TICK; i++) {
            // Pick a spot along the perimeter of the 1 x 2 doorway, weighting each side by its length
            double along;
            double y;
            double along01 = random.nextDouble();
            switch (random.nextInt(6)) {
                case 0 -> { along = along01; y = 0.0D; }            // bottom
                case 1 -> { along = along01; y = DOOR_HEIGHT; }     // top
                case 2, 3 -> { along = 0.0D; y = along01 * DOOR_HEIGHT; }   // one side
                default -> { along = 1.0D; y = along01 * DOOR_HEIGHT; }     // the other side
            }

            Vec3 point = DimensionDoorBlock.planePoint(facing, along, y);
            level.addParticle(EDGE_PARTICLE, pos.getX() + point.x, pos.getY() + point.y, pos.getZ() + point.z,
                    0.0D, 0.0D, 0.0D);
        }
    }

    /**
     * Sends the entity to the other end, if there is one and it is still standing. A doorway with no partner, or
     * that isn't in its owner's saved doorways, leads nowhere, and tells any player who walks into it.
     */
    public void useDoor(Entity entity) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        DimensionDoorData data = DimensionDoorData.get(serverLevel.getServer());
        GlobalPos destination = owner == null ? null
                : data.partnerOf(owner, GlobalPos.of(serverLevel.dimension(), worldPosition));
        if (destination == null) {
            leadsNowhere(entity);
            return;
        }

        UUID doorOwner = owner;
        Direction fromFacing = getBlockState().getValue(DimensionDoorBlock.FACING);
        TeleportUtil.teleportThrough(entity, destination.dimension(), destination.pos(), destLevel -> {
            Arrival arrival = DimensionDoorBlock.arrivalAt(destLevel, destination.pos(), fromFacing);
            if (arrival == null) {
                // The chunk is loaded by now, so the doorway really is gone: forget it so this one stops leading there
                data.remove(doorOwner, destination);
                return null;
            }

            // Something too big to fit through, such as a very large creature, stays where it is
            if (!fitsAt(destLevel, entity, arrival)) {
                tellNoDestination(entity);
                return null;
            }
            return arrival;
        });
    }

    private static boolean fitsAt(ServerLevel level, Entity entity, Arrival arrival) {
        AABB box = entity.getBoundingBox().move(arrival.pos().subtract(entity.position()));
        return level.noCollision(entity, box);
    }

    private static void leadsNowhere(Entity entity) {
        // The cooldown stops the message repeating every tick, since standing in a doorway keeps it topped up
        if (entity.isOnPortalCooldown()) return;
        entity.setPortalCooldown(TeleportUtil.PORTAL_COOLDOWN_TICKS);

        tellNoDestination(entity);
    }

    // Tells the entity if it is a player, and any players riding it
    private static void tellNoDestination(Entity entity) {
        entity.getSelfAndPassengers().forEach(rider -> {
            if (rider instanceof Player player) {
                player.displayClientMessage(Component.translatable("message.runic_odyssey.dimension_door_no_destination"), true);
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID(OWNER_KEY, owner);
        }
        tag.putString(KIND_KEY, kind.name());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID(OWNER_KEY) ? tag.getUUID(OWNER_KEY) : null;
        kind = tag.contains(KIND_KEY) ? parseKind(tag.getString(KIND_KEY)) : Kind.AWAY;
    }

    private static Kind parseKind(String name) {
        try {
            return Kind.valueOf(name);
        } catch (IllegalArgumentException e) {
            return Kind.AWAY;
        }
    }
}
