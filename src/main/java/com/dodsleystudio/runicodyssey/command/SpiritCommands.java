package com.dodsleystudio.runicodyssey.command;

import com.dodsleystudio.runicodyssey.spell.core.SpiritualData;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class SpiritCommands {

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("spirit")
                        .requires(source -> source.hasPermission(2))
                        .executes(SpiritCommands::showSummary)
                        .then(Commands.literal("reset").executes(SpiritCommands::resetAll))
                        .then(corruptionCommands())
                        .then(enlightenmentCommands())
        );
    }

    // === /spirit ===

    private static int showSummary(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Enlightenment: " + data.getEnlightenment() + " / " + data.getMaxEnlightenment()
                        + " | Corruption: " + data.getCorruption() + " / " + data.getMaxCorruption()
                        + " | Stage: " + data.getStage()
        ), false);

        return 1;
    }

    private static int resetAll(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.setCorruption(0);
        data.setEnlightenment(0);

        ctx.getSource().sendSuccess(() -> Component.literal("Spiritual alignment reset."), true);
        return 1;
    }

    // === /spirit corruption ===

    private static LiteralArgumentBuilder<CommandSourceStack> corruptionCommands() {
        return Commands.literal("corruption")
                .executes(SpiritCommands::showCorruption)
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, SpiritualData.MAX_VALUE))
                                .executes(SpiritCommands::setCorruption)))
                .then(Commands.literal("add")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(SpiritCommands::addCorruption)))
                .then(Commands.literal("reset").executes(SpiritCommands::resetCorruption));
    }

    private static int showCorruption(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Corruption: " + data.getCorruption() + " / " + data.getMaxCorruption()
                        + " | Stage: " + data.getStage()
        ), false);

        return data.getCorruption();
    }

    private static int setCorruption(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.setCorruption(amount);

        ctx.getSource().sendSuccess(() -> Component.literal("Set corruption to " + data.getCorruption()), true);
        return data.getCorruption();
    }

    private static int addCorruption(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.addCorruption(amount);

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Added " + amount + " corruption. Current corruption: " + data.getCorruption()
        ), true);

        return data.getCorruption();
    }

    private static int resetCorruption(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.setCorruption(0);

        ctx.getSource().sendSuccess(() -> Component.literal("Corruption reset."), true);
        return 0;
    }

    // === /spirit enlightenment ===

    private static LiteralArgumentBuilder<CommandSourceStack> enlightenmentCommands() {
        return Commands.literal("enlightenment")
                .executes(SpiritCommands::showEnlightenment)
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, SpiritualData.MAX_VALUE))
                                .executes(SpiritCommands::setEnlightenment)))
                .then(Commands.literal("add")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(SpiritCommands::addEnlightenment)))
                .then(Commands.literal("reset").executes(SpiritCommands::resetEnlightenment));
    }

    private static int showEnlightenment(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Enlightenment: " + data.getEnlightenment() + " / " + data.getMaxEnlightenment()
        ), false);

        return data.getEnlightenment();
    }

    private static int setEnlightenment(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.setEnlightenment(amount);

        ctx.getSource().sendSuccess(() -> Component.literal("Set enlightenment to " + data.getEnlightenment()), true);
        return data.getEnlightenment();
    }

    private static int addEnlightenment(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.addEnlightenment(amount);

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Added " + amount + " enlightenment. Current enlightenment: " + data.getEnlightenment()
        ), true);

        return data.getEnlightenment();
    }

    private static int resetEnlightenment(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpiritualData data = player.getData(ModSpellAttachments.SPIRITUAL_DATA);

        data.setEnlightenment(0);

        ctx.getSource().sendSuccess(() -> Component.literal("Enlightenment reset."), true);
        return 0;
    }
}