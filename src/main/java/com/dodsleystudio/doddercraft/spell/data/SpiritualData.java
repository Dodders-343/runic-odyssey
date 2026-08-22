package com.dodsleystudio.doddercraft.spell.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class SpiritualData {

    public static final Codec<SpiritualData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("enlightenment").forGetter(SpiritualData::getEnlightenment),
                    Codec.INT.fieldOf("corruption").forGetter(SpiritualData::getCorruption)
            ).apply(instance, SpiritualData::new)
    );

    public static final int MAX_VALUE = 100;

    private int enlightenment; // TODO: IMPLEMENT ENLIGHTENMENT MECHANICS FOR SAGE DOMAIN
    private int corruption; // TODO: IMPLEMENT CORRUPTION MECHANICS FOR SCULK DOMAIN

    public SpiritualData() {
        this(0, 0);
    }

    public SpiritualData(int enlightenment, int corruption) {
        this.corruption = Math.max(0, Math.min(MAX_VALUE, corruption));

        this.enlightenment = Math.max(
                0,
                Math.min(MAX_VALUE - this.corruption, enlightenment)
        );
    }
    public int getEnlightenment() { return enlightenment; }

    public int getCorruption() {
        return corruption;
    }

    public int getMaxEnlightenment() {
        return MAX_VALUE - corruption;
    }

    public int getMaxCorruption() {
        return MAX_VALUE - enlightenment;
    }

    public void setEnlightenment(int newEnlightenment) {
        // Enlightenment can never exceed its current maximum.
        int maxEnlightenment = MAX_VALUE - corruption;

        enlightenment = Math.max(
                0,
                Math.min(maxEnlightenment, newEnlightenment)
        );
    }

    public void setCorruption(int newCorruption) {
        corruption = Math.max(0, Math.min(MAX_VALUE, newCorruption));

        // Corruption determines the maximum possible enlightenment.
        int maxEnlightenment = MAX_VALUE - corruption;

        // If enlightenment is now above that maximum, push it down.
        if (enlightenment > maxEnlightenment) { enlightenment = maxEnlightenment; }
    }

    public void addEnlightenment(int amount) {
        if (amount > 0) {
            setEnlightenment(enlightenment + amount);
        }
    }

    public void addCorruption(int amount) {
        if (amount > 0) {
            setCorruption(corruption + amount);
        }
    }

    public void reduceEnlightenment(int amount) {
        if (amount > 0) {
            setEnlightenment(enlightenment - amount);
        }
    }

    public void reduceCorruption(int amount) {
        if (amount > 0) {
            setCorruption(corruption - amount);
        }
    }

    public ExpyrStageEnum getStage() {
        if (corruption >= 90) {
            return ExpyrStageEnum.CURSED;
        }

        if (corruption >= 60) {
            return ExpyrStageEnum.CRAVING;
        }

        if (corruption >= 40) {
            return ExpyrStageEnum.HUNGRY;
        }

        if (corruption >= 20) {
            return ExpyrStageEnum.TEMPTED;
        }

        return ExpyrStageEnum.NONE;
    }
}