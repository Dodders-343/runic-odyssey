package com.dodsleystudio.doddercraft.util;

import net.minecraft.world.entity.player.Player;

public class ExperienceCalcUtil {
    // Total XP points needed to REACH a given level from zero
    public static int getExperienceForLevel(int level) {
        if (level <= 0) return 0;
        if (level <= 15) return level * level + 6 * level;
        if (level <= 30) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    // The player's real current point total, computed from the fields
    // that are actually kept in sync (not the buggy totalExperience field)
    public static int getPlayerTotalXp(Player player) {
        return getExperienceForLevel(player.experienceLevel)
                + Math.round(player.getXpNeededForNextLevel() * player.experienceProgress);
    }
}