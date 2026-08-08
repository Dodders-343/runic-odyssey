package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.spell.data.ReturnLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "doddercraft");

    public static final DeferredHolder<AttachmentType<?>,AttachmentType<ReturnLocation>> RETURN_LOCATION =
            ATTACHMENT_TYPES.register("return_location",
                    () -> AttachmentType.builder(() -> ReturnLocation.EMPTY).build());

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
