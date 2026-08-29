package com.dodsleystudio.doddercraft.command;

import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {

    public static void register(RegisterCommandsEvent event) {
        SpiritCommands.register(event);
        DomainCommands.register(event);
        EncaseCommands.register(event);
    }
}