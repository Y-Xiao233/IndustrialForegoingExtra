package net.yxiao233.industrialforegoingextra.compact.kubejs.items;

import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.yxiao233.industrialforegoingextra.common.item.IFEEnergyAddonItem;

public class EnergyAddonItemBuilder extends ItemBuilder {
    private int tier;
    public EnergyAddonItemBuilder(Identifier i) {
        super(i);
    }
    public EnergyAddonItemBuilder setTier(int tier){
        this.tier = tier;
        return this;
    }

    @Override
    public Item createObject() {
        return new IFEEnergyAddonItem(tier, createItemProperties());
    }
}