package com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth;

import com.dodsleystudio.runicodyssey.spell.common.SphereAoeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;

/**
 * The changes a plant growth sphere makes to the farm animals inside it. They are permanent, and animals that are
 * already changed are left alone, so a sphere can run these on every pulse.
 */
public final class LivestockTransformUtil {

    private static final int SHEEP_PARTICLES = 6;
    private static final int COW_PARTICLES = 12;
    private static final int BROWN_MOOSHROOM_ONE_IN = 8;
    private static final int WOOL_REGROW_ONE_IN = 8; // chance per sheared sheep, per pulse

    private LivestockTransformUtil() {}

    public static void transformLivestock(ServerLevel level, Vec3 origin, double radius) {
        turnSheepGreen(level, origin, radius);
        regrowWool(level, origin, radius);
        turnCowsIntoMooshrooms(level, origin, radius);
    }

    private static void turnSheepGreen(ServerLevel level, Vec3 origin, double radius) {
        for (Sheep sheep : SphereAoeUtil.getEntitiesInSphere(level, origin, radius, Sheep.class)) {
            if (sheep.getColor() == DyeColor.GREEN) continue;

            sheep.setColor(DyeColor.GREEN);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sheep.getX(), sheep.getY(0.5D), sheep.getZ(),
                    SHEEP_PARTICLES, sheep.getBbWidth() * 0.5D, sheep.getBbHeight() * 0.4D, sheep.getBbWidth() * 0.5D, 0.0D);
        }
    }

    private static void regrowWool(ServerLevel level, Vec3 origin, double radius) {
        for (Sheep sheep : SphereAoeUtil.getEntitiesInSphere(level, origin, radius, Sheep.class)) {
            if (!sheep.isSheared() || level.getRandom().nextInt(WOOL_REGROW_ONE_IN) != 0) continue;

            sheep.setSheared(false);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sheep.getX(), sheep.getY(0.5D), sheep.getZ(),
                    SHEEP_PARTICLES, sheep.getBbWidth() * 0.5D, sheep.getBbHeight() * 0.4D, sheep.getBbWidth() * 0.5D, 0.0D);
        }
    }

    private static void turnCowsIntoMooshrooms(ServerLevel level, Vec3 origin, double radius) {
        for (Cow cow : SphereAoeUtil.getEntitiesInSphere(level, origin, radius, Cow.class)) {
            // Mooshrooms are cows too, and a cow that is being ridden or is riding is left as it is
            if (cow instanceof MushroomCow || cow.isVehicle() || cow.isPassenger()) continue;

            MushroomCow mooshroom = cow.convertTo(EntityType.MOOSHROOM, true);
            if (mooshroom == null) continue;

            if (level.getRandom().nextInt(BROWN_MOOSHROOM_ONE_IN) == 0) {
                mooshroom.setVariant(MushroomCow.MushroomType.BROWN);
            }

            level.playSound(null, mooshroom.getX(), mooshroom.getY(), mooshroom.getZ(),
                    SoundEvents.MOOSHROOM_CONVERT, SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mooshroom.getX(), mooshroom.getY(0.5D), mooshroom.getZ(),
                    COW_PARTICLES, mooshroom.getBbWidth() * 0.5D, mooshroom.getBbHeight() * 0.4D,
                    mooshroom.getBbWidth() * 0.5D, 0.0D);
        }
    }
}
