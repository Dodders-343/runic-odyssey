package com.dodsleystudio.doddercraft.item.items;

import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import net.minecraft.world.item.Item;

public class BlankRuneItem extends Item {

    private final SpellDomain domain;

    public BlankRuneItem(SpellDomain domain, Properties properties) {
        super(properties);
        this.domain = domain;
    }

    public SpellDomain getDomain() {
        return domain;
    }
}
