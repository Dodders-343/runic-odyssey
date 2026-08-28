package com.dodsleystudio.doddercraft.item;

import com.dodsleystudio.doddercraft.spell.SpellDomain;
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
