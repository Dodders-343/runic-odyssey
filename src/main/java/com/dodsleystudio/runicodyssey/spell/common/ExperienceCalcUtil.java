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

    // The XP points a player really holds. Vanilla's totalExperience isn't kept up to date when levels are spent,
    // so this is rebuilt from their level and how far through the next one they are.
    public static int getTotalExperience(Player player) {
        int intoLevel = Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
        return getExperienceForLevel(player.experienceLevel) + intoLevel;
    }

    public static boolean canSpend(Player player, int points) {
        return points <= 0 || getTotalExperience(player) >= points;
    }

    // Goes through giveExperiencePoints so other mods see the change, then puts back the score that call would lower.
    // Returns whether the points were really taken, which a mod cancelling the XP event can prevent.
    public static boolean spendExperience(Player player, int points) {
        if (points <= 0) return true;

        int before = getTotalExperience(player);
        if (before < points) return false;

        int score = player.getScore();
        player.giveExperiencePoints(-points);
        player.setScore(score);

        return before - getTotalExperience(player) >= points - 1; // Allow for rounding in the progress bar
    }

    // How many levels these points would climb from zero, with the fraction of the last level
    public static double getLevelsForExperience(int points) {
        if (points <= 0) return 0.0D;

        int level = 0;
        while (getExperienceForLevel(level + 1) <= points) {
            level++;
        }

        int neededForNext = getExperienceBetweenLevels(level, level + 1);
        return level + (points - getExperienceForLevel(level)) / (double) neededForNext;
    }

    // How many of this player's own levels spending these points would use, which differs from the from-zero figure
    // because a level is worth more points the higher the player is
    public static double getLevelsSpent(Player player, int points) {
        int total = getTotalExperience(player);
        return getLevelsForExperience(total) - getLevelsForExperience(Math.max(0, total - points));
    }
}