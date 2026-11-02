package com.dodsleystudio.runicodyssey.spell.sculk_domain;

import com.mojang.serialization.Codec;

public class EssenceData {

    public static final Codec<EssenceData> CODEC =
            Codec.INT.xmap(
                    EssenceData::new,
                    EssenceData::getEssence
            );

    private int essence;

    public EssenceData() {
        this(0);
    }

    public EssenceData(int essence) {
        this.essence = Math.max(0, essence);
    }

    public int getEssence() {
        return essence;
    }

    public void addEssence(int amount) {
        if (amount > 0) {
            essence += amount;
        }
    }

    public int removeEssence(int amount) {
        if (amount <= 0) {
            return 0;
        }

        int drained = Math.min(essence, amount);
        essence -= drained;

        return drained;
    }

    public void setEssence(int amount) {
        essence = Math.max(0, amount);
    }
}