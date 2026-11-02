package com.dodsleystudio.runicodyssey.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class SoundShapeUtil {

    public static float randomPitch(ServerLevel level) {
        RandomSource random = level.getRandom();
        return 0.7F + random.nextFloat() * 0.25F;
    }

    /**
     * Plays a sound that grows louder and rises in pitch as {@code progress} increases,
     * intended for effects that build up or ascend over time (e.g. a block rising into
     * place, a spell's power building toward release).
     *
     * <p>Volume ramps from {@code 0.1} to {@code 0.6}, pitch from {@code 0.8} to {@code 1.2},
     * linearly as {@code progress} goes from 0.0 to 1.0.
     *
     * @param pos           world position the sound plays from.
     * @param elapsedTicks  ticks elapsed since the effect began — used only to throttle
     *                      playback via {@code intervalTicks}, not to derive progress itself.
     * @param progress      0.0 to 1.0; how far along the effect currently is. Not clamped —
     *                      callers should pass an already-clamped value.
     * @param intervalTicks how often (in ticks) the sound actually plays; calls on ticks that
     *                      aren't a multiple of this are no-ops. Keeps a per-tick call site from
     *                      spamming overlapping copies of a short one-shot sound every tick.
     */
    public static void risingOverTime(ServerLevel level, SoundEvent soundEffect, Vec3 pos, int elapsedTicks, float progress,  int intervalTicks) {
        if (elapsedTicks % intervalTicks == 0) {
            float volume = 0.1F + (progress * 0.5F);
            float pitch = 0.8F + (progress * 0.4F);

            level.playSound(null, pos.x, pos.y, pos.z,
                    soundEffect, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /**
     * Overload of {@link #risingOverTime(ServerLevel, SoundEvent, Vec3, int, float, int)}
     * using a default {@code intervalTicks} of 5.
     */
    public static void risingOverTime(ServerLevel level, SoundEvent soundEffect, Vec3 pos, int elapsedTicks, float progress) {
        risingOverTime(level, soundEffect, pos, elapsedTicks, progress, 5);
    }

    /**
     * Plays a sound that grows quieter and drops in pitch as {@code progress} increases,
     * intended for effects that wind down or descend over time (e.g. a block lowering back
     * into place). Mirrors {@link #risingOverTime}'s range in reverse, so the two can be
     * chained across a rise-then-fall sequence without a jarring jump in intensity at the
     * transition — this method starts where {@code risingOverTime} ends, and ends where it starts.
     *
     * <p>Volume ramps from {@code 0.6} down to {@code 0.1}, pitch from {@code 1.2} down to
     * {@code 0.8}, linearly as {@code progress} goes from 0.0 to 1.0.
     *
     * @param pos           world position the sound plays from.
     * @param elapsedTicks  ticks elapsed since the effect began — used only to throttle
     *                      playback via {@code intervalTicks}, not to derive progress itself.
     * @param progress      0.0 to 1.0; how far along the effect currently is. Not clamped —
     *                      callers should pass an already-clamped value.
     * @param intervalTicks how often (in ticks) the sound actually plays; calls on ticks that
     *                      aren't a multiple of this are no-ops.
     */
    public static void loweringOverTime(ServerLevel level, SoundEvent soundEffect, Vec3 pos, int elapsedTicks, float progress, int intervalTicks) {
        if (elapsedTicks % intervalTicks == 0) {
            float volume = 0.6F - (progress * 0.5F);
            float pitch = 1.2F - (progress * 0.4F);

            level.playSound(null, pos.x, pos.y, pos.z,
                    soundEffect, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /**
     * Overload of {@link #loweringOverTime(ServerLevel, SoundEvent, Vec3, int, float, int)}
     * using a default {@code intervalTicks} of 5.
     */
    public static void loweringOverTime(ServerLevel level, SoundEvent soundEffect, Vec3 pos, int elapsedTicks, float progress) {
        loweringOverTime(level, soundEffect, pos, elapsedTicks, progress, 5);
    }
}
