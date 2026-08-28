package com.dodsleystudio.doddercraft.menu;

import com.dodsleystudio.doddercraft.Doddercraft;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(BuiltInRegistries.MENU, Doddercraft.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<RunicEngraverMenu>> RUNIC_ENGRAVER =
            MENUS.register("runic_engraver",
                    () -> IMenuTypeExtension.create(RunicEngraverMenu::new));

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}