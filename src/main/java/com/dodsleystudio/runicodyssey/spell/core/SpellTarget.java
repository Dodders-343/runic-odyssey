package com.dodsleystudio.runicodyssey.spell.core;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** What a ray-targeted spell landed on. {@code face} is the side of the block that was hit, null for an entity. */
public record SpellTarget(@Nullable LivingEntity entity, Vec3 location, @Nullable Direction face) {

    public SpellTarget(@Nullable LivingEntity entity, Vec3 location) {
        this(entity, location, null);
    }
}
