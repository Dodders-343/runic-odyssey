package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.network.OreVisionPacket;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class OregurySpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 700;
    private static final int CASTING_TIME = 100;
    private static final int BASE_RADIUS = 7;
    private static final int DURATION = 600;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        List<BlockPos> vein = OreScanner.findBestVein(level, player.blockPosition(), getRadius(power));
        if (vein.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.runic_odyssey.no_nearby_ores"),
                    true
            );
        }
        PacketDistributor.sendToPlayer((ServerPlayer) player, new OreVisionPacket(vein, DURATION));
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.WAX_ON, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.BEACON_ACTIVATE, handPosition, elapsedTicks, progress, 10);
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return true;
    }

    @Override
    public int getCost(int power) {
        return COST;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("radius", Unit.BLOCKS, OregurySpell::getRadius),
                SpellStat.fixed("duration", Unit.DURATION, DURATION));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STONE;
    }

    private static int getRadius(int power) {
        return BASE_RADIUS + (2 * (power - 1));
    }
}