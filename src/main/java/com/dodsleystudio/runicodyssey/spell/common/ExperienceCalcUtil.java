package com.dodsleystudio.runicodyssey.spell.common;

import net.minecraft.world.entity.player.Player;

public class ExperienceCalcUtil {
    // Total XP points needed to REACH a given level from zero
    public static int getExperienceForLevel(int level) {
        if (level <= 0) return 0;
        if (level <= 15) return level * level + 6 * level;
        if (level <= 30) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    public static int getExperienceBetweenLevels(int startLevel, int endLevel) {
        int startExp = getExperienceForLevel(startLevel);
        int endExp = getExperienceForLevel(endLevel);

        return endExp - startExp;
    }
}