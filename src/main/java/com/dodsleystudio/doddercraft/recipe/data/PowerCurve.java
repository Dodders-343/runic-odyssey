package com.dodsleystudio.doddercraft.recipe.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

import java.util.Optional;

public record PowerCurve(
        int baseCost,
        int maxPower,
        float powerScaling,
        int catalystPerPower,
        Optional<Integer> fixedPower
) {

    // Using MapCodec so that the recipe json files can remain flat and automatically get formatted correctly
    public static final MapCodec<PowerCurve> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("base_cost").forGetter(PowerCurve::baseCost),
                    Codec.INT.fieldOf("max_power").forGetter(PowerCurve::maxPower),
                    Codec.FLOAT.optionalFieldOf("power_scaling", 1.0F).forGetter(PowerCurve::powerScaling),
                    Codec.INT.fieldOf("catalyst_per_power").forGetter(PowerCurve::catalystPerPower),
                    Codec.INT.optionalFieldOf("fixed_power").forGetter(PowerCurve::fixedPower)
            ).apply(instance, PowerCurve::new)
    );

    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, PowerCurve> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PowerCurve::baseCost,
            ByteBufCodecs.VAR_INT, PowerCurve::maxPower,
            ByteBufCodecs.FLOAT, PowerCurve::powerScaling,
            ByteBufCodecs.VAR_INT, PowerCurve::catalystPerPower,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), PowerCurve::fixedPower,
            PowerCurve::new
    );

    /** The lowest power this recipe can be engraved at */
    public int lowestPower() {
        return fixedPower.orElse(1);
    }

    /** The highest power this recipe can be engraved at */
    public int highestPower() {
        return fixedPower.orElse(maxPower);
    }

    public int catalystConsumedFor(int power) {
        if (fixedPower.isPresent()) { return catalystPerPower; }
        return power * catalystPerPower;
    }

    public int xpCostFor(int power) {
        return Mth.ceil(baseCost * Math.pow(power, powerScaling));
    }
}