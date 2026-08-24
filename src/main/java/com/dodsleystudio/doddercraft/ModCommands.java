package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.dodsleystudio.doddercraft.spell.data.SpiritualData;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {

    public static void register(RegisterCommandsEvent event) {

        event.getDispatcher().register(
                Commands.literal("spirit")
                        .requires(source -> source.hasPermission(2))

                        // /spirit
                        .executes(ctx -> {
                            ServerPlayer player =
                                    ctx.getSource().getPlayerOrException();

                            SpiritualData data =
                                    player.getData(ModAttachments.SPIRITUAL_DATA);

                            ctx.getSource().sendSuccess(
                                    () -> Component.literal(
                                            "Enlightenment: "
                                                    + data.getEnlightenment()
                                                    + " / "
                                                    + data.getMaxEnlightenment()
                                                    + " | Corruption: "
                                                    + data.getCorruption()
                                                    + " / "
                                                    + data.getMaxCorruption()
                                                    + " | Stage: "
                                                    + data.getStage()
                                    ),
                                    false
                            );

                            return 1;
                        })

                        // /spirit reset
                        .then(Commands.literal("reset")
                                .executes(ctx -> {

                                    ServerPlayer player =
                                            ctx.getSource().getPlayerOrException();

                                    SpiritualData data =
                                            player.getData(
                                                    ModAttachments.SPIRITUAL_DATA
                                            );

                                    data.setCorruption(0);
                                    data.setEnlightenment(0);

                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal(
                                                    "Spiritual alignment reset."
                                            ),
                                            true
                                    );

                                    return 1;
                                }))

                        // CORRUPTION COMMANDS
                        .then(Commands.literal("corruption")

                                // /spirit corruption
                                .executes(ctx -> {
                                    ServerPlayer player =
                                            ctx.getSource().getPlayerOrException();

                                    SpiritualData data =
                                            player.getData(
                                                    ModAttachments.SPIRITUAL_DATA
                                            );

                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal(
                                                    "Corruption: "
                                                            + data.getCorruption()
                                                            + " / "
                                                            + data.getMaxCorruption()
                                                            + " | Stage: "
                                                            + data.getStage()
                                            ),
                                            false
                                    );

                                    return data.getCorruption();
                                })

                                // /spirit corruption set <amount>
                                .then(Commands.literal("set")
                                        .then(Commands.argument(
                                                                "amount",
                                                                IntegerArgumentType.integer(
                                                                        0,
                                                                        SpiritualData.MAX_VALUE
                                                                )
                                                        )
                                                        .executes(ctx -> {

                                                            ServerPlayer player =
                                                                    ctx.getSource()
                                                                            .getPlayerOrException();

                                                            int amount =
                                                                    IntegerArgumentType.getInteger(
                                                                            ctx,
                                                                            "amount"
                                                                    );

                                                            SpiritualData data =
                                                                    player.getData(
                                                                            ModAttachments.SPIRITUAL_DATA
                                                                    );

                                                            data.setCorruption(amount);

                                                            ctx.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "Set corruption to "
                                                                                    + data.getCorruption()
                                                                    ),
                                                                    true
                                                            );

                                                            return data.getCorruption();
                                                        })
                                        )
                                )

                                // /spirit corruption add <amount>
                                .then(Commands.literal("add")
                                        .then(Commands.argument(
                                                                "amount",
                                                                IntegerArgumentType.integer(1)
                                                        )
                                                        .executes(ctx -> {

                                                            ServerPlayer player =
                                                                    ctx.getSource()
                                                                            .getPlayerOrException();

                                                            int amount =
                                                                    IntegerArgumentType.getInteger(
                                                                            ctx,
                                                                            "amount"
                                                                    );

                                                            SpiritualData data =
                                                                    player.getData(
                                                                            ModAttachments.SPIRITUAL_DATA
                                                                    );

                                                            data.addCorruption(amount);

                                                            ctx.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "Added "
                                                                                    + amount
                                                                                    + " corruption. Current corruption: "
                                                                                    + data.getCorruption()
                                                                    ),
                                                                    true
                                                            );

                                                            return data.getCorruption();
                                                        })
                                        )
                                )

                                // /spirit corruption reset
                                .then(Commands.literal("reset")
                                        .executes(ctx -> {

                                            ServerPlayer player =
                                                    ctx.getSource()
                                                            .getPlayerOrException();

                                            SpiritualData data =
                                                    player.getData(
                                                            ModAttachments.SPIRITUAL_DATA
                                                    );

                                            data.setCorruption(0);

                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            "Corruption reset."
                                                    ),
                                                    true
                                            );

                                            return 0;
                                        })
                                )
                        )

                        // ENLIGHTENMENT COMMANDS
                        .then(Commands.literal("enlightenment")

                                // /spirit enlightenment
                                .executes(ctx -> {

                                    ServerPlayer player =
                                            ctx.getSource()
                                                    .getPlayerOrException();

                                    SpiritualData data =
                                            player.getData(
                                                    ModAttachments.SPIRITUAL_DATA
                                            );

                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal(
                                                    "Enlightenment: "
                                                            + data.getEnlightenment()
                                                            + " / "
                                                            + data.getMaxEnlightenment()
                                            ),
                                            false
                                    );

                                    return data.getEnlightenment();
                                })

                                // /spirit enlightenment set <amount>
                                .then(Commands.literal("set")
                                        .then(Commands.argument(
                                                                "amount",
                                                                IntegerArgumentType.integer(
                                                                        0,
                                                                        SpiritualData.MAX_VALUE
                                                                )
                                                        )
                                                        .executes(ctx -> {

                                                            ServerPlayer player =
                                                                    ctx.getSource()
                                                                            .getPlayerOrException();

                                                            int amount =
                                                                    IntegerArgumentType.getInteger(
                                                                            ctx,
                                                                            "amount"
                                                                    );

                                                            SpiritualData data =
                                                                    player.getData(
                                                                            ModAttachments.SPIRITUAL_DATA
                                                                    );

                                                            data.setEnlightenment(amount);

                                                            ctx.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "Set enlightenment to "
                                                                                    + data.getEnlightenment()
                                                                    ),
                                                                    true
                                                            );

                                                            return data.getEnlightenment();
                                                        })
                                        )
                                )

                                // /spirit enlightenment add <amount>
                                .then(Commands.literal("add")
                                        .then(Commands.argument(
                                                                "amount",
                                                                IntegerArgumentType.integer(1)
                                                        )
                                                        .executes(ctx -> {

                                                            ServerPlayer player =
                                                                    ctx.getSource()
                                                                            .getPlayerOrException();

                                                            int amount =
                                                                    IntegerArgumentType.getInteger(
                                                                            ctx,
                                                                            "amount"
                                                                    );

                                                            SpiritualData data =
                                                                    player.getData(
                                                                            ModAttachments.SPIRITUAL_DATA
                                                                    );

                                                            data.addEnlightenment(amount);

                                                            ctx.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "Added "
                                                                                    + amount
                                                                                    + " enlightenment. Current enlightenment: "
                                                                                    + data.getEnlightenment()
                                                                    ),
                                                                    true
                                                            );

                                                            return data.getEnlightenment();
                                                        })
                                        )
                                )

                                // /spirit enlightenment reset
                                .then(Commands.literal("reset")
                                        .executes(ctx -> {

                                            ServerPlayer player =
                                                    ctx.getSource()
                                                            .getPlayerOrException();

                                            SpiritualData data =
                                                    player.getData(
                                                            ModAttachments.SPIRITUAL_DATA
                                                    );

                                            data.setEnlightenment(0);

                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            "Enlightenment reset."
                                                    ),
                                                    true
                                            );

                                            return 0;
                                        })
                                )
                        )
        );

        event.getDispatcher().register(
                Commands.literal("encaseinice")
                        .requires(source -> source.hasPermission(2)) // op-only by default
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            encase(player);
                            context.getSource().sendSuccess(() ->
                                    net.minecraft.network.chat.Component.literal("Encased in ice."), false);
                            return 1;
                        })
        );
    }

    private static void encase(ServerPlayer player) {
        BlockPos center = player.blockPosition();

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-1, 0, -1), center.offset(1, 1, 1))) {

            player.level().setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
        }

        player.addEffect(new MobEffectInstance(ModEffects.FROZEN, 100, 0, false, false, false));
    }
}